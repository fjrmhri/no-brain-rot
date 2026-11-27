package com.fjrmhri.nobrainrot.logika

import java.time.DayOfWeek

/** Format teks nilai yang disimpan, sesuai skema penyimpanan. */
object Kodek {

    fun aturanKeTeks(a: AturanApp): String =
        "${a.paket}:${if (a.batasSesi) 1 else 0}:${if (a.ikutJadwal) 1 else 0}"

    fun aturanDariTeks(s: String): AturanApp? {
        val b = s.split(':')
        if (b.size != 3 || b[0].isEmpty()) return null
        return AturanApp(b[0], b[1] == "1", b[2] == "1")
    }

    fun rentangKeTeks(r: List<Rentang>): String = r.joinToString(";") { "${it.mulaiMenit}-${it.selesaiMenit}" }

    fun rentangDariTeks(s: String?): List<Rentang> {
        if (s.isNullOrBlank()) return emptyList()
        return s.split(';').mapNotNull { bagian ->
            val b = bagian.split('-')
            val m = b.getOrNull(0)?.toIntOrNull()
            val e = b.getOrNull(1)?.toIntOrNull()
            if (b.size == 2 && m != null && e != null && m in 0..1439 && e in 0..1439 && m != e) Rentang(m, e) else null
        }
    }

    fun hariKeTeks(h: Set<DayOfWeek>): String = h.sortedBy { it.value }.joinToString("") { it.value.toString() }

    fun hariDariTeks(s: String?): Set<DayOfWeek> {
        if (s == null) return DayOfWeek.values().toSet()
        return s.mapNotNull { c -> c.digitToIntOrNull()?.takeIf { it in 1..7 }?.let { DayOfWeek.of(it) } }.toSet()
    }

    fun sesiKeTeks(s: StatusSesi): String = "${s.hariEpoch}:${s.sisaMs}:${s.berjalanSejakMs ?: "-"}"

    fun sesiDariTeks(s: String?): StatusSesi? {
        val b = s?.split(':') ?: return null
        if (b.size != 3) return null
        val hari = b[0].toLongOrNull() ?: return null
        val sisa = b[1].toLongOrNull() ?: return null
        val sejak = if (b[2] == "-") null else (b[2].toLongOrNull() ?: return null)
        return StatusSesi(hari, sisa, sejak)
    }

    /** Format "HHMM-HHMM;HHMM-HHMM" untuk penerima uji. */
    fun rentangDariJamTeks(s: String): List<Rentang> = s.split(';').filter { it.isNotBlank() }.map { bagian ->
        val (a, b) = bagian.split('-')
        Rentang(a.take(2).toInt() * 60 + a.drop(2).toInt(), b.take(2).toInt() * 60 + b.drop(2).toInt())
    }

    fun formatJam(menitHari: Int): String = "%02d.%02d".format(menitHari / 60, menitHari % 60)
}
