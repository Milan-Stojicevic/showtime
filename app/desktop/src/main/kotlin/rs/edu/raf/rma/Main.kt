package rs.edu.raf.rma

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import rs.edu.raf.rma.di.initKoin

fun main() {
    Napier.base(DebugAntilog())
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Showtime",
        ) {
            ShowtimeApp()
        }
    }
}
