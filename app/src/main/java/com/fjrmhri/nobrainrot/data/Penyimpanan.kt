package com.fjrmhri.nobrainrot.data

import android.content.Context
import android.content.SharedPreferences
import com.fjrmhri.nobrainrot.logika.AturanApp
import com.fjrmhri.nobrainrot.logika.JadwalBlokir
import com.fjrmhri.nobrainrot.logika.Kodek
import com.fjrmhri.nobrainrot.logika.Konstanta
import com.fjrmhri.nobrainrot.logika.PinTersimpan
import com.fjrmhri.nobrainrot.logika.StatusPercobaan
import com.fjrmhri.nobrainrot.logika.StatusSesi

class Penyimpanan(konteks: Context) {

    val prefs: SharedPreferences = konteks.applicationContext.getSharedPreferences(NAMA, Context.MODE_PRIVATE)

    fun aturan(): Map<String, AturanApp> =
        (prefs.getStringSet(K_ATURAN, null) ?: emptySet())
            .mapNotNull { Kodek.aturanDariTeks(it) }
            .associateBy { it.paket }

    fun simpanAturan(a: AturanApp) {
        val baru = aturan().toMutableMap()
        if (a.target) baru[a.paket] = a else baru.remove(a.paket)
        prefs.edit().putStringSet(K_ATURAN, baru.values.map { Kodek.aturanKeTeks(it) }.toSet()).apply()
    }

    fun jadwal(): JadwalBlokir = JadwalBlokir(
        Kodek.rentangDariTeks(prefs.getString(K_RENTANG, null)),
        Kodek.hariDariTeks(prefs.getString(K_HARI, null)),
    )

    fun simpanJadwal(j: JadwalBlokir) {
        prefs.edit()
            .putString(K_RENTANG, Kodek.rentangKeTeks(j.rentang))
            .putString(K_HARI, Kodek.hariKeTeks(j.hariAktif))
            .apply()
    }

    fun sesi(paket: String): StatusSesi? = Kodek.sesiDariTeks(prefs.getString(K_SESI + paket, null))

    fun simpanSesi(paket: String, s: StatusSesi?) {
        val e = prefs.edit()
        if (s == null) e.remove(K_SESI + paket) else e.putString(K_SESI + paket, Kodek.sesiKeTeks(s))
        e.apply()
    }

    fun semuaSesi(): Map<String, StatusSesi> = prefs.all.keys
        .filter { it.startsWith(K_SESI) }
        .mapNotNull { k -> sesi(k.removePrefix(K_SESI))?.let { k.removePrefix(K_SESI) to it } }
        .toMap()

    fun kunciSampai(paket: String): Long = prefs.getLong(K_KUNCI + paket, 0L)

    fun simpanKunci(paket: String, sampaiMs: Long) {
        val e = prefs.edit()
        if (sampaiMs <= 0L) e.remove(K_KUNCI + paket) else e.putLong(K_KUNCI + paket, sampaiMs)
        e.apply()
    }

    fun tambahBuka(hariEpoch: Long, paket: String) = tambah(kunciStat(hariEpoch, paket, "buka"))

    fun tambahTolak(hariEpoch: Long, paket: String) = tambah(kunciStat(hariEpoch, paket, "tolak"))

    fun jumlahBuka(hariEpoch: Long, paket: String): Int = prefs.getInt(kunciStat(hariEpoch, paket, "buka"), 0)

    fun jumlahTolak(hariEpoch: Long, paket: String): Int = prefs.getInt(kunciStat(hariEpoch, paket, "tolak"), 0)

    fun pangkasStatistik(hariIni: Long) {
        val batas = hariIni - Konstanta.SIMPAN_STATISTIK_HARI
        val buang = prefs.all.keys.filter { k ->
            k.startsWith(K_STAT) && (k.removePrefix(K_STAT).substringBefore('_').toLongOrNull() ?: 0L) <= batas
        }
        if (buang.isEmpty()) return
        val e = prefs.edit()
        buang.forEach { e.remove(it) }
        e.apply()
    }

    fun pin(): PinTersimpan? {
        val h = prefs.getString(K_PIN_HASH, null) ?: return null
        val g = prefs.getString(K_PIN_GARAM, null) ?: return null
        return PinTersimpan(h, g)
    }

    fun simpanPin(p: PinTersimpan) {
        prefs.edit().putString(K_PIN_HASH, p.hashB64).putString(K_PIN_GARAM, p.garamB64).apply()
    }

    fun percobaanPin(): StatusPercobaan =
        StatusPercobaan(prefs.getInt(K_PIN_GAGAL, 0), prefs.getLong(K_PIN_TOLAK, 0L))

    fun simpanPercobaanPin(s: StatusPercobaan) {
        prefs.edit().putInt(K_PIN_GAGAL, s.gagal).putLong(K_PIN_TOLAK, s.tolakSampaiMs).apply()
    }

    fun hapusSemua() {
        prefs.edit().clear().apply()
    }

    private fun tambah(kunci: String) {
        prefs.edit().putInt(kunci, prefs.getInt(kunci, 0) + 1).apply()
    }

    private fun kunciStat(hariEpoch: Long, paket: String, jenis: String) = "$K_STAT${hariEpoch}_${paket}_$jenis"

    companion object {
        const val NAMA = "nobrainrot"
        const val K_ATURAN = "aturan"
        const val K_RENTANG = "jadwal_rentang"
        const val K_HARI = "jadwal_hari"
        const val K_SESI = "sesi_"
        const val K_KUNCI = "kunci_"
        const val K_STAT = "stat_"
        const val K_PIN_HASH = "pin_hash"
        const val K_PIN_GARAM = "pin_garam"
        const val K_PIN_GAGAL = "pin_gagal"
        const val K_PIN_TOLAK = "pin_tolak_sampai"
    }
}
