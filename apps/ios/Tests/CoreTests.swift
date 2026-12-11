import OehpehenvauCore
import Testing

struct CoreTests {
    @Test func `app links the Kotlin core`() {
        #expect(Core.shared.NAME == "Öhpehenvau core")
    }
}
