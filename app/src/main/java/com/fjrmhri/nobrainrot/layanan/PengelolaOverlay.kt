package com.fjrmhri.nobrainrot.layanan

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.fjrmhri.nobrainrot.Catat
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.logika.Konstanta

class PengelolaOverlay(private val layanan: AccessibilityService) {

    enum class Jenis { JEDA, DURASI, PESAN }

    private val wm = layanan.getSystemService(WindowManager::class.java)
    private val konteks = ContextThemeWrapper(layanan, R.style.Tema_NoBrainRot)
    private val handler = Handler(Looper.getMainLooper())
    private var tampilan: View? = null

    var jenis: Jenis? = null
        private set
    var paket: String? = null
        private set

    val sedangTampil: Boolean get() = tampilan != null

    fun tampilJeda(paket: String, label: String, jumlahBuka: Int, jedaMs: Long, lanjut: () -> Unit, batal: () -> Unit) {
        val v = LayoutInflater.from(konteks).inflate(R.layout.overlay_jeda, null)
        v.findViewById<TextView>(R.id.teks_judul).text = layanan.getString(R.string.jeda_judul, label)
        v.findViewById<TextView>(R.id.teks_dibuka).text = layanan.getString(R.string.jeda_dibuka, jumlahBuka)
        val hitung = v.findViewById<TextView>(R.id.teks_hitung)
        val tombolLanjut = v.findViewById<TextView>(R.id.tombol_lanjut)
        tombolLanjut.setOnClickListener { lanjut() }
        v.findViewById<View>(R.id.tombol_tidak_jadi).setOnClickListener { batal() }
        val progres = v.findViewById<View>(R.id.garis_progres)
        progres.pivotX = 0f
        progres.animate().scaleX(1f).setDuration(jedaMs).setInterpolator(LinearInterpolator()).start()
        val selesaiPada = SystemClock.uptimeMillis() + jedaMs
        val detak = object : Runnable {
            override fun run() {
                if (tampilan !== v) return
                val sisa = selesaiPada - SystemClock.uptimeMillis()
                if (sisa <= 0L) {
                    hitung.text = "0"
                    tombolLanjut.isEnabled = true
                    tombolLanjut.animate().alpha(1f).setDuration(200L).start()
                    Catat.d { "jeda selesai, Lanjut aktif" }
                } else {
                    hitung.text = ((sisa + 999L) / 1000L).toString()
                    handler.postDelayed(this, minOf(sisa, (sisa - 1L) % 1000L + 1L))
                }
            }
        }
        pasang(v, Jenis.JEDA, paket)
        detak.run()
    }

    fun tampilPilihDurasi(paket: String, label: String, pilih: (Int) -> Unit, batal: () -> Unit) {
        val v = LayoutInflater.from(konteks).inflate(R.layout.overlay_durasi, null)
        v.findViewById<TextView>(R.id.teks_judul).text = layanan.getString(R.string.durasi_judul, label)
        v.findViewById<TextView>(R.id.teks_catatan).text = layanan.getString(R.string.durasi_catatan, label)
        val wadah = v.findViewById<LinearLayout>(R.id.wadah_durasi)
        val kerapatan = layanan.resources.displayMetrics.density
        val warna = layanan.getColor(R.color.teks_overlay)
        Konstanta.PILIHAN_DURASI_MENIT.forEach { menit ->
            val baris = LinearLayout(konteks)
            baris.orientation = LinearLayout.HORIZONTAL
            baris.gravity = Gravity.BOTTOM
            baris.setBackgroundResource(R.drawable.baris_overlay)
            val padding = (18 * kerapatan).toInt()
            baris.setPadding(0, padding, 0, padding)
            val angka = TextView(konteks)
            angka.text = menit.toString()
            angka.typeface = Typeface.MONOSPACE
            angka.textSize = 30f
            angka.setTextColor(warna)
            angka.includeFontPadding = false
            baris.addView(angka, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val satuan = TextView(konteks)
            satuan.setText(R.string.menit)
            satuan.textSize = 14f
            satuan.setTextColor(warna)
            baris.addView(satuan)
            baris.contentDescription = "$menit ${layanan.getString(R.string.menit)}"
            baris.setOnClickListener { pilih(menit) }
            wadah.addView(baris, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        v.findViewById<View>(R.id.tombol_tidak_jadi).setOnClickListener { batal() }
        pasang(v, Jenis.DURASI, paket)
    }

    fun tampilPesan(judul: String, keterangan: String) {
        val v = LayoutInflater.from(konteks).inflate(R.layout.overlay_pesan, null)
        v.findViewById<TextView>(R.id.teks_judul).text = judul
        v.findViewById<TextView>(R.id.teks_keterangan).text = keterangan
        v.findViewById<View>(R.id.tombol_ok).setOnClickListener { sembunyikan() }
        pasang(v, Jenis.PESAN, null)
        handler.postDelayed({ if (tampilan === v) sembunyikan() }, LAMA_PESAN_MS)
    }

    fun sembunyikan() {
        val v = tampilan ?: return
        tampilan = null
        jenis = null
        paket = null
        runCatching { wm.removeView(v) }
        Catat.d { "overlay disembunyikan" }
    }

    private fun pasang(v: View, j: Jenis, p: String?) {
        sembunyikan()
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.OPAQUE,
        )
        wm.addView(v, lp)
        tampilan = v
        jenis = j
        paket = p
        Catat.d { "overlay $j untuk $p" }
    }

    private companion object {
        const val LAMA_PESAN_MS = 4_000L
    }
}
