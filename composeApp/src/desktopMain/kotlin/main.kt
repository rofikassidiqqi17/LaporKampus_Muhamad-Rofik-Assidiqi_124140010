package com.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() {
    println(sapaan())
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LaporKampus",
        ) {
            App()
        }
    }
}
