package com.fjrmhri.nobrainrot.logika

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

class PenilaiJadwal(private val jadwal: JadwalBlokir, private val zona: ZoneId) {

    private val bisaAktif: Boolean get() = jadwal.rentang.isNotEmpty() && jadwal.hariAktif.isNotEmpty()

    fun sedangAktif(t: Long): Boolean = bisaAktif && aktifPada(waktu(t))

    fun akhirBlokir(t: Long): Long {
        var w = batasMenitBerikutnya(t)
        val batas = w.plusDays(BATAS_CARI_HARI)
        while (w.isBefore(batas)) {
            if (!aktifPada(w)) return w.toInstant().toEpochMilli()
            w = w.plusMinutes(1)
        }
        return batas.toInstant().toEpochMilli()
    }

    fun mulaiBlokirBerikutnya(t: Long): Long? {
        if (!bisaAktif) return null
        var w = batasMenitBerikutnya(t)
        val batas = w.plusDays(BATAS_CARI_HARI)
        while (w.isBefore(batas)) {
            if (aktifPada(w)) return w.toInstant().toEpochMilli()
            w = w.plusMinutes(1)
        }
        return null
    }

    private fun waktu(t: Long): ZonedDateTime = Instant.ofEpochMilli(t).atZone(zona)

    private fun batasMenitBerikutnya(t: Long): ZonedDateTime =
        waktu(t).truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)

    private fun aktifPada(w: ZonedDateTime): Boolean {
        val menit = w.hour * 60 + w.minute
        val hari = w.dayOfWeek
        val kemarin = hari.minus(1)
        return jadwal.rentang.any { r ->
            if (!r.lintasTengahMalam) {
                hari in jadwal.hariAktif && menit >= r.mulaiMenit && menit < r.selesaiMenit
            } else {
                (hari in jadwal.hariAktif && menit >= r.mulaiMenit) ||
                    (kemarin in jadwal.hariAktif && menit < r.selesaiMenit)
            }
        }
    }

    private companion object {
        const val BATAS_CARI_HARI = 8L
    }
}
