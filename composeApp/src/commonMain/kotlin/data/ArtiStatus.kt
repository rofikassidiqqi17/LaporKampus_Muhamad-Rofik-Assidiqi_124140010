package com.laporkampus.data

/** Mengelompokkan kode status HTTP berdasarkan ratusan menjadi penjelasan ringkas. */
fun artiStatus(kode: Int): String = when (kode / 100) {
    2 -> "berhasil"
    3 -> "dialihkan"
    4 -> "permintaan kita keliru"
    5 -> "server bermasalah"
    else -> "lainnya"
}
