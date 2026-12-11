# Tasks

## 1. Dependencies and client skeleton

- [x] 1.1 Add Ktor (core, content negotiation, kotlinx JSON, Darwin, OkHttp, mock), kotlinx.serialization, kotlinx.coroutines (core, test) and the serialization plugin to `gradle/libs.versions.toml` at their current versions (checked with ctx7), and to `modules/core/build.gradle.kts` per source set; verify `./gradlew :modules:core:compileKotlinJvm :modules:core:compileKotlinIosSimulatorArm64` succeeds
- [x] 1.2 Add `TransitousClient` with app version, base URL (default `https://api.transitous.org`) and an optional engine; JSON reading with unknown keys ignored; the `User-Agent` and `language=de` on every request; and `TransitException` with `Unreachable`, `SourceFailed`, `Overloaded`, `Rejected` and `NotFound`. Add a `MockEngine` test helper that records requests and answers with recorded JSON; verify with tests `User-Agent of a search`, `No network`, `Source failing`, `Source overloaded` and `Request rejected` (all in `transit-data-access`)

## 2. Place search

- [x] 2.1 Record answers of `/api/v1/geocode` for "Berlin Hbf", "Invalidenstraße 50 Berlin" and a text without a match, cut them down, and keep them as constants in `commonTest`; verify they parse with the internal answer types
- [x] 2.2 Implement the search by text, mapping results to `Place` with name, kind, position and town, passing the rider's position as `place` with `placeBias` when known; verify with tests `Stop found by its name`, `Address found by street and number`, `Search without a match`, `Search near the rider` and `Search without a position`
- [x] 2.3 Record an answer of `/api/v6/map/stops` with `grouped=true` around Berlin Hauptbahnhof, and implement nearby stops: box around the circle, great-circle distance, stops outside the radius dropped, nearest first, line kinds from the modes; verify with tests `Nearest stop first`, `Stops beyond the distance left out` and `Station listed by several feeds`

## 3. Journeys

- [x] 3.1 Implement the mode mapping to `LineKind` as listed in design.md; verify with tests `Kinds of trains`, `Kinds of road and water` and `Unknown mode`
- [x] 3.2 Record an answer of `/api/v6/plan` from Berlin Hauptbahnhof to Zoologischer Garten, and implement the journey search from a place or a position, departing at or arriving by a time (default now), mapped to `Journey`, `Leg` and `StopTime` with tracks and the line colour; verify with tests `Connection with one train`, `Journey from the rider's position`, `Arrival by a time`, `Departure now by default` and `S5 with its colour`
- [x] 3.3 Implement planned and live times with the delay in whole minutes, and cancelled legs and connections, from recorded answers edited for a delay, a bus without live data and a cancelled train; verify with tests `Delayed departure`, `Time without live data` and `Cancelled train in a connection`
- [x] 3.4 Implement `JourneyPage` with `earlier()` and `later()` repeating the query with MOTIS's cursors; verify with test `Later connections after the first ones`
- [x] 3.5 Implement refreshing a connection through `/api/v6/refresh-itinerary`, with `NotFound` when the source no longer knows it, and decide the open question of design.md (stop ID or position from nearby stops) by one manual request; verify with tests `Connection refreshed with a new delay`, `Connection that cannot be refreshed` and `Answer with a new field`
- [x] 3.6 Make the times usable from Swift (epoch milliseconds) and annotate every public `suspend` function with `@Throws(TransitException::class)`; verify with a Swift test in `apps/ios/Tests` that a search on a client with an unreachable base URL throws `Unreachable`, run by `xcodebuild test`

## 4. Documentation and checks

- [x] 4.1 Describe the client in `CLAUDE.md` (module structure) and the Transitous usage policy duties left for the first screen (attribution link, request volume) in `README.md`; verify the links resolve
- [x] 4.2 Run `./gradlew check` and `xcodebuild test`, and verify both pass
- [x] 4.3 Run `./gradlew checkScenarios -Pchange=add-transitous-client` and verify every scenario of the change has a test

## Workflow follow-up

- Archive the change with `/openspec-archive-change` once it is merged.
