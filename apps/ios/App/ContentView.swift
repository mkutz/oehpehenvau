import SwiftUI

struct ContentView: View {
    var body: some View {
        NavigationStack {
            ContentUnavailableView(
                "Öhpehenvau",
                systemImage: "tram.fill",
                description: Text("ÖPNV mit Plan B")
            )
        }
    }
}

#Preview {
    ContentView()
}
