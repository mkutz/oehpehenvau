package de.oehpehenvau.core.transit

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

/** Covers `journey-planning` "Earlier and later connections". */
class JourneyPagingTest {

  private val query =
    JourneyQuery(
      JourneyEnd.AtPosition(Position(52.525, 13.3691)),
      JourneyEnd.AtPosition(Position(52.5076, 13.3326)),
      Instant.parse("2026-12-11T12:30:00Z"),
      arriveBy = true,
    )

  private val transitous = FakeTransitous().answer("/api/v6/plan", JourneyRecordings.HBF_TO_ZOO)

  private fun assertSameQuery() {
    val first = transitous.requests.first()
    listOf("fromPlace", "toPlace", "time", "arriveBy").forEach {
      assertEquals(first.parameter(it), transitous.lastRequest.parameter(it), it)
    }
  }

  @Test
  fun `Later connections after the first ones ask with the later cursor and the same query`() =
    runTest {
      val client = transitous.client()
      val first = client.searchJourneys(query)

      val later = client.laterJourneys(first)

      assertEquals("LATER|1796993160", transitous.lastRequest.parameter("pageCursor"))
      assertSameQuery()
      assertEquals(query, later.query)
    }

  @Test
  fun `earlier connections ask with the earlier cursor and the same query`() = runTest {
    val client = transitous.client()
    val first = client.searchJourneys(query)

    client.earlierJourneys(first)

    assertEquals("EARLIER|1796992260", transitous.lastRequest.parameter("pageCursor"))
    assertSameQuery()
  }

  @Test
  fun `first search asks without a cursor`() = runTest {
    transitous.client().searchJourneys(query)

    assertEquals(null, transitous.lastRequest.parameter("pageCursor"))
  }

  @Test
  fun `page without a later cursor has no later connections`() = runTest {
    val client = transitous.client()
    val last = client.searchJourneys(query).copy(laterCursor = null)

    assertEquals(listOf(), client.laterJourneys(last).journeys)
    assertEquals(1, transitous.requests.size)
  }
}
