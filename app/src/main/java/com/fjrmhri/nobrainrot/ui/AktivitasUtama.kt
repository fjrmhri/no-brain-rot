package com.fjrmhri.nobrainrot.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.fjrmhri.nobrainrot.BuildConfig
import com.fjrmhri.nobrainrot.Catat
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.layanan.LayananPenjaga
import com.fjrmhri.nobrainrot.logika.Kodek
import com.fjrmhri.nobrainrot.logika.KonfigurasiWaktu
import com.fjrmhri.nobrainrot.logika.MesinSesi
import com.fjrmhri.nobrainrot.logika.PenilaiJadwal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class AktivitasUtama : Activity() {

    private lateinit var penyimpanan: Penyimpanan

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_utama)
        penyimpanan = Penyimpanan(this)
        findViewById<View>(R.id.tombol_aksesibilitas).setOnClickListener { buka(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        findViewById<View>(R.id.tombol_info_aplikasi).setOnClickListener { bukaInfoAplikasi() }
        findViewById<View>(R.id.tombol_notifikasi).setOnClickListener {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        findViewById<View>(R.id.tombol_baterai).setOnClickListener {
            buka(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
        }
        findViewById<View>(R.id.tombol_autostart).setOnClickListener { bukaAutostart() }
        findViewById<View>(R.id.tombol_pin).setOnClickListener {
            val mode = if (penyimpanan.pin() == null) AktivitasPin.MODE_BUAT else AktivitasPin.MODE_VERIFIKASI
            startActivity(Intent(this, AktivitasPin::class.java).putExtra(AktivitasPin.EKSTRA_MODE, mode))
        }
    }

    override fun onResume() {
        super.onResume()
        perbarui()
    }

    override fun onRequestPermissionsResult(kode: Int, izin: Array<out String>, hasil: IntArray) {
        super.onRequestPermissionsResult(kode, izin, hasil)
        perbarui()
    }

    private fun perbarui() {
        val aktif = penjagaAktif()
        findViewById<TextView>(R.id.teks_status)
            .setText(if (aktif) R.string.status_penjaga_aktif else R.string.status_penjaga_nonaktif)
        findViewById<View>(R.id.titik_status).backgroundTintList =
            ColorStateList.valueOf(getColor(if (aktif) R.color.status_aktif else R.color.aksen))

        val notifOk = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val bateraiOk = getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(packageName) == true
        tampil(R.id.grup_aksesibilitas, !aktif)
        tampil(R.id.tombol_notifikasi, !notifOk)
        tampil(R.id.tombol_baterai, !bateraiOk)

        findViewById<TextView>(R.id.tombol_pin).setText(if (penyimpanan.pin() == null) R.string.tombol_buat_pin else R.string.tombol_pengaturan)
        tampilkanRingkasan()
    }

    private fun tampilkanRingkasan() {
        val zona = ZoneId.systemDefault()
        val t = System.currentTimeMillis()
        val konfigurasi = KonfigurasiWaktu.dari(BuildConfig.MS_PER_MENIT)
        val mesin = MesinSesi(konfigurasi, zona)
        val penilai = PenilaiJadwal(penyimpanan.jadwal(), zona)
        val hari = mesin.hariEpoch(t)
        val target = penyimpanan.aturan().values.filter { it.target }.sortedBy { label(it.paket).lowercase() }
        val inflater = LayoutInflater.from(this)

        val wadah = findViewById<LinearLayout>(R.id.wadah_hari_ini)
        val wadahTujuh = findViewById<LinearLayout>(R.id.wadah_tujuh_hari)
        wadah.removeAllViews()
        wadahTujuh.removeAllViews()
        if (target.isEmpty()) {
            wadah.addView(TextView(this).apply {
                setText(R.string.belum_ada_target)
                setTextColor(getColor(R.color.teks_redup))
                setPadding(0, dp(14), 0, dp(14))
            })
        }
        val namaHari = intArrayOf(R.string.hari_1, R.string.hari_2, R.string.hari_3, R.string.hari_4, R.string.hari_5, R.string.hari_6, R.string.hari_7)
        target.forEach { a ->
            val l = label(a.paket)
            val kunci = penyimpanan.kunciSampai(a.paket)
            val sisa = mesin.berlaku(penyimpanan.sesi(a.paket), t)?.let { mesin.sisaSaatIni(it, t) } ?: 0L
            val keadaan = when {
                a.ikutJadwal && penilai.sedangAktif(t) -> getString(R.string.status_jadwal, jam(penilai.akhirBlokir(t), zona))
                a.batasSesi && kunci > t -> getString(R.string.status_terkunci, jam(kunci, zona))
                a.batasSesi && sisa > 0L -> getString(R.string.status_sisa_sesi, ((sisa + konfigurasi.msPerMenit - 1) / konfigurasi.msPerMenit).toInt())
                else -> getString(R.string.tanpa_keadaan)
            }
            val tolak = penyimpanan.jumlahTolak(hari, a.paket)
            val baris = inflater.inflate(R.layout.baris_ringkasan, wadah, false)
            baris.findViewById<TextView>(R.id.teks_label).text = l
            baris.findViewById<TextView>(R.id.teks_buka).text = getString(R.string.jumlah_buka, penyimpanan.jumlahBuka(hari, a.paket))
            baris.findViewById<TextView>(R.id.teks_keadaan).text = keadaan
            baris.findViewById<TextView>(R.id.teks_tolak).text = if (tolak > 0) getString(R.string.jumlah_tolak, tolak) else ""
            wadah.addView(baris)

            val judul = TextView(this).apply {
                text = l
                textSize = 13f
                setPadding(0, dp(if (wadahTujuh.childCount == 0) 14 else 18), 0, dp(8))
            }
            val grafik = GrafikBatang(this)
            val hariMundur = (6 downTo 0).map { hari - it }
            grafik.isi(
                hariMundur.map { penyimpanan.jumlahBuka(it, a.paket) }.toIntArray(),
                hariMundur.map { getString(namaHari[LocalDate.ofEpochDay(it).dayOfWeek.value - 1]) },
            )
            wadahTujuh.addView(judul)
            wadahTujuh.addView(grafik)
        }
        tampil(R.id.grup_tujuh_hari, target.isNotEmpty())
    }

    private fun dp(n: Int): Int = (n * resources.displayMetrics.density).toInt()

    private fun penjagaAktif(): Boolean {
        val diharapkan = ComponentName(this, LayananPenjaga::class.java)
        val nilai = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return nilai.split(':').any { ComponentName.unflattenFromString(it) == diharapkan }
    }

    private fun bukaAutostart() {
        val kandidat = listOf(
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.PurviewTabActivity"),
        )
        for (k in kandidat) {
            try {
                startActivity(Intent().setComponent(k).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                Catat.d { "autostart dibuka lewat ${k.flattenToShortString()}" }
                return
            } catch (e: ActivityNotFoundException) {
                Catat.d { "autostart gagal ${k.flattenToShortString()}: tidak ditemukan" }
            } catch (e: SecurityException) {
                Catat.d { "autostart gagal ${k.flattenToShortString()}: ${e.message}" }
            }
        }
        Catat.d { "autostart cadangan: detail aplikasi" }
        bukaInfoAplikasi()
    }

    private fun bukaInfoAplikasi() {
        buka(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
    }

    private fun buka(i: Intent) {
        try {
            startActivity(i)
        } catch (e: ActivityNotFoundException) {
            Catat.d { "intent gagal: $i" }
        }
    }

    private fun tampil(id: Int, ya: Boolean) {
        findViewById<View>(id).visibility = if (ya) View.VISIBLE else View.GONE
    }

    private fun label(paket: String): String =
        runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(paket, 0)).toString() }.getOrDefault(paket)

    private fun jam(ms: Long, zona: ZoneId): String {
        val w = Instant.ofEpochMilli(ms).atZone(zona)
        return Kodek.formatJam(w.hour * 60 + w.minute)
    }
}
