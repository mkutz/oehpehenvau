package de.oehpehenvau.core.transit

/**
 * The kinds of lines the apps tell apart and colour by the German conventions, see
 * `journey-planning` "Line kinds".
 */
enum class LineKind {
  WALK,
  S_BAHN,
  U_BAHN,
  TRAM,
  BUS,
  REGIONAL_TRAIN,
  LONG_DISTANCE_TRAIN,
  FERRY,
  OTHER;

  companion object {
    /** The kind of a MOTIS mode; modes the app does not know are [OTHER]. */
    fun ofMode(mode: String): LineKind =
      when (mode) {
        "WALK" -> WALK
        "SUBURBAN" -> S_BAHN
        "SUBWAY",
        "METRO" -> U_BAHN
        "TRAM" -> TRAM
        "BUS",
        "COACH" -> BUS
        "REGIONAL_RAIL",
        "REGIONAL_FAST_RAIL",
        "RAIL" -> REGIONAL_TRAIN
        "HIGHSPEED_RAIL",
        "LONG_DISTANCE",
        "NIGHT_RAIL" -> LONG_DISTANCE_TRAIN
        "FERRY" -> FERRY
        else -> OTHER
      }

    /** The kinds of [modes], each once, in the order of this enum. */
    internal fun ofModes(modes: List<String>): List<LineKind> =
      modes.map(::ofMode).distinct().sorted()
  }
}
