import ActivityKit
import SwiftUI
import WidgetKit

struct TripLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: TripActivityAttributes.self) { context in
            VStack(alignment: .leading, spacing: 4) {
                Text(context.state.nextStep)
                    .font(.headline)
                Text("Ankunft \(context.state.arrival, style: .time) · \(context.attributes.destinationName)")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding()
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    Text(context.state.lineName ?? "")
                        .font(.headline)
                }
                DynamicIslandExpandedRegion(.trailing) {
                    Text(context.state.arrival, style: .time)
                }
                DynamicIslandExpandedRegion(.bottom) {
                    Text(context.state.nextStep)
                }
            } compactLeading: {
                Image(systemName: context.state.phase == .planFailed ? "exclamationmark.triangle.fill" : "tram.fill")
            } compactTrailing: {
                Text(context.state.arrival, style: .time)
            } minimal: {
                Image(systemName: "tram.fill")
            }
        }
    }
}
