package com.fjrmhri.nobrainrot.ui

import android.app.TimePickerDialog
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.JadwalBlokir
import com.fjrmhri.nobrainrot.logika.Kodek
import com.fjrmhri.nobrainrot.logika.Konstanta
import com.fjrmhri.nobrainrot.logika.Rentang
import java.time.DayOfWeek

class AktivitasJadwal : AktivitasTerlindungi() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var wadahRentang: LinearLayout
    private lateinit var tombolTambah: TextView
    private lateinit var info: TextView
    private var jadwal = JadwalBlokir.KOSONG

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_jadwal)
        penyimpanan = Penyimpanan(this)
        jadwal = penyimpanan.jadwal()
        findViewById<View>(R.id.tombol_kembali).setOnClickListener { finish() }
        wadahRentang = findViewById(R.id.wadah_rentang)
        tombolTambah = findViewById(R.id.tombol_tambah_rentang)
        info = findViewById(R.id.teks_info_rentang)
        tombolTambah.setOnClickListener { tambah() }
        buatPilihanHari()
        tampilkanRentang()
    }

    private fun buatPilihanHari() {
        val wadahHari = findViewById<LinearLayout>(R.id.wadah_hari)
        val namaHari = intArrayOf(R.string.hari_1, R.string.hari_2, R.string.hari_3, R.string.hari_4, R.string.hari_5, R.string.hari_6, R.string.hari_7)
        DayOfWeek.values().forEachIndexed { i, hari ->
            val c = CheckBox(this)
            c.setText(namaHari[hari.value - 1])
            c.buttonDrawable = null
            c.setBackgroundResource(R.drawable.pil_hari)
            c.setTextColor(getColorStateList(R.color.warna_pil_hari))
            c.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            c.textSize = 12f
            c.gravity = Gravity.CENTER
            c.setPadding(0, 0, 0, 0)
            c.isChecked = hari in jadwal.hariAktif
            c.setOnCheckedChangeListener { _, aktif ->
                val baru = if (aktif) jadwal.hariAktif + hari else jadwal.hariAktif - hari
                simpan(jadwal.copy(hariAktif = baru))
            }
            val lp = LinearLayout.LayoutParams(0, dp(40), 1f)
            if (i > 0) lp.marginStart = dp(6)
            wadahHari.addView(c, lp)
        }
    }

    private fun tampilkanRentang() {
        wadahRentang.removeAllViews()
        jadwal.rentang.forEachIndexed { i, r ->
            val baris = LinearLayout(this)
            baris.orientation = LinearLayout.HORIZONTAL
            baris.gravity = Gravity.CENTER_VERTICAL
            baris.setBackgroundResource(R.drawable.garis_bawah)
            baris.setPadding(0, dp(10), 0, dp(10))
            val teks = TextView(this)
            teks.text = getString(R.string.rentang_format, Kodek.formatJam(r.mulaiMenit), Kodek.formatJam(r.selesaiMenit))
            teks.typeface = Typeface.MONOSPACE
            teks.textSize = 22f
            teks.letterSpacing = -0.02f
            baris.addView(teks, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val hapus = TextView(this)
            hapus.setText(R.string.tombol_hapus)
            hapus.textSize = 13f
            hapus.setTextColor(getColor(R.color.teks_redup))
            hapus.setBackgroundResource(R.drawable.tombol_kunci)
            hapus.setPadding(dp(12), dp(10), 0, dp(10))
            hapus.setOnClickListener {
                simpan(jadwal.copy(rentang = jadwal.rentang.filterIndexed { j, _ -> j != i }))
                tampilkanRentang()
            }
            baris.addView(hapus)
            wadahRentang.addView(baris)
        }
        val penuh = jadwal.rentang.size >= Konstanta.BATAS_RENTANG
        tombolTambah.isEnabled = !penuh
        tombolTambah.alpha = if (penuh) 0.3f else 1f
        info.text = if (penuh) {
            getString(R.string.rentang_maks, Konstanta.BATAS_RENTANG)
        } else {
            getString(R.string.rentang_jumlah, jadwal.rentang.size, Konstanta.BATAS_RENTANG)
        }
    }

    private fun tambah() {
        if (jadwal.rentang.size >= Konstanta.BATAS_RENTANG) return
        pilihJam(R.string.pilih_jam_mulai, 7 * 60) { mulai ->
            pilihJam(R.string.pilih_jam_selesai, (mulai + 60) % 1440) { selesai ->
                if (mulai == selesai) {
                    Toast.makeText(this, R.string.rentang_sama, Toast.LENGTH_SHORT).show()
                } else {
                    simpan(jadwal.copy(rentang = jadwal.rentang + Rentang(mulai, selesai)))
                    tampilkanRentang()
                }
            }
        }
    }

    private fun pilihJam(judul: Int, awal: Int, hasil: (Int) -> Unit) {
        val d = TimePickerDialog(this, { _, jam, menit -> hasil(jam * 60 + menit) }, awal / 60, awal % 60, true)
        d.setTitle(judul)
        d.show()
        Toast.makeText(this, judul, Toast.LENGTH_SHORT).show()
    }

    private fun simpan(baru: JadwalBlokir) {
        jadwal = baru
        penyimpanan.simpanJadwal(baru)
    }

    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()
}
