package de.oehpehenvau.core.transit

import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Covers `place-search` "Stops near a position" and "Each nearby station once". */
class NearbyStopsTest {

  private val path = "/api/v6/map/stops"

  private val center = Position(52.5, 13.4)

  /** A stop [meters] north of [center], as the source answers it. */
  private fun stopNorth(name: String, meters: Int) =
    """{"name":"$name","stopId":"$name","lat":${center.latitude + meters / 111_194.9},""" +
      """"lon":${center.longitude},"modes":["BUS"]}"""

  @Test
  fun `distance of one degree of latitude`() {
    assertEquals(
      111_195,
      distanceMeters(Position(52.0, 13.0), Position(53.0, 13.0)).roundToInt(),
    )
  }

  @Test
  fun `box around a circle`() {
    val (min, max) = boxAround(center, 300)
    assertEquals(300, distanceMeters(center, Position(max.latitude, center.longitude)).roundToInt())
    assertEquals(300, distanceMeters(center, Position(center.latitude, min.longitude)).roundToInt())
  }

  @Test
  fun `request asks for grouped stops in the box around the circle`() = runTest {
    val transitous = FakeTransitous().answer(path, "[]")

    transitous.client().nearbyStops(center, radiusMeters = 300)

    val (min, max) = boxAround(center, 300)
    assertEquals(min.query, transitous.lastRequest.parameter("min"))
    assertEquals(max.query, transitous.lastRequest.parameter("max"))
    assertEquals("true", transitous.lastRequest.parameter("grouped"))
  }

  // Requirement: Stops near a position

  @Test
  fun `Nearest stop first`() = runTest {
    val transitous =
      FakeTransitous()
        .answer(
          path,
          "[${stopNorth("A", 120)},${stopNorth("B", 40)},${stopNorth("C", 300)}]",
        )

    val stops = transitous.client().nearbyStops(center, radiusMeters = 500)

    assertEquals(
      listOf("B" to 40, "A" to 120, "C" to 300),
      stops.map { it.name to it.distanceMeters },
    )
  }

  @Test
  fun `Stops beyond the distance left out`() = runTest {
    val transitous =
      FakeTransitous().answer(path, "[${stopNorth("Near", 200)},${stopNorth("Far", 450)}]")

    val stops = transitous.client().nearbyStops(center, radiusMeters = 300)

    assertEquals(listOf("Near"), stops.map { it.name })
  }

  // Requirement: Each nearby station once

  @Test
  fun `Station listed by several feeds is one stop with all its line kinds`() = runTest {
    val transitous = FakeTransitous().answer(path, StopRecordings.AROUND_BERLIN_HBF)

    val stops = transitous.client().nearbyStops(StopRecordings.BERLIN_HBF, radiusMeters = 300)

    val station = stops.single { it.name == "Berlin Hauptbahnhof" }
    assertEquals(0, station.distanceMeters)
    assertEquals(
      listOf(
        LineKind.S_BAHN,
        LineKind.U_BAHN,
        LineKind.TRAM,
        LineKind.BUS,
        LineKind.REGIONAL_TRAIN,
        LineKind.LONG_DISTANCE_TRAIN,
      ),
      station.lineKinds,
    )
    // Katharina-Paulus-Str., in a corner of the box, is about 330 m away.
    assertEquals(
      listOf(
        "Berlin Hauptbahnhof",
        "Clara-Jaschke-Str. (Berlin)",
        "Lehrter Str./Invalidenstr. (Berlin)",
      ),
      stops.map { it.name },
    )
  }
}
