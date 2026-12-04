package com.laporkampus

expect fun namaPlatform(): String

fun sapaan(): String =
    "LaporKampus berjalan di ${namaPlatform()}"
