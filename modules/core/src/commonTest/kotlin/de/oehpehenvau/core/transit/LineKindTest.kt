package de.oehpehenvau.core.transit

import kotlin.test.Test
import kotlin.test.assertEquals

/** Covers `journey-planning` "Line kinds". */
class LineKindTest {

  private fun kinds(vararg modes: String) = modes.map(LineKind::ofMode)

  @Test
  fun `Kinds of trains`() {
    assertEquals(
      listOf(
        LineKind.S_BAHN,
        LineKind.U_BAHN,
        LineKind.REGIONAL_TRAIN,
        LineKind.REGIONAL_TRAIN,
        LineKind.LONG_DISTANCE_TRAIN,
        LineKind.LONG_DISTANCE_TRAIN,
        LineKind.LONG_DISTANCE_TRAIN,
      ),
      kinds(
        "SUBURBAN",
        "SUBWAY",
        "REGIONAL_RAIL",
        "REGIONAL_FAST_RAIL",
        "HIGHSPEED_RAIL",
        "LONG_DISTANCE",
        "NIGHT_RAIL",
      ),
    )
  }

  @Test
  fun `Kinds of road and water`() {
    assertEquals(
      listOf(LineKind.BUS, LineKind.BUS, LineKind.TRAM, LineKind.FERRY, LineKind.WALK),
      kinds("BUS", "COACH", "TRAM", "FERRY", "WALK"),
    )
  }

  @Test
  fun `Unknown mode`() {
    assertEquals(listOf(LineKind.OTHER, LineKind.OTHER), kinds("CABLE_CAR", "HOVERCRAFT"))
  }

  @Test
  fun `other trains and metro`() {
    assertEquals(
      listOf(LineKind.REGIONAL_TRAIN, LineKind.U_BAHN),
      kinds("RAIL", "METRO"),
    )
  }

  @Test
  fun `kinds of a stop's modes each once in a fixed order`() {
    assertEquals(
      listOf(LineKind.TRAM, LineKind.BUS),
      LineKind.ofModes(listOf("BUS", "TRAM", "COACH")),
    )
  }
}
