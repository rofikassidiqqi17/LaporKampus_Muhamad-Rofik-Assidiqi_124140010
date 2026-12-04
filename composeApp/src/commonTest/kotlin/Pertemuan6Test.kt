package com.laporkampus

import com.laporkampus.data.LaporanApi
import com.laporkampus.data.LaporanBaruDto
import com.laporkampus.data.LaporanDto
import com.laporkampus.data.SumberLaporanJaringan
import com.laporkampus.data.artiStatus
import com.laporkampus.data.keLaporan
import com.laporkampus.data.pasangKonfigurasiJaringan
import com.laporkampus.data.pesanUntuk
import com.laporkampus.model.Laporan
import com.laporkampus.model.StatusLaporan
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class Pertemuan6Test {
    @Test
    fun cekArtiStatusTermasuk3xx() {
        assertEquals("berhasil", artiStatus(200))
        assertEquals("berhasil", artiStatus(201))
        assertEquals("dialihkan", artiStatus(301))
        assertEquals("permintaan kita keliru", artiStatus(404))
        assertEquals("server bermasalah", artiStatus(503))
        assertEquals("lainnya", artiStatus(100))
    }

    @Test
    fun cekLaporanDtoMappingDanFallbackStatus() {
        val baru = LaporanDto(1, "Proyektor mati", "GKU 1", "Baru").keLaporan()
        assertIs<StatusLaporan.Baru>(baru.status)

        val diproses = LaporanDto(2, "AC mati", "GKU 2", "Diproses", petugas = "Pak Joko").keLaporan()
        assertIs<StatusLaporan.Diproses>(diproses.status)
        assertEquals("Pak Joko", diproses.status.petugas)

        val selesai = LaporanDto(3, "Keran bocor", "Perpus", "Selesai", catatan = "Diganti").keLaporan()
        assertIs<StatusLaporan.Selesai>(selesai.status)
        assertEquals("Diganti", selesai.status.catatan)

        val statusAsing = LaporanDto(4, "Lampu redup", "Aula", "StatusBaruServer").keLaporan()
        assertIs<StatusLaporan.Baru>(statusAsing.status)
    }

    @Test
    fun cekIgnoreUnknownKeysAktifVsMati(): Unit = runBlocking {
        val jsonDenganFieldTambahan = """{"id":7,"judul":"Proyektor mati","lokasi":"GKU 1","status":"Baru","created_at":"2026-12-04"}"""

        val clientAbaikan = HttpClient(MockEngine) {
            pasangKonfigurasiJaringan(ignoreUnknownKeys = true)
            engine {
                addHandler {
                    respond(
                        content = jsonDenganFieldTambahan,
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            }
        }
        val dto = clientAbaikan.get("https://contoh.local/laporan/7").body<LaporanDto>()
        assertEquals(7, dto.id)
        assertEquals("Proyektor mati", dto.judul)
        clientAbaikan.close()

        val clientKetat = HttpClient(MockEngine) {
            pasangKonfigurasiJaringan(ignoreUnknownKeys = false)
            engine {
                addHandler {
                    respond(
                        content = jsonDenganFieldTambahan,
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
            }
        }
        val error = assertFailsWith<Exception> {
            clientKetat.get("https://contoh.local/laporan/7").body<LaporanDto>()
        }
        println("UNKNOWN_KEY_ERROR=${error.message}")
        assertTrue(error.message?.contains("created_at") == true)
        clientKetat.close()
    }

    @Test
    fun cekLaporanApiDanSumberLaporanJaringan(): Unit = runBlocking {
        val metodeTercatat = mutableListOf<Pair<HttpMethod, String>>()
        var bodyPost = ""
        val mockEngine = MockEngine { request ->
            metodeTercatat += request.method to request.url.encodedPath
            when {
                request.method == HttpMethod.Get && request.url.encodedPath == "/laporan" -> respond(
                    content = """
                        [
                          {"id":1,"judul":"Proyektor mati","lokasi":"GKU 1","status":"Baru"},
                          {"id":2,"judul":"AC mati","lokasi":"GKU 2","status":"Diproses","petugas":"Pak Joko"}
                        ]
                    """.trimIndent(),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )

                request.method == HttpMethod.Get && request.url.encodedPath == "/laporan/2" -> respond(
                    content = """{"id":2,"judul":"AC mati","lokasi":"GKU 2","status":"Diproses","petugas":"Pak Joko"}""",
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )

                request.method == HttpMethod.Post && request.url.encodedPath == "/laporan" -> {
                    bodyPost = request.body.toByteArray().decodeToString()
                    respond(
                        content = """{"id":10,"judul":"Pintu macet","lokasi":"GKU 3","status":"Baru"}""",
                        status = HttpStatusCode.Created,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }

                else -> respond("Not found", HttpStatusCode.NotFound)
            }
        }

        val client = HttpClient(mockEngine) { pasangKonfigurasiJaringan() }
        val api = LaporanApi(client, baseUrl = "https://contoh.local")
        val sumber = SumberLaporanJaringan(api)

        val semua = sumber.semua()
        assertEquals(2, semua.size)
        assertIs<StatusLaporan.Diproses>(semua[1].status)

        val satu = sumber.ambil(2)
        assertEquals("AC mati", satu.judul)

        val pantauan = sumber.pantau(2).toList()
        assertEquals(1, pantauan.size)
        assertEquals(2, pantauan.first().id)

        val terkirim = sumber.kirim(Laporan(0, "Pintu macet", "GKU 3", null))
        assertEquals(10, terkirim.id)
        assertTrue(bodyPost.contains("Pintu macet"))
        assertTrue(
            metodeTercatat.containsAll(
                listOf(
                    HttpMethod.Get to "/laporan",
                    HttpMethod.Get to "/laporan/2",
                    HttpMethod.Post to "/laporan",
                ),
            ),
        )
        client.close()
    }

    @Test
    fun cekPesanUntukSemuaKasusException(): Unit = runBlocking {
        assertEquals(
            "Server terlalu lama menjawab. Coba lagi.",
            pesanUntuk(HttpRequestTimeoutException("https://contoh.local/laporan", 10_000)),
        )
        assertEquals(
            "Tidak bisa terhubung. Periksa internet.",
            pesanUntuk(RuntimeException("no internet")),
        )

        suspend fun tangkapHttp(status: HttpStatusCode): Throwable {
            val client = HttpClient(MockEngine) {
                pasangKonfigurasiJaringan()
                engine { addHandler { respond("err", status) } }
            }
            return try {
                client.get("https://contoh.local/laporan/99").body<String>()
                error("Harusnya melempar exception untuk status $status")
            } catch (e: Throwable) {
                e
            } finally {
                client.close()
            }
        }

        val err404 = tangkapHttp(HttpStatusCode.NotFound)
        assertIs<ClientRequestException>(err404)
        assertEquals("Laporan tidak ditemukan.", pesanUntuk(err404))

        val err400 = tangkapHttp(HttpStatusCode.BadRequest)
        assertIs<ClientRequestException>(err400)
        assertEquals("Permintaan ditolak server.", pesanUntuk(err400))

        val err500 = tangkapHttp(HttpStatusCode.InternalServerError)
        assertIs<ServerResponseException>(err500)
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", pesanUntuk(err500))
    }
}
