---
name: local-security-sqlite
description: Implementasi keamanan lokal offline-first menggunakan Room, SQLCipher, Android Keystore, BiometricPrompt, dan backup terenkripsi.
---

# Local Security & SQLite Skill — SiklusIbu

- Enkripsi database Room menggunakan **SQLCipher** dengan passphrase yang disimpan aman di **Android Keystore**.
- Implementasikan kunci aplikasi opsional/default menggunakan **BiometricPrompt** dengan fallback PIN lokal.
- Jangan pernah menulis data siklus atau gejala ke logcat pada build release.
- Fitur Backup & Restore harus mengekspor/mengimpor file terenkripsi ke lokasi yang dipilih pengguna melalui Storage Access Framework (SAF).
- Sediakan fitur "Hapus Semua Data" yang membersihkan database lokal dan cache aplikasi secara tuntas.
