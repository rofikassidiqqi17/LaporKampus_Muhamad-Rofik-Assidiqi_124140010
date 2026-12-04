package com.laporkampus.ui

/** Menjalankan blok aksi sebanyak [kali] kali dengan indeks 1 sampai [kali]. */
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    require(kali >= 0) { "Jumlah pengulangan tidak boleh negatif" }
    for (indeks in 1..kali) {
        aksi(indeks)
    }
}
