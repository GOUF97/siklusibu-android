# AGENTS.md — SiklusIbu

## Tujuan
Membangun aplikasi **SiklusIbu** secara lokal (*offline-first*) di Android untuk perempuan/ibu usia 30+ di Indonesia, dengan tipografi besar, kontras tinggi, dan optimasi penuh untuk **Samsung Galaxy Z Flip 7** (Cover Screen & Flex Mode).

## Aturan Ketat
- Jangan tambahkan SDK iklan, tracker, analitik pihak ketiga, izin `INTERNET` yang tidak diperlukan, atau endpoint backend/cloud.
- Semua data siklus, gejala, mood, dan catatan wajib tersimpan lokal dan terenkripsi (**Room + SQLCipher**).
- Ukuran target sentuh minimal `48dp`, kontras tinggi, dan dukung scaling font aksesibilitas agar nyaman untuk pengguna usia 30+.
- Pisahkan logika kalkulasi siklus (domain layer) agar mudah diuji dengan unit test.
- Jangan ubah skema database tanpa migrasi Room yang eksplisit.
- Gunakan bahasa Indonesia yang tenang, empatik, dan mudah dipahami tanpa istilah medis yang rumit.

## Urutan Kerja
1. Baca `docs/prd.md`, `docs/flow.mmd`, dan seluruh `.agents/skills/*/SKILL.md`.
2. Susun rencana milestone singkat sebelum menulis kode.
3. Implementasi bertahap:
   - Milestone 1: Setup proyek, Room + SQLCipher, & Biometric/PIN Lock.
   - Milestone 2: Domain logic kalkulasi siklus & unit test.
   - Milestone 3: UI utama (Beranda, Quick Log 1-ketuk, Kalender & Tren 3–6 bulan).
   - Milestone 4: Adaptasi Samsung Galaxy Z Flip 7 (Flex Mode & Cover Screen).
   - Milestone 5: Ekspor PDF/teks "Siap ke Dokter" & Backup/Restore terenkripsi lokal.
