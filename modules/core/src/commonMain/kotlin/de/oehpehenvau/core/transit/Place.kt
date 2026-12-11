package de.oehpehenvau.core.transit

/** A position on earth, in degrees. */
data class Position(val latitude: Double, val longitude: Double) {

  /** The position as MOTIS takes it in a query: `latitude,longitude`. */
  internal val query: String
    get() = "$latitude,$longitude"
}

/** What a found place is, see `place-search` "Places found by text". */
enum class PlaceKind {
  STOP,
  ADDRESS,
  PLACE,
}

/**
 * A stop, address or place found by text.
 *
 * @property id the source's ID, to start or end a journey at; null for addresses, which only have
 *   their [position]
 * @property town the town or district the place is in, if the source knows it
 * @property lineKinds the kinds of lines serving a stop; empty for addresses and places
 */
data class Place(
  val name: String,
  val kind: PlaceKind,
  val position: Position,
  val town: String?,
  val id: String?,
  val lineKinds: List<LineKind>,
)
