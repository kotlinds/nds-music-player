import SwiftUI

@main
struct iOSApp: App {
    var body: some Scene {
        DocumentGroup(viewing: NdsDocument.self) { file in
            if let path = file.fileURL?.path {
                NdsDocumentView(filePath: path)
            }
        }
    }
}
