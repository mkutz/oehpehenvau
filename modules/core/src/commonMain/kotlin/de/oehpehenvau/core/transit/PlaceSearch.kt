package de.oehpehenvau.core.transit

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

/** A match of `/api/v1/geocode`, with the fields the app reads. */
@Serializable
internal class GeocodeMatch(
  val type: String,
  val name: String,
  val id: String = "",
  val lat: Double,
  val lon: Double,
  val areas: List<Area> = listOf(),
  val modes: List<String> = listOf(),
) {

  @Serializable internal class Area(val name: String, val default: Boolean = false)

  fun toPlace() =
    Place(
      name = name,
      kind =
        when (type) {
          "STOP" -> PlaceKind.STOP
          "ADDRESS" -> PlaceKind.ADDRESS
          else -> PlaceKind.PLACE
        },
      position = Position(lat, lon),
      town = areas.firstOrNull { it.default }?.name,
      id = id.ifEmpty { null },
      lineKinds = LineKind.ofModes(modes),
    )

  companion object {
    val listReader = ListSerializer(serializer())
  }
}
