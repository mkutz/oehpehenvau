import Foundation
import Testing
@testable import Oehpehenvau

struct TripActivityAttributesTests {
    @Test func contentStateRoundTripsThroughJSON() throws {
        let state = TripActivityAttributes.ContentState(
            phase: .planFailed,
            nextStep: "Aussteigen in 2 Min",
            lineName: "S1",
            arrival: Date(timeIntervalSince1970: 1_800_000_000)
        )
        let data = try JSONEncoder().encode(state)
        let decoded = try JSONDecoder().decode(TripActivityAttributes.ContentState.self, from: data)
        #expect(decoded == state)
    }
}
