package com.laporkampus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformTest {
    @Test
    fun sapaanMengandungNamaPlatform() {
        val platform = namaPlatform()
        assertTrue(platform.isNotBlank(), "namaPlatform() tidak boleh kosong")
        assertEquals("LaporKampus berjalan di $platform", sapaan())
    }
}
