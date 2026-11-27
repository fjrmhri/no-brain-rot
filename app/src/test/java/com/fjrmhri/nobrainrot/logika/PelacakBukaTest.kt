package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PelacakBukaTest {

    private val p = "com.instagram.android"

    @Test
    fun kembaliKurang30DetikSetelahLolosTanpaJeda() {
        val l = PelacakBuka(30_000L)
        assertFalse(l.masuk(p, 0L))
        l.tandaiLolos(p)
        l.keluar(p, 10_000L)
        assertTrue(l.masuk(p, 39_999L))
        l.keluar(p, 50_000L)
        assertTrue(l.masuk(p, 60_000L))
    }

    @Test
    fun kembaliMinimal30DetikJedaLagi() {
        val l = PelacakBuka(30_000L)
        l.tandaiLolos(p)
        l.keluar(p, 10_000L)
        assertFalse(l.masuk(p, 40_000L))
        assertFalse(l.sudahLolos(p))
    }

    @Test
    fun keluarSaatJedaLaluKembaliCepatJedaLagi() {
        val l = PelacakBuka(30_000L)
        assertFalse(l.masuk(p, 0L))
        l.batalkanLolos(p)
        l.keluar(p, 2_000L)
        assertFalse(l.masuk(p, 5_000L))
    }

    @Test
    fun lolosLaluKeluarSaatJedaBerikutnyaTidakBisaDilewati() {
        val l = PelacakBuka(30_000L)
        l.tandaiLolos(p)
        l.keluar(p, 1_000L)
        assertFalse(l.masuk(p, 40_000L))
        l.keluar(p, 41_000L)
        assertFalse(l.masuk(p, 42_000L))
    }

    @Test
    fun paketLainTidakTerpengaruh() {
        val l = PelacakBuka(30_000L)
        l.tandaiLolos(p)
        l.keluar(p, 1_000L)
        assertFalse(l.masuk("com.lain", 2_000L))
        assertTrue(l.masuk(p, 3_000L))
    }
}
