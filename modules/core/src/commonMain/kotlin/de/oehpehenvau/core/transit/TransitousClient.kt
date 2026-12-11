package de.oehpehenvau.core.transit

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The client of Transitous, a MOTIS server with timetable and live data, see the specs
 * `place-search`, `journey-planning` and `transit-data-access`.
 */
class TransitousClient
internal constructor(
  appVersion: String,
  private val baseUrl: String,
  engine: HttpClientEngine?,
) {

  /** A client of [baseUrl], sending [appVersion] in its `User-Agent`. */
  constructor(appVersion: String, baseUrl: String) : this(appVersion, baseUrl, null)

  /** A client of Transitous, sending [appVersion] in its `User-Agent`. */
  constructor(appVersion: String) : this(appVersion, DEFAULT_BASE_URL, null)

  private val userAgent = "Oehpehenvau/$appVersion (+$PROJECT_URL)"

  private val http = if (engine == null) HttpClient() else HttpClient(engine)

  /**
   * The stops, addresses and places matching [text], best match first, see `place-search` "Places
   * found by text". With the rider's position [near], of equally good matches the nearer ones come
   * first.
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun searchPlaces(text: String, near: Position?): List<Place> =
    fetch("/api/v1/geocode", mapOf("text" to text, "place" to near?.query), GeocodeMatch.listReader)
      .map { it.toPlace() }

  /**
   * The stops within [radiusMeters] of [position], nearest first, each station once with the line
   * kinds of all its platforms and feeds, see `place-search` "Stops near a position".
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun nearbyStops(position: Position, radiusMeters: Int): List<NearbyStop> {
    val (min, max) = boxAround(position, radiusMeters)
    // `grouped` merges a station's platforms and the feeds listing it into one stop.
    val stops =
      fetch(
        "/api/v6/map/stops",
        mapOf("min" to min.query, "max" to max.query, "grouped" to true),
        MapStop.listReader,
      )
    return nearest(stops, position, radiusMeters)
  }

  /**
   * The connections from [JourneyQuery.from] to [JourneyQuery.to] at [JourneyQuery.time], see
   * `journey-planning` "Connections between two places".
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun searchJourneys(query: JourneyQuery): JourneyPage = plan(query, cursor = null)

  /**
   * The connections before those of [page], with the same query, see `journey-planning` "Earlier
   * and later connections".
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun earlierJourneys(page: JourneyPage): JourneyPage =
    page.earlierCursor?.let { plan(page.query, it) } ?: page.copy(journeys = listOf())

  /**
   * The connections after those of [page], with the same query, see `journey-planning` "Earlier and
   * later connections".
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun laterJourneys(page: JourneyPage): JourneyPage =
    page.laterCursor?.let { plan(page.query, it) } ?: page.copy(journeys = listOf())

  /**
   * [journey] again with current live data, see `journey-planning` "Refreshing a chosen
   * connection". Fails with [TransitException.NotFound] when the source no longer knows it.
   */
  @Throws(TransitException::class, kotlin.coroutines.cancellation.CancellationException::class)
  suspend fun refresh(journey: Journey): Journey =
    try {
      fetch(
          "/api/v6/refresh-itinerary",
          mapOf("itineraryId" to journey.id),
          Itinerary.serializer(),
        )
        .toJourney()
    } catch (rejected: TransitException.Rejected) {
      // The ID came from the source itself, so rejecting it means the source no longer knows it.
      throw TransitException.NotFound()
    }

  internal suspend fun plan(query: JourneyQuery, cursor: String?): JourneyPage =
    fetch(
        "/api/v6/plan",
        mapOf(
          "fromPlace" to query.from.query,
          "toPlace" to query.to.query,
          "time" to query.time?.toString(),
          "arriveBy" to query.arriveBy.takeIf { it },
          "pageCursor" to cursor,
        ),
        PlanAnswer.serializer(),
      )
      .toPage(query)

  /**
   * Gets [path] with [parameters] and reads the answer with [reader], failing with a
   * [TransitException] of the kind of failure.
   */
  internal suspend fun <T> fetch(
    path: String,
    parameters: Map<String, Any?>,
    reader: DeserializationStrategy<T>,
  ): T {
    val response = send(path, parameters)
    val body = response.bodyAsText()
    val status = response.status.value
    when {
      status == HttpStatusCode.TooManyRequests.value -> throw TransitException.Overloaded()
      status >= 500 -> throw TransitException.SourceFailed(status, errorMessage(body))
      status >= 400 -> throw TransitException.Rejected(status, errorMessage(body))
    }
    return json.decodeFromString(reader, body)
  }

  private suspend fun send(path: String, parameters: Map<String, Any?>): HttpResponse =
    try {
      http.get(baseUrl.trimEnd('/') + path) {
        header(HttpHeaders.UserAgent, userAgent)
        header(HttpHeaders.Accept, "application/json")
        parameter("language", LANGUAGE)
        parameters.forEach { (name, value) -> if (value != null) parameter(name, value) }
      }
    } catch (cancellation: CancellationException) {
      throw cancellation
    } catch (failure: Exception) {
      throw TransitException.Unreachable(failure)
    }

  private fun errorMessage(body: String): String? = runCatching {
    json.decodeFromString(ErrorAnswer.serializer(), body).error
  }
    .getOrNull()

  @Serializable private class ErrorAnswer(val error: String)

  companion object {
    const val DEFAULT_BASE_URL = "https://api.transitous.org"
    const val PROJECT_URL = "https://github.com/mkutz/oehpehenvau"

    /** The interface is German, so are the names the source answers with. */
    private const val LANGUAGE = "de"

    /** Reads answers with fields the app does not know, see "Unknown fields tolerated". */
    internal val json = Json { ignoreUnknownKeys = true }
  }
}
