package com.fjrmhri.nobrainrot.layanan

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import com.fjrmhri.nobrainrot.BuildConfig
import com.fjrmhri.nobrainrot.Catat
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.Aksi
import com.fjrmhri.nobrainrot.logika.AlasanBlokir
import com.fjrmhri.nobrainrot.logika.AturanApp
import com.fjrmhri.nobrainrot.logika.Kodek
import com.fjrmhri.nobrainrot.logika.KonfigurasiWaktu
import com.fjrmhri.nobrainrot.logika.MesinSesi
import com.fjrmhri.nobrainrot.logika.PelacakBuka
import com.fjrmhri.nobrainrot.logika.Pemutus
import com.fjrmhri.nobrainrot.logika.PenilaiJadwal
import java.time.Instant
import java.time.ZoneId

class LayananPenjaga : AccessibilityService(), SharedPreferences.OnSharedPreferenceChangeListener {

    private val handler = Handler(Looper.getMainLooper())
    private val konfigurasi = KonfigurasiWaktu.dari(BuildConfig.MS_PER_MENIT)
    private val pelacak = PelacakBuka(konfigurasi.ambangKembaliMs)
    private lateinit var penyimpanan: Penyimpanan
    private lateinit var overlay: PengelolaOverlay
    private lateinit var mesin: MesinSesi
    private lateinit var penilai: PenilaiJadwal
    private var aturan: Map<String, AturanApp> = emptyMap()

    private var appDepan: String? = null
    private var layarMenyala = true
    private val paketKeyboard = HashSet<String>()
    private var penerimaLayar: BroadcastReceiver? = null
    private var paketSesiBerjalan: String? = null
    private var hariTerakhir = -1L
    private val label = HashMap<String, String>()

    private val habisSesi = Runnable { sesiHabis() }
    private val batasJadwal = Runnable { jadwalMulai() }

    override fun onServiceConnected() {
        super.onServiceConnected()
        penyimpanan = Penyimpanan(this)
        overlay = PengelolaOverlay(this)
        muatUlangKonfigurasi()
        muatPaketKeyboard()
        daftarkanPenerimaLayar()
        penyimpanan.prefs.registerOnSharedPreferenceChangeListener(this)
        val t = sekarang()
        pulihkanSesi(t)
        cekHari(t)
        Notifikasi.batalkan(this)
        Catat.d { "layanan tersambung; msPerMenit=${konfigurasi.msPerMenit} keyboard=$paketKeyboard aturan=${aturan.values}" }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val paket = event.packageName?.toString()
        if (paket.isNullOrEmpty() || diabaikan(paket, event.className?.toString())) {
            Catat.d { "abaikan $paket (${event.className})" }
            return
        }
        if (paket == appDepan) return
        Catat.d { "event $paket (${event.className})" }
        val lama = appDepan
        appDepan = paket
        if (!layarMenyala) return
        if (lama != null) saatKeluar(lama)
        saatMasuk(paket)
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        berhenti()
        Notifikasi.tampilkanLayananMati(this)
        Catat.d { "layanan dilepas" }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        berhenti()
        super.onDestroy()
    }

    override fun onSharedPreferenceChanged(prefs: SharedPreferences?, kunci: String?) {
        if (kunci == null || kunci == Penyimpanan.K_ATURAN || kunci == Penyimpanan.K_RENTANG || kunci == Penyimpanan.K_HARI) {
            muatUlangKonfigurasi()
            val p = appDepan
            if (p != null && layarMenyala) pasangBatasJadwal(p)
            Catat.d { "konfigurasi dimuat ulang: ${aturan.values}" }
        }
    }

    private fun berhenti() {
        if (!::penyimpanan.isInitialized) return
        appDepan?.let { if (layarMenyala) saatKeluar(it) }
        handler.removeCallbacksAndMessages(null)
        overlay.sembunyikan()
        lepasPenerimaLayar()
        penyimpanan.prefs.unregisterOnSharedPreferenceChangeListener(this)
    }

    private fun muatUlangKonfigurasi() {
        val zona = ZoneId.systemDefault()
        aturan = penyimpanan.aturan()
        penilai = PenilaiJadwal(penyimpanan.jadwal(), zona)
        mesin = MesinSesi(konfigurasi, zona)
    }

    private fun saatMasuk(paket: String) {
        val a = aturan[paket]?.takeIf { it.target } ?: return
        val t = sekarang()
        cekHari(t)
        val sisa = sisaSesi(paket, t)
        val cepat = pelacak.masuk(paket, t)
        val aksi = Pemutus.putuskan(a, t, penilai, penyimpanan.kunciSampai(paket), cepat, sisa)
        Catat.d { "masuk $paket cepat=$cepat sisa=$sisa -> $aksi" }
        jalankan(paket, a, aksi, t)
    }

    private fun saatKeluar(paket: String) {
        val t = sekarang()
        if (overlay.paket == paket && overlay.jenis != PengelolaOverlay.Jenis.PESAN) {
            overlay.sembunyikan()
            pelacak.batalkanLolos(paket)
        }
        jedaSesi(paket, t)
        pelacak.keluar(paket, t)
        handler.removeCallbacks(batasJadwal)
        if (aturan.containsKey(paket)) Catat.d { "keluar $paket" }
    }

