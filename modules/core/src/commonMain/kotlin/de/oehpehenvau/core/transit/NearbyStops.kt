package de.oehpehenvau.core.transit

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

/**
 * A stop near a position, see `place-search` "Stops near a position".
 *
 * @property distanceMeters the great-circle distance from the position, in whole metres
 */
data class NearbyStop(
  val name: String,
  val id: String,
  val position: Position,
  val distanceMeters: Int,
  val lineKinds: List<LineKind>,
)

/** A stop of `/api/v6/map/stops`, with the fields the app reads. */
@Serializable
internal class MapStop(
  val name: String,
  val stopId: String,
  val lat: Double,
  val lon: Double,
  val modes: List<String> = listOf(),
) {
  companion object {
    val listReader = ListSerializer(serializer())
  }
}

/** The stops of [stops] within [radiusMeters] of [center], nearest first. */
internal fun nearest(stops: List<MapStop>, center: Position, radiusMeters: Int): List<NearbyStop> =
  stops
    .map { stop ->
      val position = Position(stop.lat, stop.lon)
      NearbyStop(
        stop.name,
        stop.stopId,
        position,
        distanceMeters(center, position).roundToInt(),
        LineKind.ofModes(stop.modes),
      )
    }
    .filter { it.distanceMeters <= radiusMeters }
    .sortedBy { it.distanceMeters }

/** The corners `min` and `max` of the box around the circle of [radiusMeters] around [center]. */
internal fun boxAround(center: Position, radiusMeters: Int): Pair<Position, Position> {
  val latitudeDelta = radiusMeters / METERS_PER_DEGREE
  val longitudeDelta = radiusMeters / (METERS_PER_DEGREE * cos(center.latitude.radians))
  return Position(center.latitude - latitudeDelta, center.longitude - longitudeDelta) to
    Position(center.latitude + latitudeDelta, center.longitude + longitudeDelta)
}

/** The great-circle distance between [from] and [to], by the haversine formula. */
internal fun distanceMeters(from: Position, to: Position): Double {
  val latitudeDelta = (to.latitude - from.latitude).radians
  val longitudeDelta = (to.longitude - from.longitude).radians
  val haversine =
    sin(latitudeDelta / 2) * sin(latitudeDelta / 2) +
      cos(from.latitude.radians) *
        cos(to.latitude.radians) *
        sin(longitudeDelta / 2) *
        sin(longitudeDelta / 2)
  return 2 * EARTH_RADIUS_METERS * asin(sqrt(haversine))
}

private const val EARTH_RADIUS_METERS = 6_371_000.0

private const val METERS_PER_DEGREE = EARTH_RADIUS_METERS * PI / 180

private val Double.radians: Double
  get() = this * PI / 180
