package com.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Contoh urutan modifier padding luar -> background -> padding dalam -> clickable. */
@Composable
fun ContohModifier(onKlik: () -> Unit = {}) {
    Text(
        text = "Diproses",
        modifier = Modifier
            .padding(16.dp)
            .background(Color(0xFFF6EDCF))
            .padding(8.dp)
            .clickable { onKlik() },
    )
}