    private fun jalankan(paket: String, a: AturanApp, aksi: Aksi, t: Long) {
        when (aksi) {
            is Aksi.Blokir -> blokir(paket, aksi, hitungTolak = true)
            Aksi.TampilJeda -> {
                penyimpanan.tambahBuka(mesin.hariEpoch(t), paket)
                pasangBatasJadwal(paket)
                overlay.tampilJeda(
                    paket, labelApp(paket), penyimpanan.jumlahBuka(mesin.hariEpoch(t), paket), konfigurasi.jedaMs,
                    lanjut = { setelahJeda(paket) },
                    batal = { tidakJadi(paket) },
                )
            }
            Aksi.TampilPilihDurasi -> overlay.tampilPilihDurasi(
                paket, labelApp(paket),
                pilih = { menit -> pilihDurasi(paket, menit) },
                batal = { tidakJadi(paket) },
            )
            is Aksi.LanjutSesi -> {
                overlay.sembunyikan()
                pelacak.tandaiLolos(paket)
                mulaiTimer(paket, t)
                pasangBatasJadwal(paket)
            }
            Aksi.Izinkan -> {
                overlay.sembunyikan()
                pelacak.tandaiLolos(paket)
                pasangBatasJadwal(paket)
            }
        }
    }

    private fun setelahJeda(paket: String) {
        if (appDepan != paket) return
        val a = aturan[paket] ?: return
        val t = sekarang()
        val ulang = Pemutus.putuskan(a, t, penilai, penyimpanan.kunciSampai(paket), false, 0L)
        if (ulang is Aksi.Blokir) {
            blokir(paket, ulang, hitungTolak = true)
            return
        }
        val aksi = Pemutus.setelahJeda(a, sisaSesi(paket, t))
        Catat.d { "lanjut setelah jeda $paket -> $aksi" }
        jalankan(paket, a, aksi, t)
    }

    private fun pilihDurasi(paket: String, menit: Int) {
        if (appDepan != paket) return
        val t = sekarang()
        val s = mesin.mulai(menit, t)
        penyimpanan.simpanSesi(paket, s)
        Catat.d { "pilih durasi $paket $menit mnt sisa=${s.sisaMs}" }
        overlay.sembunyikan()
        pelacak.tandaiLolos(paket)
        paketSesiBerjalan = paket
        handler.removeCallbacks(habisSesi)
        handler.postDelayed(habisSesi, s.sisaMs)
        pasangBatasJadwal(paket)
    }

