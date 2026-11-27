package com.fjrmhri.nobrainrot.ui

import android.app.Activity
import android.content.Intent
import android.os.SystemClock
import com.fjrmhri.nobrainrot.logika.Konstanta

object SesiPin {
    private const val LAMA_MS = Konstanta.SESI_PIN_MENIT * 60_000L
    private var berlakuSampai = 0L

    fun mulai() {
        berlakuSampai = SystemClock.elapsedRealtime() + LAMA_MS
    }

    fun berlaku(): Boolean = SystemClock.elapsedRealtime() < berlakuSampai

    /** Memperpanjang sesi jika masih berlaku; false jika sudah kedaluwarsa. */
    fun perpanjang(): Boolean {
        if (!berlaku()) return false
        mulai()
        return true
    }

    fun akhiri() {
        berlakuSampai = 0L
    }
}

/** Layar pengaturan: hanya terbuka selama sesi PIN berlaku. */
abstract class AktivitasTerlindungi : Activity() {
    override fun onResume() {
        super.onResume()
        if (!SesiPin.perpanjang()) {
            startActivity(Intent(this, AktivitasUtama::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
            finish()
        }
    }
}
