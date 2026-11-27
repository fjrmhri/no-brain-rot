package com.fjrmhri.nobrainrot.ui

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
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
    private lateinit var tombolTambah: Button
    private var jadwal = JadwalBlokir.KOSONG

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_jadwal)
        penyimpanan = Penyimpanan(this)
        jadwal = penyimpanan.jadwal()
        wadahRentang = findViewById(R.id.wadah_rentang)
        tombolTambah = findViewById(R.id.tombol_tambah_rentang)
        tombolTambah.setOnClickListener { tambah() }
        val wadahHari = findViewById<LinearLayout>(R.id.wadah_hari)
        val namaHari = intArrayOf(R.string.hari_1, R.string.hari_2, R.string.hari_3, R.string.hari_4, R.string.hari_5, R.string.hari_6, R.string.hari_7)
        DayOfWeek.values().forEach { hari ->
            val c = CheckBox(this)
            c.setText(namaHari[hari.value - 1])
            c.isChecked = hari in jadwal.hariAktif
            c.setOnCheckedChangeListener { _, aktif ->
                val baru = if (aktif) jadwal.hariAktif + hari else jadwal.hariAktif - hari
                simpan(jadwal.copy(hariAktif = baru))
            }
            wadahHari.addView(c)
        }
        tampilkanRentang()
    }

    private fun tampilkanRentang() {
        wadahRentang.removeAllViews()
        jadwal.rentang.forEachIndexed { i, r ->
            val baris = LinearLayout(this)
            baris.orientation = LinearLayout.HORIZONTAL
            baris.gravity = Gravity.CENTER_VERTICAL
            val teks = TextView(this)
            teks.text = getString(R.string.rentang_format, Kodek.formatJam(r.mulaiMenit), Kodek.formatJam(r.selesaiMenit))
            teks.textSize = 18f
            baris.addView(teks, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val hapus = Button(this)
            hapus.setText(R.string.tombol_hapus)
            hapus.setOnClickListener {
                simpan(jadwal.copy(rentang = jadwal.rentang.filterIndexed { j, _ -> j != i }))
                tampilkanRentang()
            }
            baris.addView(hapus)
            wadahRentang.addView(baris)
        }
        tombolTambah.isEnabled = jadwal.rentang.size < Konstanta.BATAS_RENTANG
        val maks = findViewById<TextView>(R.id.teks_maks)
        maks.text = getString(R.string.rentang_maks, Konstanta.BATAS_RENTANG)
        maks.visibility = if (tombolTambah.isEnabled) View.GONE else View.VISIBLE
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
}
