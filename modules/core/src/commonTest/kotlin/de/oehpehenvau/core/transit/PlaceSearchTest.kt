package de.oehpehenvau.core.transit

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

/** Covers `place-search`. */
class PlaceSearchTest {

  private val path = "/api/v1/geocode"

  private val cologne = Position(50.9430, 6.9589)

  @Test
  fun `recorded answers are read with their numbers in exponent form`() {
    assertEquals(
      listOf(2, 1, 0),
      listOf(
          PlaceRecordings.BERLIN_HBF,
          PlaceRecordings.INVALIDENSTRASSE_50,
          PlaceRecordings.NO_MATCH,
        )
        .map { TransitousClient.json.decodeFromString(GeocodeMatch.listReader, it).size },
    )
  }

  // Requirement: Places found by text

  @Test
  fun `Stop found by its name is the first result with its position and town`() = runTest {
    val transitous = FakeTransitous().answer(path, PlaceRecordings.BERLIN_HBF)

    val places = transitous.client().searchPlaces("Berlin Hbf", near = null)

    assertEquals(
      Place(
        name = "Berlin Hauptbahnhof",
        kind = PlaceKind.STOP,
        position = Position(52.52498, 13.369114000000001),
        town = "Berlin",
        id = "at-Railway-Current-Reference-Data-2026_de:11000:900003200:1:51",
        lineKinds =
          listOf(
            LineKind.S_BAHN,
            LineKind.U_BAHN,
            LineKind.TRAM,
            LineKind.BUS,
            LineKind.REGIONAL_TRAIN,
            LineKind.LONG_DISTANCE_TRAIN,
          ),
      ),
      places.first(),
    )
    assertEquals("Berlin Hbf", transitous.lastRequest.parameter("text"))
  }

  @Test
  fun `Address found by street and number is in Berlin without an ID`() = runTest {
    val transitous = FakeTransitous().answer(path, PlaceRecordings.INVALIDENSTRASSE_50)

    val address =
      transitous.client().searchPlaces("Invalidenstraße 50 Berlin", near = null).single()

    assertEquals(PlaceKind.ADDRESS, address.kind)
    assertEquals("Invalidenstraße 50-51", address.name)
    assertEquals("Berlin", address.town)
    assertNull(address.id)
    assertTrue(address.lineKinds.isEmpty())
  }

  @Test
  fun `Search without a match returns no results`() = runTest {
    val transitous = FakeTransitous().answer(path, PlaceRecordings.NO_MATCH)

    assertEquals(listOf(), transitous.client().searchPlaces("xqzjvwpk qqq", near = null))
  }

  // Requirement: Search favours places near the rider

  @Test
  fun `Search near the rider passes the rider's position`() = runTest {
    val transitous = FakeTransitous().answer(path, PlaceRecordings.NO_MATCH)

    transitous.client().searchPlaces("Hauptbahnhof", near = cologne)

    assertEquals("50.943,6.9589", transitous.lastRequest.parameter("place"))
  }

  @Test
  fun `Search without a position passes none`() = runTest {
    val transitous = FakeTransitous().answer(path, PlaceRecordings.NO_MATCH)

    transitous.client().searchPlaces("Hauptbahnhof", near = null)

    assertNull(transitous.lastRequest.parameter("place"))
  }
}
