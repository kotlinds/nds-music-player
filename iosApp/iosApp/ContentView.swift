import ComposeApp
import SwiftUI
import UniformTypeIdentifiers

// MARK: - Document type

struct NdsDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.ndsRom] }

    var data: Data

    init(configuration: ReadConfiguration) throws {
        guard let fileData = configuration.file.regularFileContents else {
            throw CocoaError(.fileReadCorruptFile)
        }
        data = fileData
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: data)
    }
}

extension UTType {
    static let ndsRom = UTType(importedAs: "me.nathanfallet.ndsmusicplayer.nds")
}

// MARK: - Document view

struct NdsDocumentView: View {
    let document: NdsDocument

    var body: some View {
        ComposeView(romData: document.data)
            .ignoresSafeArea()
    }
}

// MARK: - Compose bridge

struct ComposeView: UIViewControllerRepresentable {
    let romData: Data

    func makeUIViewController(context: Context) -> UIViewController {
        let bytes = [UInt8](romData)
        let kotlinBytes = KotlinByteArray(size: Int32(bytes.count))
        for (i, byte) in bytes.enumerated() {
            kotlinBytes.set(index: Int32(i), value: Int8(bitPattern: byte))
        }
        return MainViewControllerKt.MainViewController(romData: kotlinBytes)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
