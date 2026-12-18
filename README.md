# UAS Praktek PBO - Sistem Informasi Perpustakaan Prodi
**NIM:** 202553103 (Digit akhir 3 -> Varian: Perpustakaan Prodi)
**Mata Kuliah:** Praktek Pemrograman Berorientasi Objek (SOB213)
**Universitas Muria Kudus**

## Deskripsi Proyek
Aplikasi desktop berbasis Java Swing & JDBC (MySQL) dengan arsitektur berlapis (`model`, `dao`, `service`, `view`, `util`) yang mengimplementasikan konsep OOP: Encapsulation, Inheritance, Polymorphism (overriding tanpa `instanceof`/`if jenis`), serta transaksi JDBC (`commit`/`rollback`).

## Aturan Bisnis (Polymorphism)
- **Mahasiswa**: Batas pinjam 2 koleksi, lama pinjam 3 hari.
- **Dosen**: Batas pinjam 5 koleksi, lama pinjam 7 hari.
- **Buku**: Denda keterlambatan Rp2.000 / unit / hari.
- **Skripsi**: Denda keterlambatan Rp5.000 / unit / hari.

## Cara Menjalankan
1. **Import Database**
   - Jalankan MySQL/MariaDB (misalnya via XAMPP/Laragon).
   - Import file `database.sql` ke MySQL untuk membuat database `db_perpustakaan_prodi` beserta 5 tabel dan data contoh.
2. **Konfigurasi Koneksi**
   - Sesuaikan `db.properties` (URL, user, password MySQL Anda).
3. **Build & Run (VS Code / Maven)**
   - Buka folder proyek di Visual Studio Code (dengan Extension Pack for Java).
   - Jalankan perintah terminal:
     ```bash
     mvn compile exec:java
     ```
   - Atau jalankan langsung class `id.ac.umk.pbo.Main` dari VS Code.
4. **Akun Login Default**
   - Username: `admin`, Password: `admin123`
   - Username: `budi`, Password: `budi123`
