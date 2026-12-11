package de.oehpehenvau.core.transit

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

/**
 * Covers `journey-planning` "Connections between two places", "Departure or arrival time" and "Line
 * colour from the source".
 */
class JourneySearchTest {

  private val path = "/api/v6/plan"

  private val hauptbahnhof =
    Place(
      "Berlin Hauptbahnhof",
      PlaceKind.STOP,
      Position(52.52498, 13.369114),
      "Berlin",
      "at-Railway-Current-Reference-Data-2026_de:11000:900003200:1:51",
      listOf(),
    )

  private val rider = Position(52.525, 13.3691)

  private val zoo = Position(52.5076, 13.3326)

  private fun query(time: Instant? = null, arriveBy: Boolean = false) =
    JourneyQuery(JourneyEnd.AtPosition(rider), JourneyEnd.AtPosition(zoo), time, arriveBy)

  private suspend fun search(query: JourneyQuery = query()): Pair<JourneyPage, FakeTransitous> {
    val transitous = FakeTransitous().answer(path, JourneyRecordings.HBF_TO_ZOO)
    return transitous.client().searchJourneys(query) to transitous
  }

  // Requirement: Connections between two places

  @Test
  fun `Connection with one train has three legs and no transfer with the S5 from track 16`() =
    runTest {
      val (page, _) = search()

      val journey = page.journeys.first()
      assertEquals(
        listOf(LineKind.WALK, LineKind.S_BAHN, LineKind.WALK),
        journey.legs.map { it.kind },
      )
      assertEquals(0, journey.transfers)
      assertEquals(10, journey.durationMinutes)
      val train = journey.legs[1]
      assertEquals("S5", train.lineName)
      assertEquals("S Westkreuz (Berlin)", train.direction)
      assertEquals("S+U Berlin Hauptbahnhof", train.from.name)
      assertEquals("16", train.from.track)
      assertEquals("S+U Zoologischer Garten Bhf (Berlin)", train.to.name)
      assertEquals("6", train.to.track)
      assertEquals(Instant.parse("2026-12-11T12:33:00Z"), journey.departure.time)
      assertEquals(Instant.parse("2026-12-11T12:43:00Z"), journey.arrival.time)
    }

  @Test
  fun `connections ordered by departure`() = runTest {
    val (page, _) = search()

    assertEquals(listOf("S5", "S7"), page.journeys.map { it.legs[1].lineName })
  }

  @Test
  fun `Journey from the rider's position starts with the walk to the first stop`() = runTest {
    val (page, transitous) = search()

    assertEquals("52.525,13.3691", transitous.lastRequest.parameter("fromPlace"))
    val walk = page.journeys.first().legs.first()
    assertEquals(LineKind.WALK, walk.kind)
    assertNull(walk.from.id)
    assertEquals("S+U Berlin Hauptbahnhof", walk.to.name)
  }

  @Test
  fun `journey from a stop asks by the stop's ID`() = runTest {
    val (_, transitous) =
      search(
        JourneyQuery(JourneyEnd.AtPlace(hauptbahnhof), JourneyEnd.AtPosition(zoo), null, false)
      )

    assertEquals(hauptbahnhof.id, transitous.lastRequest.parameter("fromPlace"))
    assertEquals("52.5076,13.3326", transitous.lastRequest.parameter("toPlace"))
  }

  @Test
  fun `journey to an address asks by its position`() = runTest {
    val address =
      Place(
        "Invalidenstraße 50-51",
        PlaceKind.ADDRESS,
        Position(52.5, 13.3),
        "Berlin",
        null,
        listOf(),
      )

    val (_, transitous) =
      search(JourneyQuery(JourneyEnd.AtPosition(rider), JourneyEnd.AtPlace(address), null, false))

    assertEquals("52.5,13.3", transitous.lastRequest.parameter("toPlace"))
  }

  // Requirement: Departure or arrival time

  @Test
  fun `Arrival by a time asks for connections arriving by it`() = runTest {
    val (_, transitous) = search(query(Instant.parse("2026-12-11T18:00:00Z"), arriveBy = true))

    assertEquals("2026-12-11T18:00:00Z", transitous.lastRequest.parameter("time"))
    assertEquals("true", transitous.lastRequest.parameter("arriveBy"))
  }

  @Test
  fun `departure at a time asks for connections departing then`() = runTest {
    val (_, transitous) = search(query(Instant.parse("2026-12-11T16:55:00Z")))

    assertEquals("2026-12-11T16:55:00Z", transitous.lastRequest.parameter("time"))
    assertNull(transitous.lastRequest.parameter("arriveBy"))
  }

  @Test
  fun `Departure now by default asks without a time`() = runTest {
    val (_, transitous) = search()

    assertNull(transitous.lastRequest.parameter("time"))
    assertNull(transitous.lastRequest.parameter("arriveBy"))
  }

  // Requirement: Line colour from the source

  @Test
  fun `S5 with its colour`() = runTest {
    val (page, _) = search()

    val legs = page.journeys.first().legs
    assertEquals("eb7405", legs[1].lineColor)
    assertNull(legs[0].lineColor)
  }
}
