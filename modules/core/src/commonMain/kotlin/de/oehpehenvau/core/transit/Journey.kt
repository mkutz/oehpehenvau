package de.oehpehenvau.core.transit

import kotlin.time.Instant

/** Where a journey starts or ends: a found place, or a position such as the rider's. */
sealed class JourneyEnd {

  internal abstract val query: String

  /** A found place; an address, which has no ID, by its position. */
  data class AtPlace(val place: Place) : JourneyEnd() {
    override val query: String
      get() = place.id ?: place.position.query
  }

  /** A position, such as the rider's current one. */
  data class AtPosition(val position: Position) : JourneyEnd() {
    override val query: String
      get() = position.query
  }
}

/**
 * A departure or arrival, see `journey-planning` "Planned and live times".
 *
 * @property live the time by live data, or null when the source has none and [planned] is all there
 *   is
 */
data class StopTime(val planned: Instant, val live: Instant?) {

  /** The time to show: the live one where there is one. */
  val time: Instant
    get() = live ?: planned

  /** Whether [time] comes from live data. */
  val isLive: Boolean
    get() = live != null

  /** The delay in whole minutes, negative when early; null without live data. */
  val delayMinutes: Int?
    get() = live?.let { (it - planned).inWholeMinutes.toInt() }

  /** [time] in milliseconds since 1970, for Swift's `Date(timeIntervalSince1970:)`. */
  val timeEpochMilliseconds: Long
    get() = time.toEpochMilliseconds()

  /** [planned] in milliseconds since 1970. */
  val plannedEpochMilliseconds: Long
    get() = planned.toEpochMilliseconds()
}

/**
 * A stop of a leg.
 *
 * @property id the source's ID of the stop; null for the rider's position or an address
 * @property track the track or platform, by live data where there is one
 * @property plannedTrack the planned track, which differs from [track] when it changed
 */
data class LegStop(
  val name: String,
  val id: String?,
  val position: Position,
  val track: String?,
  val plannedTrack: String?,
)

/**
 * A part of a journey on one line, or on foot.
 *
 * @property lineName the line as riders know it, e.g. "S5"; null for walks
 * @property direction where the line is heading, e.g. "S Westkreuz (Berlin)"; null for walks
 * @property lineColor the line's own colour as six hex digits, e.g. "eb7405", if the source has one
 */
data class Leg(
  val kind: LineKind,
  val lineName: String?,
  val direction: String?,
  val lineColor: String?,
  val from: LegStop,
  val to: LegStop,
  val departure: StopTime,
  val arrival: StopTime,
  val isCancelled: Boolean,
)

/**
 * A connection from start to destination, see `journey-planning` "Connections between two places".
 *
 * @property id the source's ID of the connection, to refresh it
 */
data class Journey(
  val id: String,
  val legs: List<Leg>,
  val durationMinutes: Int,
  val transfers: Int,
) {

  val departure: StopTime
    get() = legs.first().departure

  val arrival: StopTime
    get() = legs.last().arrival

  /** Whether one of its legs is cancelled, see "Cancelled legs and connections". */
  val isCancelled: Boolean
    get() = legs.any { it.isCancelled }
}

/**
 * What a journey search asks for, see `journey-planning` "Departure or arrival time".
 *
 * @property time departing at or after, or with [arriveBy] arriving at or before this time; null
 *   for departing now
 */
data class JourneyQuery(
  val from: JourneyEnd,
  val to: JourneyEnd,
  val time: Instant?,
  val arriveBy: Boolean,
) {

  companion object {
    /** A query at [timeEpochMilliseconds] since 1970, or departing now when null; for Swift. */
    fun atEpochMilliseconds(
      from: JourneyEnd,
      to: JourneyEnd,
      timeEpochMilliseconds: Long?,
      arriveBy: Boolean,
    ) =
      JourneyQuery(
        from,
        to,
        timeEpochMilliseconds?.let { Instant.fromEpochMilliseconds(it) },
        arriveBy,
      )
  }
}

/** The connections of a journey search, ordered by departure. */
data class JourneyPage(
  val query: JourneyQuery,
  val journeys: List<Journey>,
  internal val earlierCursor: String?,
  internal val laterCursor: String?,
)
