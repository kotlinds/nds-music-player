import SwiftUI

@main
struct iOSApp: App {
    var body: some Scene {
        DocumentGroup(viewing: NdsDocument.self) { file in
            NdsDocumentView(document: file.document)
        }
    }
}
