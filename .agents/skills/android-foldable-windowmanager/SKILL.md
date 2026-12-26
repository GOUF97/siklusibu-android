---
name: android-foldable-windowmanager
description: Optimasi layar lipat, Flex Mode, dan Cover Screen untuk Samsung Galaxy Z Flip 7 menggunakan Jetpack WindowManager.
---

# Foldable & Z Flip 7 Skill — SiklusIbu

- Gunakan `Jetpack WindowManager` (`WindowInfoTracker`) untuk mendeteksi `FoldingFeature` (`HALF_OPENED` / tabletop mode).
- Saat **Flex Mode** aktif:
  - Panel atas menampilkan Kalender / Ringkasan Siklus / Tren 3–6 Bulan.
  - Panel bawah menampilkan kontrol interaktif (tombol Mulai/Selesai Haid & pilihan gejala).
- Saat **Cover Screen** aktif:
  - Tampilkan tampilan ringkas: "Hari ke-X", status siklus singkat, dan 1 tombol cepat Mulai/Selesai Haid.
  - Pastikan tidak ada elemen yang tertutup area engsel atau sudut layar.
