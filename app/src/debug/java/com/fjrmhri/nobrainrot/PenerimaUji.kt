package com.fjrmhri.nobrainrot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.AturanApp
import com.fjrmhri.nobrainrot.logika.JadwalBlokir
import com.fjrmhri.nobrainrot.logika.Kodek
import com.fjrmhri.nobrainrot.logika.PengolahPin

class PenerimaUji : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val s = Penyimpanan(context)
        when (intent.action) {
            "ATUR_APP" -> {
                val paket = intent.getStringExtra("paket") ?: return
                s.simpanAturan(AturanApp(paket, intent.getIntExtra("sesi", 0) == 1, intent.getIntExtra("jadwal", 0) == 1))
            }
            "ATUR_JADWAL" -> {
                val rentang = runCatching { Kodek.rentangDariJamTeks(intent.getStringExtra("rentang") ?: "") }.getOrDefault(emptyList())
                s.simpanJadwal(JadwalBlokir(rentang, Kodek.hariDariTeks(intent.getStringExtra("hari") ?: "1234567")))
            }
            "ATUR_PIN" -> s.simpanPin(PengolahPin.buat(intent.getStringExtra("pin") ?: return))
            "RESET" -> s.prefs.edit().clear().commit()
            "STATUS" -> {}
            else -> return
        }
        s.prefs.all.toSortedMap().forEach { (k, v) ->
            val nilai = if (v is Set<*>) v.sortedBy { it.toString() }.toString() else v.toString()
            Catat.d { "STATUS $k=$nilai" }
        }
        Catat.d { "UJI ${intent.action} selesai" }
    }
}
