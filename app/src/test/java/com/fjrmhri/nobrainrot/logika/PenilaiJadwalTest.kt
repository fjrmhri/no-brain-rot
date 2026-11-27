package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant

class PenilaiJadwalTest {

    private val semuaHari = DayOfWeek.values().toSet()

    private fun penilai(vararg r: Rentang, hari: Set<DayOfWeek> = semuaHari) =
        PenilaiJadwal(JadwalBlokir(r.toList(), hari), ZONA)

    @Test
    fun tanggalAcuanSenin() {
        assertEquals(DayOfWeek.MONDAY, Instant.ofEpochMilli(waktu(23, 12, 0)).atZone(ZONA).dayOfWeek)
    }

    @Test
    fun dalamRentangAktif() {
        val p = penilai(Rentang(menit(7, 0), menit(12, 0)))
        assertTrue(p.sedangAktif(waktu(23, 9, 30)))
        assertFalse(p.sedangAktif(waktu(23, 13, 0)))
        assertFalse(p.sedangAktif(waktu(23, 6, 59, 59)))
    }

    @Test
    fun tepatDiMulaiAktifTepatDiSelesaiTidak() {
        val p = penilai(Rentang(menit(7, 0), menit(12, 0)))
        assertTrue(p.sedangAktif(waktu(23, 7, 0)))
        assertTrue(p.sedangAktif(waktu(23, 11, 59, 59)))
        assertFalse(p.sedangAktif(waktu(23, 12, 0)))
    }

    @Test
    fun lintasTengahMalamMilikHariMulai() {
        val p = penilai(Rentang(menit(22, 0), menit(5, 0)), hari = setOf(DayOfWeek.MONDAY))
        assertTrue(p.sedangAktif(waktu(23, 23, 0)))
        assertTrue(p.sedangAktif(waktu(24, 3, 0)))
        assertFalse(p.sedangAktif(waktu(24, 23, 0)))
        assertFalse(p.sedangAktif(waktu(23, 3, 0)))
        assertFalse(p.sedangAktif(waktu(24, 5, 0)))
    }

    @Test
    fun hariTidakAktif() {
        val p = penilai(Rentang(menit(7, 0), menit(12, 0)), hari = setOf(DayOfWeek.MONDAY))
        assertTrue(p.sedangAktif(waktu(23, 8, 0)))
        assertFalse(p.sedangAktif(waktu(24, 8, 0)))
    }

    @Test
    fun akhirBlokirSederhana() {
        val p = penilai(Rentang(menit(7, 0), menit(12, 0)))
        assertEquals(waktu(23, 12, 0), p.akhirBlokir(waktu(23, 9, 17, 30)))
    }

    @Test
    fun rentangTumpangTindihDigabung() {
        val p = penilai(Rentang(menit(7, 0), menit(12, 0)), Rentang(menit(11, 0), menit(14, 0)), Rentang(menit(14, 0), menit(15, 30)))
        assertEquals(waktu(23, 15, 30), p.akhirBlokir(waktu(23, 8, 0)))
    }

    @Test
    fun akhirBlokirLintasTengahMalam() {
        val p = penilai(Rentang(menit(22, 0), menit(5, 0)))
        assertEquals(waktu(24, 5, 0), p.akhirBlokir(waktu(23, 23, 10)))
    }

    @Test
    fun akhirBlokirLintasTengahMalamBersambungHariBerikut() {
        val p = penilai(Rentang(menit(22, 0), menit(5, 0)), Rentang(menit(5, 0), menit(6, 0)))
        assertEquals(waktu(24, 6, 0), p.akhirBlokir(waktu(23, 23, 10)))
    }

    @Test
    fun mulaiBlokirBerikutnyaHariSama() {
        val p = penilai(Rentang(menit(13, 0), menit(14, 0)))
        assertEquals(waktu(23, 13, 0), p.mulaiBlokirBerikutnya(waktu(23, 10, 20, 15)))
    }

    @Test
    fun mulaiBlokirBerikutnyaLintasHari() {
        val p = penilai(Rentang(menit(7, 0), menit(8, 0)), hari = setOf(DayOfWeek.WEDNESDAY))
        assertEquals(waktu(25, 7, 0), p.mulaiBlokirBerikutnya(waktu(23, 9, 0)))
        val rabuDepan = java.time.LocalDateTime.of(2026, 12, 2, 7, 0).atZone(ZONA).toInstant().toEpochMilli()
        assertEquals(rabuDepan, p.mulaiBlokirBerikutnya(waktu(25, 8, 0)))
    }

    @Test
    fun jadwalKosong() {
        val p = PenilaiJadwal(JadwalBlokir.KOSONG, ZONA)
        assertFalse(p.sedangAktif(waktu(23, 9, 0)))
        assertNull(p.mulaiBlokirBerikutnya(waktu(23, 9, 0)))
        val tanpaHari = penilai(Rentang(menit(7, 0), menit(8, 0)), hari = emptySet())
        assertFalse(tanpaHari.sedangAktif(waktu(23, 7, 30)))
        assertNull(tanpaHari.mulaiBlokirBerikutnya(waktu(23, 6, 0)))
    }
}
