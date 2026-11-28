package com.fjrmhri.nobrainrot.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.Konstanta
import com.fjrmhri.nobrainrot.logika.PengolahPin
import com.fjrmhri.nobrainrot.logika.StatusPercobaan

class AktivitasPin : Activity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var judul: TextView
    private lateinit var galat: TextView
    private lateinit var wadahTitik: LinearLayout
    private lateinit var wadahKunci: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private var mode = MODE_VERIFIKASI
    private var pinPertama: String? = null
    private var masukan = ""
    private var ditolak = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_pin)
        penyimpanan = Penyimpanan(this)
        mode = intent.getStringExtra(EKSTRA_MODE) ?: MODE_VERIFIKASI
        if (mode == MODE_BUAT && penyimpanan.pin() != null) mode = MODE_VERIFIKASI
        if (mode == MODE_UBAH && !SesiPin.berlaku()) {
            finish()
            return
        }
        judul = findViewById(R.id.teks_judul)
        galat = findViewById(R.id.teks_galat)
        wadahTitik = findViewById(R.id.wadah_titik)
        wadahKunci = findViewById(R.id.wadah_kunci)
        findViewById<TextView>(R.id.teks_lupa).visibility = if (mode == MODE_VERIFIKASI) View.VISIBLE else View.GONE
        judul.setText(
            when (mode) {
                MODE_BUAT -> R.string.pin_buat_judul
                MODE_UBAH -> R.string.pin_ubah_judul
                else -> R.string.pin_verifikasi_judul
            },
        )
        buatTitik()
        buatKeypad()
    }

    override fun onResume() {
        super.onResume()
        if (mode == MODE_VERIFIKASI) perbaruiPenolakan()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
    }

    private fun buatTitik() {
        val ukuran = dp(10)
        repeat(Konstanta.PIN_MAKS) { i ->
            val v = View(this)
            val lp = LinearLayout.LayoutParams(ukuran, ukuran)
            if (i > 0) lp.marginStart = dp(14)
            wadahTitik.addView(v, lp)
        }
        perbaruiTitik()
    }

    private fun perbaruiTitik() {
        for (i in 0 until wadahTitik.childCount) {
            wadahTitik.getChildAt(i).setBackgroundResource(if (i < masukan.length) R.drawable.titik_pin_isi else R.drawable.titik_pin_kosong)
        }
    }

    private fun buatKeypad() {
        val baris = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf(HAPUS, "0", OK))
        baris.forEach { isi ->
            val b = LinearLayout(this)
            b.orientation = LinearLayout.HORIZONTAL
            isi.forEach { k ->
                val t = TextView(this)
                t.text = when (k) {
                    HAPUS -> getString(R.string.kunci_hapus)
                    OK -> getString(R.string.tombol_ok)
                    else -> k
                }
                if (k == HAPUS) t.contentDescription = getString(R.string.kunci_hapus_deskripsi)
                t.typeface = Typeface.MONOSPACE
                t.textSize = if (k == OK) 18f else 24f
                t.gravity = Gravity.CENTER
                t.setBackgroundResource(R.drawable.tombol_kunci)
                t.setOnClickListener { tekan(k) }
                b.addView(t, LinearLayout.LayoutParams(0, dp(64), 1f))
            }
            wadahKunci.addView(b)
        }
    }

    private fun tekan(k: String) {
        if (ditolak) return
        when (k) {
            HAPUS -> masukan = masukan.dropLast(1)
            OK -> {
                val pin = masukan
                masukan = ""
                perbaruiTitik()
                if (mode == MODE_VERIFIKASI) verifikasi(pin) else buatAtauUbah(pin)
                return
            }
            else -> if (masukan.length < Konstanta.PIN_MAKS) masukan += k
        }
        if (galat.text.isNotEmpty() && !ditolak) galat.text = ""
        perbaruiTitik()
    }

    private fun verifikasi(pin: String) {
        val t = System.currentTimeMillis()
        val status = penyimpanan.percobaanPin()
        if (PengolahPin.ditolak(status, t)) {
            perbaruiPenolakan()
            return
        }
        if (!PengolahPin.valid(pin)) {
            galat.setText(R.string.pin_tidak_valid)
            return
        }
        val tersimpan = penyimpanan.pin() ?: return finish()
        if (PengolahPin.cocok(pin, tersimpan)) {
            penyimpanan.simpanPercobaanPin(StatusPercobaan(0, 0L))
            SesiPin.mulai()
            startActivity(Intent(this, AktivitasPengaturan::class.java))
            finish()
        } else {
            val baru = PengolahPin.setelahGagal(status, t)
            penyimpanan.simpanPercobaanPin(baru)
            if (PengolahPin.ditolak(baru, t)) perbaruiPenolakan() else galat.setText(R.string.pin_salah)
        }
    }

    private fun buatAtauUbah(pin: String) {
        if (!PengolahPin.valid(pin)) {
            galat.setText(R.string.pin_tidak_valid)
            return
        }
        val pertama = pinPertama
        if (pertama == null) {
            pinPertama = pin
            galat.text = ""
            judul.setText(R.string.pin_ulangi_judul)
            return
        }
        if (pertama != pin) {
            pinPertama = null
            galat.setText(R.string.pin_tidak_sama)
            judul.setText(if (mode == MODE_BUAT) R.string.pin_buat_judul else R.string.pin_ubah_judul)
            return
        }
        penyimpanan.simpanPin(PengolahPin.buat(pin))
        penyimpanan.simpanPercobaanPin(StatusPercobaan(0, 0L))
        Toast.makeText(this, R.string.pin_tersimpan, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun perbaruiPenolakan() {
        handler.removeCallbacksAndMessages(null)
        val sisa = penyimpanan.percobaanPin().tolakSampaiMs - System.currentTimeMillis()
        if (sisa <= 0L) {
            if (ditolak) galat.text = ""
            ditolak = false
            wadahKunci.alpha = 1f
            return
        }
        ditolak = true
        wadahKunci.alpha = 0.3f
        galat.text = getString(R.string.pin_ditolak, ((sisa + 999L) / 1000L).toInt())
        handler.postDelayed({ perbaruiPenolakan() }, 1000L)
    }

    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()

    companion object {
        const val EKSTRA_MODE = "mode"
        const val MODE_BUAT = "buat"
        const val MODE_VERIFIKASI = "verifikasi"
        const val MODE_UBAH = "ubah"
        private const val HAPUS = "hapus"
        private const val OK = "ok"
    }
}
