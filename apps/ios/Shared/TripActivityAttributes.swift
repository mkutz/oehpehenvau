import ActivityKit
import Foundation

/// Live Activity for a trip in navigation mode. Shared by the app and the widget extension.
struct TripActivityAttributes: ActivityAttributes {
    enum Phase: String, Codable, Hashable {
        /// Plan A is working ("Unterwegs").
        case underway
        /// Plan A failed, an alternative is recommended ("Plan geplatzt").
        case planFailed
    }

    struct ContentState: Codable, Hashable {
        var phase: Phase
        /// The next step in short form, e.g. "Aussteigen in 2 Min".
        var nextStep: String
        /// Line label of the current or next leg, e.g. "S1".
        var lineName: String?
        var arrival: Date
    }

    var destinationName: String
}
