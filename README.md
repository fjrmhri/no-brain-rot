# No Brain Rot

Aplikasi Android pribadi untuk mengurangi screen time. Dibuat untuk satu perangkat (vivo Y20s G, Android 13).

## Fungsi

- **Pilih aplikasi target** dari daftar aplikasi terpasang. Tiap aplikasi punya dua sakelar: **Batas sesi** dan **Ikut jadwal**.
- **Jadwal blokir global**: maksimal 5 rentang jam dan pilihan hari aktif. Rentang yang melewati tengah malam (mis. 22.00 – 05.00) mengikuti hari mulainya. Aplikasi yang ikut jadwal langsung ditutup saat dibuka di dalam rentang, dan dikeluarkan tepat saat rentang mulai.
- **Jeda sadar**: layar 5 detik setiap aplikasi target dibuka dari aplikasi lain ("Mau ngapain di …?"). Tombol "Lanjut" baru aktif setelah hitung mundur. Kembali dalam kurang dari 30 detik setelah lolos tidak memicu jeda.
- **Batas sesi**: pilih 5, 10, 15, atau 30 menit. Waktu hanya berjalan saat aplikasi itu di layar dan layar menyala. Sisa waktu disimpan sampai habis dan hangus pukul 00.00. Setelah habis, aplikasi terkunci 60 menit.
- **Penghitung**: jumlah buka dan percobaan yang ditolak per aplikasi per hari, disimpan 14 hari. Layar utama menampilkan ringkasan hari ini dan 7 hari terakhir.
- **PIN** 4–6 angka untuk masuk ke pengaturan. PIN tidak bisa membuka kunci lebih awal. 5 kali salah berturut-turut = input ditolak 60 detik.
- **Notifikasi** saat layanan penjaga dimatikan.

Deteksi memakai `AccessibilityService` (hanya event `TYPE_WINDOW_STATE_CHANGED`, tanpa membaca isi layar). Tanpa polling, foreground service, alarm, atau wakelock. Tanpa library pihak ketiga.

## Build

Kebutuhan: Android Studio (JBR 17 atau lebih baru) dan Android SDK dengan platform 37.

```bash
bash skrip/gradle.sh assembleRelease      # app/build/outputs/apk/release/app-release.apk
bash skrip/gradle.sh assembleDebug        # build debug
bash skrip/gradle.sh assembleDebug -PwaktuCepat=true   # debug, 1 menit = 1 detik (untuk uji)
bash skrip/gradle.sh testDebugUnitTest    # unit test logika
```

`skrip/gradle.sh` memakai `JAVA_HOME`, atau JBR Android Studio jika `JAVA_HOME` kosong. Buat `local.properties` berisi `sdk.dir=...` bila belum ada.

Rilis ditandatangani dengan debug keystore (aplikasi pribadi, tidak dipublikasikan).

## Instal

Dengan debugging (USB atau nirkabel) aktif:

```bash
bash skrip/adb.sh install -r app/build/outputs/apk/release/app-release.apk
bash skrip/siapkan-hp.sh   # aktifkan layanan aksesibilitas, izin notifikasi, whitelist baterai
```

Tanpa adb: salin APK ke HP lalu instal. Setelah itu buka aplikasi dan ikuti kartu "Persiapan".

## Langkah manual di HP

1. Jaga debugging nirkabel aktif bila ingin memperbarui lewat adb.
2. Setujui dialog instal di HP bila vivo memintanya.
3. Buka No Brain Rot, buat PIN sendiri, pilih aplikasi target, atur jadwal.
4. Agar penjaga tidak dimatikan Vivo (force stop oleh `com.vivo.abe` mencabut izin aksesibilitas): Pengaturan > Aplikasi > Akses aplikasi khusus > **Mulai otomatis** > No Brain Rot > Izinkan, lalu di layar yang sama **Pengelolaan konsumsi daya di latar belakang** > No Brain Rot > **Jangan batasi penggunaan daya di latar belakang**. Tombol "Buka pengaturan Autostart" di aplikasi hanya membuka Info aplikasi karena halaman ini tidak bisa dibuka aplikasi lain.
5. Opsional: kunci No Brain Rot di Recent apps.
6. Jika aksesibilitas tidak bisa diaktifkan karena "pengaturan terbatas": Info aplikasi > menu titik tiga > Izinkan pengaturan terbatas.

## Uji manual yang disarankan

- Restart HP, lalu buka No Brain Rot dan pastikan status "Penjaga: Aktif".
- Pakai satu hari penuh dengan waktu normal.

## Batasan

- Bisa dilewati dengan mematikan aksesibilitas, force stop, uninstall, hapus data, atau mengubah jam sistem. PIN dan notifikasi hanya mempersulit.
- Force stop (termasuk oleh pengelola daya Vivo `com.vivo.abe`) mencabut layanan dari daftar aksesibilitas tanpa notifikasi; aktifkan kembali lewat layar utama. Setelah HP restart atau aplikasi diperbarui, notifikasi muncul bila penjaga tidak aktif.
- Lupa PIN = hapus data aplikasi (semua aturan ikut terhapus).
- Split-screen atau jendela mengambang bisa membuat deteksi meleset.
- Funtouch OS bisa mematikan layanan bila Autostart tidak diizinkan.
- Instagram versi web di browser tidak terdeteksi.
- Event dari input suara Google (`com.google.android.gms`) diabaikan karena terdaftar sebagai metode input.
