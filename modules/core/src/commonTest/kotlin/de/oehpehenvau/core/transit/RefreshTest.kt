package de.oehpehenvau.core.transit

import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

/**
 * Covers `journey-planning` "Refreshing a chosen connection" and `transit-data-access` "Unknown
 * fields tolerated".
 */
class RefreshTest {

  private val path = "/api/v6/refresh-itinerary"

  private val query =
    JourneyQuery(
      JourneyEnd.AtPosition(Position(52.525, 13.3691)),
      JourneyEnd.AtPosition(Position(52.5076, 13.3326)),
      null,
      false,
    )

  private suspend fun found(): Journey =
    FakeTransitous()
      .answer("/api/v6/plan", JourneyRecordings.HBF_TO_ZOO)
      .client()
      .searchJourneys(query)
      .journeys
      .first()

  @Test
  fun `Connection refreshed with a new delay has the same legs and the later departure`() =
    runTest {
      val journey = found()
      val transitous = FakeTransitous().answer(path, RefreshRecordings.HBF_TO_ZOO_FIRST)

      val refreshed = transitous.client().refresh(journey)

      assertEquals(journey.id, transitous.lastRequest.parameter("itineraryId"))
      assertEquals(journey.id, refreshed.id)
      assertEquals(journey.legs.map { it.lineName }, refreshed.legs.map { it.lineName })
      val departure = refreshed.legs[1].departure
      assertEquals(Instant.parse("2026-12-11T12:37:00Z"), departure.time)
      assertEquals(3, departure.delayMinutes)
    }

  @Test
  fun `Connection that cannot be refreshed reports that it was not found`() = runTest {
    val journey = found()
    val transitous =
      FakeTransitous().answer(path, """{"error":"trip not found"}""", HttpStatusCode.NotFound)

    assertFailsWith<TransitException.NotFound> { transitous.client().refresh(journey) }
  }

  @Test
  fun `refresh while the source fails reports the failure and not a lost connection`() = runTest {
    val journey = found()
    val transitous =
      FakeTransitous().answer(path, """{"error":"internal"}""", HttpStatusCode.InternalServerError)

    assertFailsWith<TransitException.SourceFailed> { transitous.client().refresh(journey) }
  }

  // transit-data-access, Requirement: Unknown fields tolerated

  @Test
  fun `Answer with a new field returns the connections as before`() = runTest {
    val plan = JourneyRecordings.HBF_TO_ZOO
    val withNewField =
      (0..2).fold(plan) { answer, leg ->
        editLeg(answer, itinerary = 0, leg = leg, mapOf("carbonGrams" to json(42)))
      }

    val journeys =
      FakeTransitous().answer("/api/v6/plan", withNewField).client().searchJourneys(query).journeys

    assertEquals(found(), journeys.first())
  }
}
