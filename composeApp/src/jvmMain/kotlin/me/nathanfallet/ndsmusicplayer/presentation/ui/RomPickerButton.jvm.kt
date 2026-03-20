package me.nathanfallet.ndsmusicplayer.presentation.ui

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
actual fun RomPickerButton(onRomPicked: (ByteArray) -> Unit) {
    Button(onClick = {
        val chooser = JFileChooser().apply {
            fileFilter = FileNameExtensionFilter("Nintendo DS ROM (*.nds)", "nds")
        }
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            onRomPicked(chooser.selectedFile.readBytes())
        }
    }) {
        Text("Open ROM…")
    }
}
