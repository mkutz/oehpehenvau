# Öhpehenvau

A no-nonsense public transport app for Germany, starting on iPhone (Apple Watch and Android to follow), that always has a Plan B.
Pick a connection, start navigating, and when the plan obviously fails – stop missed, train too late for the connection, bus gone – the app notices from your position and live data and shows how to still get there from where you are now.

- **Plan A at a glance:** connections as columns on a time axis, with live times, delays and tight transfers marked.
- **Plan B when it counts:** in navigation mode the app compares your position with the plan and offers alternatives as soon as it fails, also in the Live Activity and the Dynamic Island.
- **No clutter:** native iOS, German interface, one orange accent for the moments that matter.

> Work in progress: nothing works yet beyond the project skeleton. See [`openspec/changes`](openspec/changes) for what is being built next.


## What the app will do

- Start from the nearest stop to your current location, or pick another one nearby or on the map
- Suggest frequent and recent destinations and favourites
- Search for departure or arrival at a time, or just "Jetzt"
- Show connections as a vertical timeline chart: swipe for earlier and later ones, with a moving now line
- Show a connection step by step, with transfer buffers and walking routes
- Navigate a connection, with the next step in large type, on the lock screen and in the Dynamic Island
- Notice when the plan fails and show the alternatives from where you are now

Timetable and live data come from [Transitous](https://transitous.org) (MOTIS, with GTFS and GTFS-RT feeds).
Its [usage policy](https://transitous.org/api/) asks for more than the client already does (identifying itself with a `User-Agent`):

- a visible link to [transitous.org/sources](https://transitous.org/sources/), with the first screen that shows data;
- coordination in the [Transitous Matrix channel](https://matrix.to/#/%23transitous:matrix.spline.de) before a release, as Plan B may make more than 720 journey searches a day;
- no commercial use.


## Repository layout

| Path | What |
|---|---|
| [`openspec/`](openspec) | Specs (`specs/`, the current truth) and proposed changes (`changes/`) |
| [`modules/core`](modules/core) | Kotlin Multiplatform core, shared by the apps |
| [`apps/ios`](apps/ios) | iOS app (SwiftUI), project generated with XcodeGen from [`project.yml`](apps/ios/project.yml) |
| [`apps/ios/App`](apps/ios/App) | The app itself |
| [`apps/ios/Widgets`](apps/ios/Widgets) | Widget extension with the Live Activity |
| [`apps/ios/Shared`](apps/ios/Shared) | Code used by the app and the widget extension |
| [`apps/ios/Tests`](apps/ios/Tests) | Unit tests (Swift Testing) |
| [`tools/scenario-check`](tools/scenario-check) | Checks that every spec scenario has a test |

## Building

Requires JDK 21+:

```bash
./gradlew check
```

For the iOS app, requires Xcode and [XcodeGen](https://github.com/yonaskolb/XcodeGen). Xcode builds the Kotlin core with Gradle and looks for a JDK in `JAVA_HOME`, the macOS JDK registry, SDKMAN and Android Studio, see [`apps/ios/build-core.sh`](apps/ios/build-core.sh):

```bash
xcodegen --spec apps/ios/project.yml && open apps/ios/Oehpehenvau.xcodeproj
```

Run the tests from the command line:

```bash
xcodebuild test -project apps/ios/Oehpehenvau.xcodeproj -scheme Oehpehenvau -destination 'platform=iOS Simulator,name=iPhone 18 Pro'
```

To run it on an iPhone, put your development team into `apps/ios/Signing.local.xcconfig` (ignored by git; the team ID is shown in Xcode under Settings › Accounts):

```
DEVELOPMENT_TEAM = ABCDE12345
```


## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).


## License

[Apache-2.0](LICENSE)
