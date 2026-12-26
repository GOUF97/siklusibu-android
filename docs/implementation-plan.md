# Rencana milestone SiklusIbu

Rencana ini menerapkan PRD dan `AGENTS.md`. Dokumen tersebut menjadi spesifikasi proyek; perubahan dan status implementasi dicatat di bawah.

1. **Fondasi dan keamanan lokal** — Kotlin/Compose, Room + SQLCipher, Android Keystore, BiometricPrompt dan PIN lokal.
2. **Domain siklus** — tren dan estimasi siklus framework-independent, disclaimer, serta unit test untuk data kosong dan siklus tidak teratur.
3. **Beranda dan pencatatan** — kalender, catat haid/gejala, tren 3–6 bulan, dan mode siklus/program hamil yang reversibel.
4. **Samsung foldable** — deteksi `FoldingFeature`, Flex Mode, serta widget aksi cepat untuk Cover Screen.
5. **Ekspor dan pemulihan** — ringkasan teks/PDF, backup/restore terenkripsi via SAF, dan hapus semua data.

## Status

- **Milestone 1:** build Gradle Android, Material 3, database SQLCipher, kunci DB dibungkus Android Keystore, BiometricPrompt dan PIN lokal bersalt. PIN dikunci sementara setelah lima kegagalan.
- **Milestone 2:** tren dan perkiraan tanggal berikutnya memakai tanggal mulai haid yang dicatat. Ada unit test untuk data kosong, interval tak wajar, dan siklus berulang.
- **Milestone 3:** kalender bulanan, penandaan haid dan log harian, tombol catat cepat satu ketukan, tren 3/6 bulan, red-flag info dan mode program hamil yang bisa dinyalakan/dimatikan.
- **Milestone 4:** `WindowInfoTracker` mengenali postur tabletop `HALF_OPENED` horizontal; Flex Mode menata kalender/tren di panel atas dan aksi di panel bawah. Widget Android menampilkan hari siklus dan membuka aksi cepat yang melewati autentikasi aplikasi. Ketersediaannya pada Cover Screen Z Flip 7 perlu dikonfirmasi di perangkat Samsung; biasanya widget perlu ditambahkan melalui pengaturan Cover Screen.
- **Milestone 5:** ekspor teks/PDF lokal, backup/restore terenkripsi dengan kata sandi melalui SAF, dan hapus seluruh catatan/PIN/cache. Tabel log harian memakai Room v2 dengan migrasi eksplisit v1→v2.
- Pengingat lokal harian sekitar pukul 20.00 dapat dinyalakan/dimatikan; notifikasi diminta lewat izin Android.

## Validasi

`./gradlew assembleDebug` dan `./gradlew testDebugUnitTest` berhasil setelah refactor empat halaman. APK debug empat halaman terpasang pada emulator dan proses aplikasi tetap aktif di layar kunci. Halaman setelah autentikasi belum diuji interaktif karena PIN uji di emulator dipertahankan. Notifikasi, SAF, widget, migrasi data lama, serta Cover Screen/Flex Mode belum semuanya diuji secara interaktif; emulator ini tidak merepresentasikan layar Cover Z Flip 7.
