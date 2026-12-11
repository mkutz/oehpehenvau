package de.oehpehenvau.core.transit

import kotlin.math.roundToInt
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/** An answer of `/api/v6/plan`, with the fields the app reads. */
@Serializable
internal class PlanAnswer(
  val itineraries: List<Itinerary>,
  val previousPageCursor: String? = null,
  val nextPageCursor: String? = null,
) {
  fun toPage(query: JourneyQuery) =
    JourneyPage(
      query,
      itineraries.map { it.toJourney() }.sortedBy { it.departure.time },
      previousPageCursor,
      nextPageCursor,
    )
}

@Serializable
internal class Itinerary(
  val id: String,
  val duration: Double,
  val transfers: Double,
  val legs: List<ItineraryLeg>,
) {
  fun toJourney() =
    Journey(
      id = id,
      legs = legs.map { it.toLeg() },
      durationMinutes = (duration / 60).roundToInt(),
      transfers = transfers.roundToInt(),
    )
}

@Serializable
internal class ItineraryLeg(
  val mode: String,
  val from: ItineraryStop,
  val to: ItineraryStop,
  val startTime: String,
  val endTime: String,
  val scheduledStartTime: String,
  val scheduledEndTime: String,
  val realTime: Boolean = false,
  val cancelled: Boolean = false,
  val displayName: String? = null,
  val routeShortName: String? = null,
  val headsign: String? = null,
  val routeColor: String? = null,
) {
  fun toLeg() =
    Leg(
      kind = LineKind.ofMode(mode),
      lineName = displayName ?: routeShortName,
      direction = headsign,
      lineColor = routeColor?.removePrefix("#")?.ifEmpty { null },
      from = from.toLegStop(),
      to = to.toLegStop(),
      departure = stopTime(scheduledStartTime, startTime),
      arrival = stopTime(scheduledEndTime, endTime),
      isCancelled = cancelled,
    )

  private fun stopTime(planned: String, live: String) =
    StopTime(Instant.parse(planned), if (realTime) Instant.parse(live) else null)
}

@Serializable
internal class ItineraryStop(
  val name: String,
  val stopId: String? = null,
  val lat: Double,
  val lon: Double,
  val track: String? = null,
  val scheduledTrack: String? = null,
) {
  fun toLegStop() =
    LegStop(
      // MOTIS names the rider's own position "START" and "END".
      name = name,
      id = stopId,
      position = Position(lat, lon),
      track = track ?: scheduledTrack,
      plannedTrack = scheduledTrack,
    )
}
