package com.laporkampus.ui

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Komponen input teks stateless yang menerima state dari pemanggil dan mengirim perubahan lewat callback. */
@Composable
fun KolomTeks(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    pesanGalat: String? = null,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = pesanGalat != null,
        supportingText = pesanGalat?.let { { Text(it) } },
        modifier = modifier,
    )
}
