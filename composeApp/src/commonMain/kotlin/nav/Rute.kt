package com.laporkampus.nav

import kotlinx.serialization.Serializable

/** Rute beranda yang menampilkan daftar laporan kampus. */
@Serializable object RuteBeranda

/** Rute form pembuatan laporan baru. */
@Serializable object RuteForm

/** Rute layar detail laporan dengan argumen id bertipe Int. */
@Serializable data class RuteDetail(val id: Int)

/** Rute tab asisten AI. */
@Serializable object RuteAsisten

/** Rute tab profil pelapor. */
@Serializable object RuteProfil
