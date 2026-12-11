package de.oehpehenvau.core.transit

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject

/** Covers `journey-planning` "Planned and live times" and "Cancelled legs and connections". */
class LiveTimesTest {

  private val query =
    JourneyQuery(
      JourneyEnd.AtPosition(Position(52.525, 13.3691)),
      JourneyEnd.AtPosition(Position(52.5076, 13.3326)),
      null,
      false,
    )

  private suspend fun journeys(plan: String = JourneyRecordings.HBF_TO_ZOO) =
    FakeTransitous().answer("/api/v6/plan", plan).client().searchJourneys(query).journeys

  // Requirement: Planned and live times

  @Test
  fun `Delayed departure`() = runTest {
    // 13:34 and 13:35 in Berlin.
    val departure = journeys().first().legs[1].departure

    assertEquals(Instant.parse("2026-12-11T12:35:00Z"), departure.time)
    assertEquals(Instant.parse("2026-12-11T12:34:00Z"), departure.planned)
    assertEquals(1, departure.delayMinutes)
    assertTrue(departure.isLive)
  }

  @Test
  fun `train on time by live data has no delay`() = runTest {
    val departure = journeys()[1].legs[1].departure

    assertEquals(0, departure.delayMinutes)
    assertTrue(departure.isLive)
  }

  @Test
  fun `Time without live data is the planned time marked as planned only`() = runTest {
    val bus =
      editLeg(
        JourneyRecordings.HBF_TO_ZOO,
        itinerary = 0,
        leg = 1,
        mapOf(
          "mode" to json("BUS"),
          "displayName" to json("245"),
          "realTime" to json(false),
          "startTime" to json("2026-12-11T12:34:00Z"),
        ),
      )

    val departure = journeys(bus).first().legs[1].departure

    assertEquals(Instant.parse("2026-12-11T12:34:00Z"), departure.time)
    assertFalse(departure.isLive)
    assertNull(departure.delayMinutes)
  }

  @Test
  fun `times in milliseconds since 1970`() {
    val departure =
      StopTime(Instant.parse("2026-12-11T12:34:00Z"), Instant.parse("2026-12-11T12:35:00Z"))

    assertEquals(1_796_992_500_000, departure.timeEpochMilliseconds)
    assertEquals(1_796_992_440_000, departure.plannedEpochMilliseconds)
  }

  @Test
  fun `query at a time in milliseconds since 1970`() {
    val end = JourneyEnd.AtPosition(Position(52.5, 13.4))

    assertEquals(
      JourneyQuery(end, end, Instant.parse("2026-12-11T12:34:00Z"), false),
      JourneyQuery.atEpochMilliseconds(end, end, 1_796_992_440_000, arriveBy = false),
    )
  }

  @Test
  fun `train ahead of time has a negative delay`() {
    val early =
      StopTime(Instant.parse("2026-12-11T12:34:00Z"), Instant.parse("2026-12-11T12:32:00Z"))

    assertEquals(-2, early.delayMinutes)
  }

  @Test
  fun `delay of part of a minute is counted in whole minutes`() {
    val late =
      StopTime(Instant.parse("2026-12-11T12:34:00Z"), Instant.parse("2026-12-11T12:35:40Z"))

    assertEquals(1, late.delayMinutes)
  }

  @Test
  fun `changed track with the planned one`() = runTest {
    val plan = JourneyRecordings.HBF_TO_ZOO
    val from = legObject(plan, itinerary = 0, leg = 1, "from")
    val changed =
      editLeg(
        plan,
        itinerary = 0,
        leg = 1,
        mapOf("from" to JsonObject(from + ("track" to json("15")))),
      )

    val stop = journeys(changed).first().legs[1].from

    assertEquals("15", stop.track)
    assertEquals("16", stop.plannedTrack)
  }

  // Requirement: Cancelled legs and connections

  @Test
  fun `Cancelled train in a connection marks the leg and the connection`() = runTest {
    val cancelled =
      editLeg(
        JourneyRecordings.HBF_TO_ZOO,
        itinerary = 1,
        leg = 1,
        mapOf("cancelled" to json(true)),
      )

    val journeys = journeys(cancelled)

    assertTrue(journeys[1].legs[1].isCancelled)
    assertTrue(journeys[1].isCancelled)
    assertFalse(journeys[1].legs[0].isCancelled)
    assertFalse(journeys[0].isCancelled)
  }
}
