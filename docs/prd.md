# PRD — SiklusIbu

## 1. Ide Project
- **Nama Project:** SiklusIbu
- **Ringkasan:** Aplikasi pelacak siklus haid dan kesehatan reproduksi lokal (tanpa akun/cloud) untuk perempuan dan ibu usia 30+ di Indonesia, dengan tipografi besar, alur pencatatan cepat, dan adaptasi layar Samsung Galaxy Z Flip 7.
- **MVP:**
  1. Log cepat 1-ketuk (tanggal mulai/selesai haid, aliran, nyeri, mood, energi, tidur).
  2. Estimasi & riwayat siklus lokal (rata-rata 3–6 bulan + disclaimer medis).
  3. Ringkasan "Siap ke Dokter" (ekspor teks/PDF lokal).
  4. Backup & restore file terenkripsi di perangkat.
  5. Tampilan Cover Screen & Flex Mode di Samsung Galaxy Z Flip 7.

## 2. Teknologi & Arsitektur
- **Mode Penentuan:** Atur Sendiri (Local-First / Offline-First)
- **Arsitektur:** Standalone Android App (Tanpa Backend / Server)
- **Stack:**
  - UI & App: Kotlin + Jetpack Compose + Material 3 (font besar & kontras tinggi)
  - Foldable Support: Jetpack WindowManager (Flex Mode) + widget/tile Cover Screen
  - Database Lokal: Room + SQLCipher (terenkripsi di perangkat)
  - Keamanan: Android Keystore + BiometricPrompt (Sidik jari / PIN)

## 3. Spesifikasi App
- **Pengguna Utama:** Perempuan / Ibu usia 30 tahun ke atas (pengguna tunggal lokal)
- **Integrasi Otomatis:** Tidak, manual saja (tanpa iklan, tanpa analitik pihak ketiga, tanpa sinkronisasi server)
- **Skala Data:** Kecil (<1K entri siklus & catatan harian)
- **Auth & Role:** Single-user lokal dengan kunci Biometrik/PIN

## 4. Flow Aplikasi
- `[Biometric / PIN Lock]` -> `[Beranda Status Siklus & Tombol Besar "Catat Haid"]`
- `[Quick Log (Aliran, Nyeri, Mood, Tidur)]` -> `[Room + SQLCipher DB]`
- `[Kalender & Tren 3–6 Bulan]` -> `[Catatan "Siap ke Dokter" / Ekspor Lokal]`
- **Cover Screen Z Flip 7:** Hari ke-X + tombol cepat mulai/selesai haid
- **Flex Mode Z Flip 7:** Atas = kalender/tren, Bawah = panel tombol gejala

## 5. Skills AI Agents
- `clean-code`
- `android-jetpack-compose`
- `android-foldable-windowmanager`
- `local-security-sqlite`

## 6. Preview & Revisi
- Catatan Revisi: Notifikasi pengingat lokal yang diskret, mode peralihan haid/program hamil yang reversibel, dan bahasa Indonesia yang tenang tanpa istilah medis rumit.
