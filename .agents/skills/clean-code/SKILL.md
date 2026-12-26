---
name: clean-code
description: Standar struktur kode, arsitektur MVVM/Clean Architecture, error handling, dan unit test untuk SiklusIbu.
---

# Clean Code Skill — SiklusIbu

- Pisahkan kode ke dalam layer yang jelas: `data`, `domain`, dan `ui`.
- Tempatkan logika kalkulasi siklus (rata-rata durasi, estimasi haid berikutnya, deteksi red-flag) di `domain/usecase` tanpa ketergantungan framework Android.
- Buat unit test untuk setiap fungsi kalkulasi siklus (termasuk edge case siklus tidak teratur / data kosong).
- Hindari hardcoded string UI; gunakan `strings.xml` berbahasa Indonesia.
- Tangani error I/O dan enkripsi dengan pesan yang ramah pengguna tanpa membocorkan detail teknis sensitif.
