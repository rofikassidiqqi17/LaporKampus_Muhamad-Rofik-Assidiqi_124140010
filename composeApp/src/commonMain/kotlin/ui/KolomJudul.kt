package com.laporkampus.ui

import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Contoh komponen input stateful yang menyimpan state teksnya sendiri. */
@Composable
fun KolomJudul() {
    var teks by remember { mutableStateOf("") }
    TextField(
        value = teks,
        onValueChange = { teks = it },
    )
}