    private fun tidakJadi(paket: String) {
        Catat.d { "tidak jadi $paket" }
        overlay.sembunyikan()
        pelacak.batalkanLolos(paket)
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun sisaSesi(paket: String, t: Long): Long {
        val tersimpan = penyimpanan.sesi(paket)
        val s = mesin.berlaku(tersimpan, t)
        if (s == null && tersimpan != null) penyimpanan.simpanSesi(paket, null)
        return s?.let { mesin.sisaSaatIni(it, t) } ?: 0L
    }

    private fun mulaiTimer(paket: String, t: Long) {
        val s = mesin.berlaku(penyimpanan.sesi(paket), t) ?: return
        val berjalan = mesin.lanjut(s, t)
        penyimpanan.simpanSesi(paket, berjalan)
        paketSesiBerjalan = paket
        val sisa = mesin.sisaSaatIni(berjalan, t)
        handler.removeCallbacks(habisSesi)
        handler.postDelayed(habisSesi, sisa)
        Catat.d { "timer lanjut $paket sisa=$sisa" }
    }

    private fun jedaSesi(paket: String, t: Long) {
        if (paketSesiBerjalan != paket) return
        handler.removeCallbacks(habisSesi)
        paketSesiBerjalan = null
        val s = penyimpanan.sesi(paket) ?: return
        val dijeda = mesin.jeda(s, t)
        penyimpanan.simpanSesi(paket, dijeda)
        Catat.d { "timer jeda $paket sisa=${dijeda.sisaMs}" }
    }

    private fun sesiHabis() {
        val paket = paketSesiBerjalan ?: return
        val t = sekarang()
        paketSesiBerjalan = null
        val kunci = mesin.kunciSampai(t)
        penyimpanan.simpanSesi(paket, null)
        penyimpanan.simpanKunci(paket, kunci)
        pelacak.batalkanLolos(paket)
        Catat.d { "sesi habis $paket kunci sampai ${formatJam(kunci)}" }
        overlay.sembunyikan()
        performGlobalAction(GLOBAL_ACTION_HOME)
        val l = labelApp(paket)
        handler.postDelayed({
            overlay.tampilPesan(getString(R.string.pesan_waktu_habis, l), getString(R.string.pesan_terkunci_sampai_titik, formatJam(kunci)))
        }, JEDA_SETELAH_HOME_MS)
    }

    private fun pasangBatasJadwal(paket: String) {
        handler.removeCallbacks(batasJadwal)
        if (aturan[paket]?.ikutJadwal != true) return
        val t = sekarang()
        val mulai = penilai.mulaiBlokirBerikutnya(t) ?: return
        handler.postDelayed(batasJadwal, maxOf(0L, mulai - t))
        Catat.d { "batas jadwal $paket pada ${formatJam(mulai)}" }
    }

    private fun jadwalMulai() {
        val paket = appDepan ?: return
        if (!layarMenyala) return
        val a = aturan[paket] ?: return
        val t = sekarang()
        if (a.ikutJadwal && penilai.sedangAktif(t)) {
            Catat.d { "jadwal mulai saat $paket di depan" }
            blokir(paket, Aksi.Blokir(AlasanBlokir.JADWAL, penilai.akhirBlokir(t)), hitungTolak = false)
        } else {
            pasangBatasJadwal(paket)
        }
    }

    private fun blokir(paket: String, aksi: Aksi.Blokir, hitungTolak: Boolean) {
        val t = sekarang()
        overlay.sembunyikan()
        jedaSesi(paket, t)
        pelacak.batalkanLolos(paket)
        if (hitungTolak) penyimpanan.tambahTolak(mesin.hariEpoch(t), paket)
        Catat.d { "blokir $paket ${aksi.alasan} sampai ${formatJam(aksi.sampaiMs)}" }
        performGlobalAction(GLOBAL_ACTION_HOME)
        val l = labelApp(paket)
        val keterangan = when (aksi.alasan) {
            AlasanBlokir.JADWAL -> getString(R.string.pesan_jadwal_sampai, formatJam(aksi.sampaiMs))
            AlasanBlokir.KUNCI -> getString(R.string.pesan_terkunci_sampai, formatJam(aksi.sampaiMs))
        }
        handler.postDelayed({ overlay.tampilPesan(getString(R.string.pesan_diblokir, l), keterangan) }, JEDA_SETELAH_HOME_MS)
    }

    private fun pulihkanSesi(t: Long) {
        penyimpanan.semuaSesi().forEach { (paket, s) ->
            if (!s.berjalan) return@forEach
            val h = mesin.pulihkan(s, t)
            penyimpanan.simpanSesi(paket, h.sesi)
            h.kunciSampaiMs?.let { penyimpanan.simpanKunci(paket, it) }
            Catat.d { "pulihkan $paket: sesi=${h.sesi} kunci=${h.kunciSampaiMs?.let { formatJam(it) }}" }
        }
    }

    private fun cekHari(t: Long) {
        val hari = mesin.hariEpoch(t)
        if (hari == hariTerakhir) return
        hariTerakhir = hari
        penyimpanan.pangkasStatistik(hari)
    }

    private fun diabaikan(paket: String, kelas: String?): Boolean {
        if (paket == PAKET_SYSTEMUI) return true
        if (paket in paketKeyboard) return true
        if (paket in PAKET_SISTEM_DIABAIKAN) return true
        // Tombol power memancarkan event "android" berkelas View sebelum layar mati; lembar share tetap dihitung.
        if (paket == "android" && kelas == "android.view.View") return true
        if (paket == packageName) {
            if (overlay.sedangTampil) return true
            // Event jendela overlay bisa tiba setelah overlay ditutup; hanya aktivitas app ini yang dihitung.
            if (kelas == null || !kelas.startsWith("$packageName.")) return true
        }
        return false
    }

    private fun labelApp(paket: String): String = label.getOrPut(paket) {
        runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(paket, 0)).toString() }
            .getOrDefault(paket)
    }

    private fun formatJam(ms: Long): String {
        val w = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        return Kodek.formatJam(w.hour * 60 + w.minute)
    }

    private fun sekarang() = System.currentTimeMillis()

    private fun muatPaketKeyboard() {
        paketKeyboard.clear()
        val imm = getSystemService(InputMethodManager::class.java) ?: return
        imm.enabledInputMethodList.forEach { paketKeyboard.add(it.packageName) }
    }

    private fun daftarkanPenerimaLayar() {
        if (penerimaLayar != null) return
        val p = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> layarMati()
                    Intent.ACTION_USER_PRESENT -> layarTerbuka()
                    Intent.ACTION_SCREEN_ON -> {
                        val kg = getSystemService(KeyguardManager::class.java)
                        if (kg == null || !kg.isKeyguardLocked) layarTerbuka()
                    }
                }
            }
        }
        val f = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(p, f)
        penerimaLayar = p
    }

    private fun lepasPenerimaLayar() {
        penerimaLayar?.let { runCatching { unregisterReceiver(it) } }
        penerimaLayar = null
    }

    private fun layarMati() {
        if (!layarMenyala) return
        Catat.d { "layar mati" }
        appDepan?.let { saatKeluar(it) }
        layarMenyala = false
    }

    private fun layarTerbuka() {
        if (layarMenyala) return
        layarMenyala = true
        Catat.d { "layar terbuka" }
        appDepan?.let { saatMasuk(it) }
    }

    companion object {
        const val PAKET_SYSTEMUI = "com.android.systemui"
        val PAKET_SISTEM_DIABAIKAN: Set<String> = setOf("com.vivo.gamecube")
        private const val JEDA_SETELAH_HOME_MS = 300L
    }
}
