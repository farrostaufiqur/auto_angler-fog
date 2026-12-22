# CLAUDE.md — AutoAngler

Bot overlay Android (`tf.fog.autoangler`, label "AutoAngler") untuk auto-mancing mini-game
di sebuah game. Screen capture (MediaProjection) + vision HSV → tap tombol panah lewat
**Root** (`su` / `input tap`) atau **Non-Root** (AccessibilityService). Dulu bernama
`nte-fishing-bot` / "Fishing Bot" — semua referensi "NTE" sudah dihapus. Detail arsitektur
& tuning: `CONTEXT_FOR_CLAUDE.md`. Rilis & Play Store: `PLAY_STORE.md`.

## Aturan build

Aturan rilis global (AAB wajib, salin APK+AAB ke `apk/` dgn nama sama, build
ulang tiap perubahan) ada di `/home/albayan/CLAUDE.md` bagian ANDROID/. Khusus app ini:

- **Dev / uji cepat:** `./build_and_copy.sh` → APK debug ke `apk/`.
- **Rilis:** `./build_release.sh` → `autoangler_<yyyymmdd>.apk` + `autoangler_<yyyymmdd>.aab`
  (skrip sudah menyalin keduanya & menyapu versi lama). (Skrip memakai `rm`; di
  mesin server pakai Gradle langsung lalu `backup.sh delete` untuk versi lama.)
- Signing: `keystore.properties` + `autoangler-release.keystore` di root proyek
  (di-gitignore). Backup wajib.
- Toolchain: `JAVA_HOME=~/Android/jdk-17`, `ANDROID_SDK_ROOT=~/Android/Sdk`
  (di-default di skrip). AGP 8.5.2 / Kotlin 1.9.24, minSdk 26, target/compile 35.

## Varian

Hanya folder ini yang dipakai (sejak 2026-12-22). `autoangler-new` dan `autoangler-root-only` dihapus dari
server dan Drive; kodenya masih ada di GitHub (`auto_angler_new-fog`, `auto_angler_root-fog`). `autoangler-new`
berisi penyetelan sesi debug 9 September 2026 yang tidak pernah digabung ke sini.

Mode dipilih di layar utama (RadioGroup Root / Non-Root), bukan di HUD. Root + START -> cek root; bila gagal
muncul tawaran pindah ke Non-Root. `applicationId` + keystore sama dengan varian lama, jadi APK bisa menimpa.

## Catatan

- **UI text aplikasi ini = BAHASA INGGRIS saja** (permintaan user, meng-override konvensi
  repo). Komentar/log kode: campuran (belum diterjemahkan seluruhnya); tulisan baru → EN.
- Nama internal (`fishing_bot_prefs`, `fishing_bot_channel`, class `FishingAccessibilityService`)
  sengaja TIDAK diubah — ganti = data lisensi/config di perangkat hilang.
- **Registrasi = verifikasi web** (`License.kt`): GET `https://fog.tf/api/autoangler/<kode>?device_id=<ANDROID_ID>`,
  simpan kode lokal kalau `valid`. `isRegistered()` cek lokal saja (offline aman);
  `refresh()` di MainActivity hapus kode lokal hanya kalau server balas `valid:false`.
  Butuh permission `INTERNET`. API + admin kode/device: `WEBSITE/fog/autoangler/`
  (`fog.tf/api/autoangler`, login bersama fog.tf). Dev bagi kode via Telegram `@fog2x`.
- **Android 14+ (2026-12-22):** layanan overlay memakai jenis `specialUse` (dataSync dibatasi 6 jam di Android 15) +
  `mediaProjection` saat menangkap layar; izin tangkap langsung "seluruh layar". Bila sistem menghentikan tangkapan,
  `CaptureManager.onStoppedBySystem` menghentikan bot. HUD dijepit di dalam layar, juga saat ukuran layar berubah.
- **Lisensi:** hanya 404/410 dari server yang berarti kode tidak sah. 429 (dibatasi) dan galat lain TIDAK menghapus registrasi.
