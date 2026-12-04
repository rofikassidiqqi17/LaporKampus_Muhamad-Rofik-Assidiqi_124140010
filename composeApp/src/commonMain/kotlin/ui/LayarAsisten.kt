package com.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Layar placeholder tab Asisten dengan input catatan tersimpan untuk menguji state antar-tab. */
@Composable
fun LayarAsisten() {
    var pertanyaan by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Asisten AI, diisi di pertemuan 9", color = Color.Gray)
        KolomTeks(
            label = "Tanya Asisten",
            value = pertanyaan,
            onValueChange = { pertanyaan = it },
        )
    }
}
