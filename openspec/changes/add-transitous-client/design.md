# Design

## Context

`modules/core` is an empty Kotlin Multiplatform module (JVM and iOS) that the iOS app links as the static framework `OehpehenvauCore`; see proposal.md for why the client goes there.

Transitous runs MOTIS 2 at `https://api.transitous.org` with an OpenAPI description (`openapi.yaml` in motis-project/motis). The endpoints this change needs:

| Need | Endpoint | Notes |
|---|---|---|
| Place search | `GET /api/v1/geocode` | `text`, `place` + `placeBias` for the rider's position, `language` |
| Nearby stops | `GET /api/v6/map/stops` | bounding box `min`/`max`; `grouped=true` merges a station's platforms and feeds into one stop with all modes (Berlin Hbf: 67 entries → 1) |
| Journeys | `GET /api/v6/plan` | `fromPlace`/`toPlace` as stop ID or `lat,lon`, `time`, `arriveBy`, `pageCursor`; answers `previousPageCursor`/`nextPageCursor` and an opaque itinerary `id` |
| Refresh | `GET /api/v6/refresh-itinerary` | `itineraryId`; marked experimental by MOTIS |

Observed in the live answers: times are UTC ISO-8601 strings with `scheduledStartTime`/`startTime` and a `realTime` flag per leg; numbers can come in exponent form (`5.252498E1`, `-2E0` for a level); `cancelled` is missing on walks; `routeColor` is hex without `#`.

The usage policy asks for a `User-Agent` with app, version and contact; a visible link to transitous.org/sources; no commercial use; and coordination when an app makes more than about 720 `/plan` requests a day.

## Goals / Non-Goals

**Goals:**
- One entry point in the core, usable from Swift with `async`/`throws` and later from Android.
- A public model in the app's terms (see the specs) that does not change when MOTIS's answers do.
- Every spec scenario tested on the JVM without network, from recorded answers.

**Non-Goals:**
- Polling or any automatic refresh: the caller decides when to refresh.
- Retrying failed requests: the app decides, knowing the kind of failure.
- A second source behind an interface: a self-hosted MOTIS is the same API with another base URL.

## Decisions

### Ktor client with kotlinx.serialization

Ktor 3 is the HTTP client: it is multiplatform, has the Darwin engine for iOS (URLSession, so system proxy, VPN and App Transport Security apply) and OkHttp for the JVM and a later Android app, and a `MockEngine` for tests.
JSON is read with kotlinx.serialization, with `ignoreUnknownKeys` and lenient number parsing for the exponent form (see `transit-data-access` "Unknown fields tolerated").
Alternatives: platform clients behind `expect`/`actual` (URLSession and java.net.http) would avoid the dependency but double the code and need two test setups.

### Internal answer types, public app model

The answers are read into `internal` serializable classes that mirror MOTIS's JSON and are mapped to public types: `Place` (stop, address or place), `NearbyStop`, `Journey`, `Leg`, `StopTime` (planned and live time, track), `LineKind` and a `JourneyPage`.
Modes are read as strings and mapped to `LineKind`, so a new MOTIS mode becomes `OTHER` instead of failing (spec "Unknown mode").
Alternative: generating the client from `openapi.yaml`. It would expose MOTIS's whole API to Swift, including hundreds of fields and endpoints the app never uses, and the generators for KMP are immature.

Mapping of modes, per `journey-planning` "Line kinds": `SUBURBAN` → S-Bahn; `SUBWAY`, `METRO` → U-Bahn; `TRAM` → tram; `BUS`, `COACH` → bus; `REGIONAL_RAIL`, `REGIONAL_FAST_RAIL`, `RAIL` → regional train; `HIGHSPEED_RAIL`, `LONG_DISTANCE`, `NIGHT_RAIL` → long-distance train; `FERRY` → ferry; `WALK` → walk; anything else → other.

### Times as `kotlin.time.Instant`

Times are `kotlin.time.Instant` (stable in the Kotlin standard library), with the delay computed in whole minutes from the planned and live time. Showing them in Europe/Berlin is the app's job. For Swift, each time also offers epoch milliseconds, so the app can build a `Date` without conversion helpers in the core.

### Paging keeps the query

A `JourneyPage` holds its connections, the query it came from, and MOTIS's earlier and later cursors. The client's `earlierJourneys(page)` and `laterJourneys(page)` repeat the page's query with the cursor, so the caller cannot mix up options between pages (spec "Earlier and later connections"). They are on the client rather than the page, so a page stays a plain value without a client inside.

### Refresh through `refresh-itinerary`

Refreshing uses the itinerary `id` from the journey search with `/api/v6/refresh-itinerary`. MOTIS marks this endpoint experimental, but it is the only way to get the same connection back with current live data; searching again and matching the legs is the fallback if it goes away (see Risks).

A connection the source no longer knows could not be produced on 2026-12-11: a connection that had left, and one whose trip ID was changed, both refreshed with 200. As the ID comes from the source itself, any 4xx answer to a refresh is read as `NotFound`; a 5xx stays `SourceFailed`.

### Failures as one exception type

Swift only sees Kotlin exceptions from functions annotated `@Throws`, and then as `Error` it can catch with `try`. Every public `suspend` function is annotated `@Throws(TransitException::class)`; `TransitException` is a sealed class with `Unreachable` (network errors and timeouts), `SourceFailed` (5xx), `Overloaded` (429), `Rejected` (other 4xx, with MOTIS's `error` message) and `NotFound` (refresh of an unknown connection).
Alternative: a sealed result type. Kotlin's generic sealed classes reach Swift without their type parameters, which makes every call site cast.

### Client configuration

The client is constructed with the app version and, optionally, a base URL (default `https://api.transitous.org`) and an HTTP engine (for tests). The `User-Agent` is `Oehpehenvau/<version> (+https://github.com/mkutz/oehpehenvau)`. All requests ask for `language=de`.

### Nearby stops from a bounding box

`map/stops` takes a box, not a radius: the client asks for the box around the circle, computes each stop's great-circle distance, drops those outside the radius and sorts nearest first (spec "Stops near a position").

### Tests from recorded answers

Answers of the live API, recorded once and cut to what a test needs, are kept as Kotlin string constants in `commonTest` (reading resource files in common tests needs per-platform code). Tests run the client against a `MockEngine` that also checks the requests it gets. One Swift test in `apps/ios/Tests` calls a search on a client with an unreachable base URL and catches `TransitException.Unreachable`, checking that `async` and `throws` reach Swift.

## Risks / Trade-offs

- [`refresh-itinerary` is experimental and may change without a version bump] → Its use is in one place behind `refresh()`; if it breaks, refresh by searching again from the connection's first stop and departure, and matching trips.
- [Plan B re-planning could exceed the 720 `/plan` requests a day that need coordination] → This change makes no automatic requests; before a public release, ask in the Transitous Matrix channel, and consider a self-hosted MOTIS (only the base URL changes).
- [Kotlin types in Swift are not `Sendable` under Swift 6 strict concurrency] → Public model types are immutable; the app calls the client from one actor and copies results into its own view models.
- [Ktor and the Kotlin/Native framework add to the app's size] → Accepted for a client shared with Android; check the size when the first screen ships.
- [Recorded answers drift from the live API] → Unknown fields are tolerated by design; re-record when MOTIS's API version (`v6`) changes.

## Resolved Questions

- A station's ID from `map/stops` with `grouped=true` (e.g. `at-Railway-Current-Reference-Data-2026_de:11000:900003200:1:51` for Berlin Hauptbahnhof) is accepted by `plan` as `fromPlace`, so journeys start from a nearby stop by its ID (checked on 2026-12-11).
