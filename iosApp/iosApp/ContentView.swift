import ComposeApp
import SwiftUI
import UniformTypeIdentifiers

// MARK: - Document type (minimal — file reading happens in Kotlin)

struct NdsDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.ndsRom] }

    init(configuration: ReadConfiguration) throws {
        // File reading is handled by the Kotlin side via the file URL
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: Data())
    }
}

extension UTType {
    static let ndsRom = UTType(importedAs: "me.nathanfallet.ndsmusicplayer.nds")
}

// MARK: - Document view

struct NdsDocumentView: View {
    let filePath: String

    var body: some View {
        ComposeView(filePath: filePath)
            .ignoresSafeArea()
    }
}

// MARK: - Compose bridge

struct ComposeView: UIViewControllerRepresentable {
    let filePath: String

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(fileUrl: filePath)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
