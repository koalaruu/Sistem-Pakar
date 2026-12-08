# Sistem Pakar Diagnosa Penyakit

Aplikasi desktop **Sistem Pakar** berbasis **Java Swing** untuk membantu simulasi diagnosa awal penyakit berdasarkan gejala yang dipilih pengguna. Aplikasi ini membandingkan dua pendekatan inferensi secara berdampingan: **Rule-Based (Berbasis Aturan)** dan **Weighted System (Sistem Bobot)**.

## Fitur Utama

- **Dual Metode Inferensi**: Menampilkan hasil perhitungan dan kesimpulan dari metode *Rule-Based* (minimal 2 gejala cocok) dan *Weighted System* (threshold skor 40%) secara bersamaan.
- **4 Kategori Penyakit & 17 Gejala**:
  - **Infeksi**: Influenza, Demam Berdarah
  - **Non-Infeksi**: Diabetes, Hipertensi
- **3 Tab Antarmuka**:
  - **Diagnosa**: Formulir checklist gejala per kelompok penyakit dan kartu hasil perbandingan kedua metode.
  - **Riwayat Uji**: Tabel pencatatan hasil pengujian diagnosa beserta tombol hapus riwayat.
  - **Basis Pengetahuan**: Ringkasan aturan dan threshold yang digunakan sistem.
- **Native Look & Feel**: Menyesuaikan tampilan jendela dengan sistem operasi (Windows/macOS/Linux).

## Tech Stack

- **Bahasa**: Java (JDK 11+)
- **Antarmuka GUI**: Java Swing & AWT

## Cara Menjalankan

1. Clone repositori ini:
   ```bash
   git clone https://github.com/koalaruu/Sistem-Pakar.git
   cd Sistem-Pakar
   ```

2. Kompilasi file sumber Java:
   ```bash
   javac SistemPakarPenyakit.java
   ```

3. Jalankan aplikasi:
   ```bash
   java SistemPakarPenyakit
   ```

## Struktur Repositori

```text
Sistem-Pakar/
├── .gitignore
├── README.md
└── SistemPakarPenyakit.java
```

## Catatan

Proyek ini dibuat untuk keperluan pembelajaran dan simulasi sistem pakar (**Politeknik Elektronika Negeri Surabaya — PENS**). Hasil diagnosa **bukan** pengganti pemeriksaan maupun saran medis profesional.
