import Foundation
import OehpehenvauCore
import Testing

/// Checks that the Kotlin core's client reaches Swift with `async` and `throws`.
struct TransitousClientTests {
    @Test func `search on an unreachable source throws Unreachable`() async {
        // Nothing listens on the discard port of the own machine, so the connection is refused.
        let client = TransitousClient(appVersion: "0.1.0", baseUrl: "http://127.0.0.1:9")
        do {
            _ = try await client.searchPlaces(text: "Berlin Hbf", near: nil)
            Issue.record("The search did not fail")
        } catch {
            #expect((error as NSError).kotlinException is TransitException.Unreachable)
        }
    }

    @Test func `query time from a Swift date`() {
        let date = Date(timeIntervalSince1970: 1_796_992_440)
        let end = JourneyEnd.AtPosition(position: Position(latitude: 52.5, longitude: 13.4))
        let query = JourneyQuery.companion.atEpochMilliseconds(
            from: end, to: end,
            timeEpochMilliseconds: KotlinLong(value: Int64(date.timeIntervalSince1970 * 1000)),
            arriveBy: false)
        #expect(query.time?.toEpochMilliseconds() == 1_796_992_440_000)
    }
}
