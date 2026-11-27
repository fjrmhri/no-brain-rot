package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PengolahPinTest {

    @Test
    fun hashBerbedaDariTeksAsli() {
        val p = PengolahPin.buat("1234")
        assertNotEquals("1234", p.hashB64)
        assertFalse(p.hashB64.contains("1234"))
    }

    @Test
    fun verifikasiBenarDanSalah() {
        val p = PengolahPin.buat("482913")
        assertTrue(PengolahPin.cocok("482913", p))
        assertFalse(PengolahPin.cocok("482914", p))
        assertFalse(PengolahPin.cocok("48291", p))
    }

    @Test
    fun garamBerbedaTiapHash() {
        val a = PengolahPin.buat("1234")
        val b = PengolahPin.buat("1234")
        assertNotEquals(a.garamB64, b.garamB64)
        assertNotEquals(a.hashB64, b.hashB64)
    }

    @Test
    fun validasiPanjangDanDigit() {
        assertFalse(PengolahPin.valid("123"))
        assertTrue(PengolahPin.valid("1234"))
        assertTrue(PengolahPin.valid("123456"))
        assertFalse(PengolahPin.valid("1234567"))
        assertFalse(PengolahPin.valid("12a4"))
        assertFalse(PengolahPin.valid("12 4"))
        assertFalse(PengolahPin.valid(""))
    }

    @Test
    fun limaGagalDitolak60Detik() {
        var s = StatusPercobaan(0, 0L)
        repeat(4) { s = PengolahPin.setelahGagal(s, 1_000L) }
        assertEquals(4, s.gagal)
        assertFalse(PengolahPin.ditolak(s, 1_000L))
        s = PengolahPin.setelahGagal(s, 1_000L)
        assertTrue(PengolahPin.ditolak(s, 1_000L))
        assertTrue(PengolahPin.ditolak(s, 60_999L))
        assertFalse(PengolahPin.ditolak(s, 61_000L))
    }
}
