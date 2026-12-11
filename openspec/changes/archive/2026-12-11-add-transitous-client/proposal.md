# Proposal

## Why

Every screen of the app (start, results, connection detail, navigation and Plan B) needs timetable and live data, and none of it exists yet.
Transitous (a community-run MOTIS server with GTFS and GTFS-RT for Germany and Europe) is the agreed prototype source; a client for it in the Kotlin Multiplatform core serves the iOS app now and an Android app later.

## What Changes

- A Transitous client in `modules/core`, for iOS and the JVM, that answers in the app's own terms instead of MOTIS's:
  - **Place search:** stops, addresses and places for a typed text, favouring results near the rider.
  - **Nearby stops:** the stops around a position, nearest first, each stop once even when several feeds list it.
  - **Journeys:** connections between two places or positions, departing after or arriving before a time, with earlier and later connections page by page.
  - **Live times:** planned and live times of every leg, the delay, cancellations, and tracks.
  - **Refreshing a journey:** the same connection again with current live data, for the detail and navigation screens.
  - **Line kinds:** each leg classified as S-Bahn, U-Bahn, tram, bus, regional train, long-distance train, ferry or walk, so both apps colour lines the same way.
- Requests that keep to the Transitous usage policy: an identifying `User-Agent` with the app's version and a contact.
- Failures reported as kinds the app can show differently: no connection to the server, the server failing, and nothing found.
- The iOS app calls the client from Swift; a small Swift test checks a search through the framework.

Out of scope:

- Any screen or UI; the attribution link to transitous.org/sources that the usage policy asks for comes with the first screen that shows data.
- Noticing that Plan A failed, and choosing alternatives (only the queries those need: a journey from the rider's current position).
- Departure boards of a stop, which no screen of the concept needs.
- Scooters, bikes and car sharing (GBFS), and walking-route tags from OpenStreetMap.
- The push backend for Live Activities, caching, offline use, and a self-hosted MOTIS server.
- Coordinating request volume with Transitous before a public release (a release task, see design.md).

## Capabilities

### New Capabilities

- `place-search`: finding stops, addresses and places by text, and the stops near a position.
- `journey-planning`: connections between two places at a time, paging to earlier and later ones, live times, cancellations, line kinds, and refreshing a chosen connection.
- `transit-data-access`: how the app talks to its timetable source: identifying itself as the usage policy requires, and the kinds of failure it reports.

### Modified Capabilities

None.

## Impact

- `modules/core`: new dependencies on Ktor (client, with the Darwin engine on iOS and an engine for the JVM), kotlinx.serialization and kotlinx.coroutines.
- `gradle/libs.versions.toml`: the new libraries and the serialization plugin.
- `apps/ios`: the framework gains public Kotlin types and `suspend` functions, seen from Swift as `async` functions.
- Network: the app now calls `https://api.transitous.org`.
