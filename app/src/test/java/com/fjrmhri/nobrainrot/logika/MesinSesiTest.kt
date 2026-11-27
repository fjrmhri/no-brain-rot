package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MesinSesiTest {

    private val normal = MesinSesi(KonfigurasiWaktu.dari(60_000L), ZONA)
    private val cepat = MesinSesi(KonfigurasiWaktu.dari(1_000L), ZONA)

    @Test
    fun mulaiDurasi() {
        val t = waktu(23, 10, 0)
        val s = normal.mulai(10, t)
        assertEquals(600_000L, s.sisaMs)
        assertEquals(t, s.berjalanSejakMs)
        assertEquals(normal.hariEpoch(t), s.hariEpoch)
        assertEquals(t + 600_000L, normal.waktuHabis(s))
    }

    @Test
    fun keluarLaluMasukMenjagaSisa() {
        val t = waktu(23, 10, 0)
        val s1 = normal.mulai(10, t)
        val s2 = normal.jeda(s1, t + 180_000L)
        assertEquals(420_000L, s2.sisaMs)
        assertNull(s2.berjalanSejakMs)
        val t2 = t + 3_600_000L
        val s3 = normal.berlaku(s2, t2)
        assertNotNull(s3)
        assertEquals(420_000L, normal.sisaSaatIni(s3!!, t2))
        val s4 = normal.lanjut(s3, t2)
        assertEquals(t2 + 420_000L, normal.waktuHabis(s4))
    }

    @Test
    fun habisMenghasilkanKunciTepat60Menit() {
        val habis = waktu(23, 10, 10)
        assertEquals(habis + 3_600_000L, normal.kunciSampai(habis))
    }

    @Test
    fun sesiKemarinHangus() {
        val s = normal.jeda(normal.mulai(10, waktu(23, 22, 0)), waktu(23, 22, 2))
        assertNotNull(normal.berlaku(s, waktu(23, 23, 59)))
        assertNull(normal.berlaku(s, waktu(24, 0, 0)))
    }

    @Test
    fun sesiBerjalanMelewatiTengahMalamTidakDipotong() {
        val s = normal.mulai(10, waktu(23, 23, 55))
        assertNotNull(normal.berlaku(s, waktu(24, 0, 1)))
    }

    @Test
    fun sesiSisaNolDianggapTidakAda() {
        val t = waktu(23, 10, 0)
        val s = normal.jeda(normal.mulai(5, t), t + 400_000L)
        assertEquals(0L, s.sisaMs)
        assertNull(normal.berlaku(s, t + 400_001L))
    }

    @Test
    fun kunciMelewatiTengahMalamTetapBerlaku() {
        val habis = waktu(23, 23, 30)
        val kunci = normal.kunciSampai(habis)
        assertEquals(waktu(24, 0, 30), kunci)
        val p = PenilaiJadwal(JadwalBlokir.KOSONG, ZONA)
        val aksi = Pemutus.putuskan(AturanApp("x", true, false), waktu(24, 0, 10), p, kunci, false, 0L)
        assertEquals(Aksi.Blokir(AlasanBlokir.KUNCI, kunci), aksi)
    }

    @Test
    fun pemulihanBelumHabis() {
        val t = waktu(23, 10, 0)
        val s = normal.mulai(10, t)
        val h = normal.pulihkan(s, t + 120_000L)
        assertNull(h.kunciSampaiMs)
        assertEquals(StatusSesi(s.hariEpoch, 480_000L, null), h.sesi)
    }

    @Test
    fun pemulihanSudahHabisKunciDariWaktuHabis() {
        val t = waktu(23, 10, 0)
        val s = normal.mulai(10, t)
        val h = normal.pulihkan(s, t + 900_000L)
        assertNull(h.sesi)
        assertEquals(t + 600_000L + 3_600_000L, h.kunciSampaiMs)
    }

    @Test
    fun pemulihanSesiTidakBerjalanTidakBerubah() {
        val s = StatusSesi(1L, 5_000L, null)
        assertEquals(HasilPulih(s, null), normal.pulihkan(s, waktu(23, 10, 0)))
        assertEquals(HasilPulih(null, null), normal.pulihkan(null, waktu(23, 10, 0)))
    }

    @Test
    fun skalaMsPerMenit() {
        val t = waktu(23, 10, 0)
        assertEquals(5_000L, cepat.mulai(5, t).sisaMs)
        assertEquals(t + 60_000L, cepat.kunciSampai(t))
        assertTrue(KonfigurasiWaktu.dari(1_000L).jedaMs == 5_000L)
        assertEquals(30_000L, KonfigurasiWaktu.dari(1_000L).ambangKembaliMs)
    }
}
