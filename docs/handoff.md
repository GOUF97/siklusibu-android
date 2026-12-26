# Handoff SiklusIbu

Dokumen ini menjadi checkpoint untuk agent yang melanjutkan pekerjaan setelah sesi terputus.

## Workspace

- Proyek: `/Users/muhammadsutrisno/Documents/project tester/mens app/SiklusIbu`
- Baca instruksi proyek dahulu: `AGENTS.md`, `docs/prd.md`, `docs/flow.mmd`, lalu semua `SKILL.md` di `.agents/skills/`.
- Rencana/status: `docs/implementation-plan.md`
- Sumber red-flag: `docs/health-content-sources.md`

## Permintaan terbaru pengguna

Pengguna meminta draft tampilan menjadi beberapa halaman dan kemudian meminta prompt agar agent lain dapat melanjutkan. Draft yang sudah diberikan:

1. **Beranda** — status/perkiraan siklus, aksi mulai/selesai haid, quick log satu ketukan.
2. **Kalender** — navigasi bulan, penanda haid/log, detail tanggal dan pencatatan.
3. **Tren** — rentang 3/6 bulan, rata-rata/rentang, perkiraan dan disclaimer.
4. **Lainnya** — Siap ke Dokter, ekspor, backup/restore, pengingat, mode siklus/program hamil, hapus data.

**Selesai di checkpoint ini:** navigasi empat halaman Compose sudah ditambahkan. Beranda, Kalender, Tren dan Lainnya dipisah; Flex Mode mempertahankan kalender/tren di atas dan kontrol di bawah. Build dan unit test sudah dijalankan ulang.

## Kondisi kode saat checkpoint

- Kotlin, Jetpack Compose, Material 3; project memakai Gradle Wrapper 8.9, JDK 17, SDK Platform 35.
- Room + SQLCipher, key DB dibungkus Android Keystore, BiometricPrompt + PIN lokal PBKDF2, PIN perangkat sebagai fallback.
- Room schema v2; migrasi eksplisit `MIGRATION_1_2` menambah `daily_logs`.
- Kalender bulanan, start/end haid, catatan harian (aliran/nyeri/mood/energi/tidur/catatan), tren dan perkiraan siklus, red-flag info, mode program hamil reversible.
- Ekspor teks/PDF via SAF; backup/restore AES-GCM dengan kata sandi pengguna; hapus data/PIN/cache.
- Pengingat lokal sekitar 20.00, izin notifikasi Android, reschedule setelah reboot.
- Jetpack WindowManager mendeteksi HALF_OPENED horizontal; widget Android ringkas untuk Cover Screen dengan aksi yang membuka aplikasi/auth.
- `docs/flow.mmd` menggambarkan flow terkini.

## Validasi terakhir

- `./gradlew assembleDebug testDebugUnitTest` berhasil setelah refactor empat halaman.
- Unit test domain tren/perkiraan lolos.
- APK debug empat halaman sudah terpasang; prosesnya berjalan sampai layar kunci. Halaman setelah autentikasi belum diuji interaktif karena emulator menyimpan PIN uji yang tidak direset. Alur setelah autentikasi, migration dari data lama, SAF, notifikasi, dan interaksi widget belum diuji end-to-end.
- Flex Mode dan ketersediaan widget pada Samsung Galaxy Z Flip 7 belum diuji di perangkat fisik. Jangan klaim itu terverifikasi.
- Jangan hapus data emulator/aplikasi saat menguji; user bisa punya data uji tersimpan.

## Batasan yang harus dijaga

- Offline-first; jangan menambah permission INTERNET, backend, analytics, ads, atau tracker.
- Semua data kesehatan tetap lokal dan terenkripsi.
- Perubahan schema wajib punya migrasi Room eksplisit.
- Touch target minimal 48dp, font scaling sistem jangan dipotong, UI strings di `strings.xml`, bahasa Indonesia sederhana dan empatik.
- Jangan mengubah alur PIN, backup, restore atau widget tanpa menjaga data yang sudah ada.
- Jalankan build dan unit tests sesudah refactor navigasi.

## Perintah validasi

```bash
cd "/Users/muhammadsutrisno/Documents/project tester/mens app/SiklusIbu"
./gradlew assembleDebug testDebugUnitTest
```

APK ada di `app/build/outputs/apk/debug/app-debug.apk`.
