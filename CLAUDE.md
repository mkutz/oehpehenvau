# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.


## Project Overview

Öhpehenvau ("ÖPNV mit Plan B") is a public transport app for Germany that always has a Plan B: the rider navigates a chosen connection, and when it obviously fails the app offers the ways to still get there from where the rider is now.
iOS comes first; Apple Watch and an Android app may follow, sharing a Kotlin Multiplatform core.
Timetable and live data only come from open sources (Transitous/MOTIS, GTFS, GTFS-RT, OpenStreetMap).


## Spec-Driven Workflow

Behavior is specified with OpenSpec before it is implemented:

- `openspec/specs/` is the current truth, `openspec/changes/` holds proposed changes.
- Start new behavior with `/openspec-propose`, implement with `/openspec-apply-change`, finish with `/openspec-archive-change`.
- Every scenario in a spec delta needs a test that covers it: a test whose name starts with the scenario's name, or one marked `// Scenario: <name>` (`#` in shell test scripts).
  In Swift, name the test with a raw identifier (``@Test func `<name> …`()``) or a display name (`@Test("<name> …")`).
  Scenarios a unit test cannot check (UI, devices, workflow runs) go into `openspec/checked-by-hand.md` with how they are checked.
  `./gradlew check` fails on a scenario with neither; `./gradlew checkScenarios -Pchange=<name>` checks a change's delta before archiving.
- If code and spec disagree, raise it instead of silently changing either.


## Build Commands

```bash
# Run all checks (tests, formatting, scenario check)
./gradlew check

# Format code
./gradlew spotlessApply

# Core tests on the JVM / on the iOS simulator (needs Xcode)
./gradlew :modules:core:jvmTest
./gradlew :modules:core:iosSimulatorArm64Test

# iOS project (needs Xcode and XcodeGen)
xcodegen --spec apps/ios/project.yml
xcodebuild test -project apps/ios/Oehpehenvau.xcodeproj -scheme Oehpehenvau -destination 'platform=iOS Simulator,name=iPhone 18 Pro'

# Validate specs, and check that every scenario has a test (also part of check)
npx @fission-ai/openspec validate --all
./gradlew checkScenarios
```


## Module Structure

- **modules/core** - Kotlin Multiplatform (JVM + iOS) core: everything the apps share. No platform APIs.
  `de.oehpehenvau.core.transit` is the client of Transitous (MOTIS 2 API, `TransitousClient`): place search, nearby stops, journeys, refresh. Its tests run against recorded answers (`*Recordings.kt`, cut down with numbers kept as MOTIS writes them) through a `MockEngine` (`FakeTransitous`); they never use the network.
- **apps/ios** - iOS app, SwiftUI, iOS 17+, project generated with XcodeGen. Links the core as the static framework `OehpehenvauCore`, built by the pre-build script `build-core.sh`. `App` is the app, `Widgets` the widget extension with the Live Activity, `Shared` code used by both, `Tests` the unit tests (Swift Testing).
- **tools/scenario-check** - JVM tool checking that every spec scenario has a test or a stated check (`spec-checks`).
- **design/icon** - the app icon: `generate.py` (needs Inkscape and ImageMagick) writes the SVGs here, the app icon and launch logo into the iOS asset catalog and `.idea/icon.svg`. Change the icon there, never the PNGs.


## Code Conventions

- Kotlin, formatted with ktfmt Google style via Spotless (two-space indentation)
- Package root `de.oehpehenvau`, bundle ID prefix `de.oehpehenvau`
- Swift 6 with strict concurrency
- The interface text is German
- Prefer immutable data types
- Do not abbreviate variable names
- Test names describe behavior, e.g. `` `transfer with 2 minutes is marked as tight` ``
