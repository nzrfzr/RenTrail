# RenTrail

Aplikasi desktop sederhana untuk mengelola penyewaan barang outdoor menggunakan **Java Swing**, **JDBC**, dan **MySQL** (tanpa login, tampilan bawaan Swing).

## Fitur Utama

- **Halaman Utama** (`JTabbedPane` + tombol **Admin**):
  - Peminjaman (input transaksi penyewaan baru multi-barang, snapshot tarif & denda, pembayaran awal opsional).
  - Pengembalian (mendukung pengembalian sebagian/bertahap, kondisi baik/rusak/hilang, denda keterlambatan).
  - Data Peminjam (CRUD, cari, aktif/nonaktif).
- **Halaman Admin** (`JTabbedPane` + tombol **Kembali ke Halaman Utama**):
  - Data Peminjaman (cari, filter status, detail, edit sesuai aturan, pembayaran/refund, batalkan).
  - Data Barang (CRUD, cari, aktif/nonaktif, perhitungan `stok_dipinjam`).
  - Kategori Barang (CRUD, cari, aktif/nonaktif).
  - Laporan (penyewaan, pengembalian, stok, pembayaran & piutang, keterlambatan + cetak tabel).

## Struktur Folder

- `src/rentrail/` — entry point (`RenTrail.java`), `MainMenu.java` (`CardLayout`), dan panel GUI Swing.
- `src/rentrail/Entity/` — objek data (`*_entity.java`).
- `src/rentrail/Interface/` — kontrak operasi data (`*_interface.java`).
- `src/rentrail/Imple/` — implementasi JDBC & transaksi (`*_imple.java`).
- `src/rentrail/Koneksi/` — koneksi MySQL (`rentrail_koneksi.java`).
- `database/rentrail.sql` — skema 8 tabel, view `v_stok_barang`, dan data contoh awal.
- `lib/` — tempat menyimpan `mysql-connector-j-<version>.jar`.

## Cara Menjalankan

1. **Siapkan Database**: jalankan/import `database/rentrail.sql` di MySQL 8.x.
2. **Tambahkan Driver JDBC**: letakkan `mysql-connector-j-<version>.jar` ke folder `lib/`.
3. **Sesuaikan Koneksi**: periksa `URL`, `USER`, dan `PASSWORD` di `src/rentrail/Koneksi/rentrail_koneksi.java`.
4. **Compile & Jalankan**:
   - Bisa dibuka melalui **Apache NetBeans** (Java with Ant / Java Application, JDK 17+).
   - Atau lewat terminal:
     ```powershell
     javac -d build/classes (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
     java -cp "build/classes;lib/*" rentrail.RenTrail
     ```
