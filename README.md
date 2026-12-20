# P14
### Screnshot Hasil Uji Test
<img width="841" height="237" alt="Screenshot 2026-12-19 200249" src="https://github.com/user-attachments/assets/7b7980a9-3c92-438c-9278-53241f419557" />


### Deklarasi Ai
Saya menggunakan Claude (Anthropic) untuk membantu menelusuri error kompilasi, menulis dan memperbaiki kode DAO, controller, panel peminjaman, dan panel laporan, menjelaskan jawaban eksperimen, serta menyusun pesan commit. Seluruh kode saya jalankan, uji, dan periksa sendiri sebelum dikumpulkan.

### Eksperimen Praktikum 6

1. Mengganti IS NULL menjadi = NULL di LaporanDaoJdbc.peminjamanAktif

Tabel "Belum Kembali" di halaman Peminjaman menjadi kosong, padahal masih ada buku yang belum dikembalikan. Di SQL, NULL berarti "tidak diketahui", sehingga perbandingan tanggal_kembali = NULL tidak pernah bernilai benar (hasilnya UNKNOWN, bukan TRUE), termasuk untuk baris yang kolomnya memang NULL. Karena itu tidak ada baris yang lolos WHERE. Untuk menguji NULL harus memakai IS NULL atau IS NOT NULL. Kembalikan ke IS NULL setelah eksperimen.

2. Meminjamkan buku kepada anggota yang sama sampai empat kali

Peminjaman yang ditolak memunculkan kotak peringatan berisi pesan aturan. Kelas yang menghasilkan pesannya adalah PeminjamanService, yang melempar AturanPeminjamanException. Controller (PeminjamanController) hanya menangkapnya dan meneruskan ke PanelPeminjaman.tampilkanPeringatan. Aturan batas pinjam dan stok ada di service, bukan di view, sesuai prinsip modul: controller tidak memuat aturan bisnis.

Dua hal yang perlu Anda isi dari layar sendiri:

Bunyi pesan persisnya. Salin dari kotak peringatan yang muncul. Saya belum melihat isi PeminjamanService.
Batas pinjam. Modul tidak menyebut angkanya. Kemungkinan besar batasnya 3 buku aktif, sehingga yang ke-4 ditolak. Pastikan dengan melihat konstanta di PeminjamanService.

3. Mengembalikan buku setelah jatuh tempo, lalu membuka tab Buku

Stok langsung berubah karena dua hal bekerja bersama:

PeminjamanService.kembalikan(...) memperbarui data buku di database (stok bertambah) dalam proses pengembalian itu sendiri, bersama denda.
JendelaUtama memasang event stateChanged pada halamanTab. Setiap tab dibuka, aksiSaatDibuka.get(indeks).run() dipanggil, yaitu bukuController::segarkan, yang memanggil muatData() dan membaca ulang stok dari database.

Jadi tidak ada tombol yang perlu ditekan: membuka tab sudah memicu pemuatan ulang data.

### Eksperimen Tugas 2

1. Status Terlambat, 01/09/2026 sampai 30/09/2026: mengapa bisa berbeda di hari lain?

Kata "terlambat" dihitung terhadap tanggal hari ini, bukan tanggal tetap. LaporanController mengirim LocalDate.now() sebagai parameter acuan, lalu LaporanDaoJdbc memakainya pada kondisi:

sql
p.tanggal_kembali IS NULL AND p.jatuh_tempo < ?

Selama buku belum kembali, makin lama waktu berjalan makin banyak buku yang jatuh temponya sudah lewat. Pada hari lain hasilnya bisa lebih sedikit (hari yang lebih awal) atau lebih banyak (hari yang lebih lambat). Misalnya pada contoh modul (tanggal sekitar 15/09/2026) belum semua peminjaman terlambat, sedangkan saat Anda mencoba pada 20/12/2026 keempat peminjaman yang belum kembali sudah berstatus Terlambat.

2. Ekspor CSV, buka di Excel: apakah Denda bisa dijumlahkan dengan SUM?

Bisa, kolom Denda berisi angka murni. Alasannya: kolom Denda di BarisLaporanTableModel bertipe Long, dan EksporCsv menulis nilai.toString(), sehingga yang tersimpan 3000, bukan Rp3.000. Format rupiah hanya dilakukan RupiahRenderer untuk tampilan di layar, tidak ikut ke file. Ini juga jawaban untuk pertanyaan refleksi nomor 2 di modul.

Catatan agar kolom terbagi benar: file memakai pemisah titik koma dan penanda UTF-8 (BOM), yang cocok dengan Excel berpengaturan wilayah Indonesia. Jika Excel Anda berpengaturan wilayah Inggris, semua isi bisa tampil dalam satu kolom. Pakai Data → Text to Columns dengan pemisah titik koma.

3. Cetak lewat Microsoft Print to PDF: periksa judul dan nomor halaman

Kode cetak() dan cetakTabelAktif() memberi tabel:

Judul (header) berbentuk SiPerpus, Daftar Peminjaman 01/09/2026 sampai 30/09/2026, atau SiPerpus, Rekap per Buku ... jika tab Rekap yang aktif.
Nomor halaman (footer) berbentuk Halaman 1, Halaman 2, dan seterusnya, karena {0} pada MessageFormat diganti nomor halaman.

Mode FIT_WIDTH membuat lebar tabel disesuaikan dengan lebar kertas, sehingga semua kolom muat dalam satu halaman ke samping.

Buka file PDF hasilnya, lalu pastikan kedua teks itu muncul. Kalau tanggal pada judul kosong atau salah, periksa isi dariField dan sampaiField saat tombol Cetak ditekan.
# P14



# P13
### ScreenShot Test 
<img width="1827" height="476" alt="image" src="https://github.com/user-attachments/assets/bada24e6-3f30-40a5-8470-80aec884f823" />
<img width="1361" height="842" alt="image" src="https://github.com/user-attachments/assets/f8ce1f2a-2bc3-40eb-a865-e31edb6b4d0d" />



### Ekperimen 6
Eksperimen 1: DENDA_PER_HARI menjadi 2000
Hasil: Failures: 3.
kembaliTerlambatDikenaiDenda: expected: <3000> but was: <6000>
hitungDendaSesuaiHariTerlambat (1 hari): expected: <1000> but was: <2000>
hitungDendaSesuaiHariTerlambat (5 hari): expected: <5000> but was: <10000>
Arti: test mengunci aturan denda Rp1.000 per hari, jadi perubahan tarif langsung terdeteksi.

Eksperimen 2: hapus Math.max(0, ...)
Hasil: Failures: 1.
hitungDendaSesuaiHariTerlambat (-2 hari): expected: <0> but was: <-2000>
Arti: pengembalian lebih awal menghasilkan denda negatif. Aturan "tidak ada denda jika tidak terlambat" tidak terpenuhi lagi.

Eksperimen 3: pemeriksaan sudahKembali() dikomentari
Hasil: Failures: 1.
kembalikanDuaKaliDitolak: Expected ...AturanPeminjamanException to be thrown, but nothing was thrown.
Arti: buku yang sudah dikembalikan bisa dikembalikan lagi, sehingga stok bertambah dua kali.

Eksperimen 4: hapus @BeforeEach
Hasil: Errors: 7, Failures: 1.
7 test error karena NullPointerException: pinjamMengurangiStokDanMenetapkanJatuhTempo, pinjamDitolakJikaStokHabis, pinjamDitolakJikaMencapaiBatas, kembaliTepatWaktu, kembaliTerlambatDikenaiDenda, kembalikanDuaKaliDitolak, tanggalKembaliSebelumPinjamDitolak.
1 test gagal: pinjamDitolakJikaAnggotaTidakAda, dengan pesan Unexpected exception type thrown, expected: <AturanPeminjamanException> but was: <NullPointerException>.
4 test hitungDendaSesuaiHariTerlambat tetap lulus karena hanya memakai method static.
Arti: tanpa @BeforeEach, field service, bukuDao, buku, dan anggota bernilai null. Anotasi ini menyiapkan data baru sebelum setiap test.

### Deklarasi Ai
Dalam mengerjakan Praktikum Pertemuan 13 ini, saya menggunakan Claude (Anthropic) sebagai alat bantu belajar, dengan rincian berikut:

Memahami materi. Meminta penjelasan langkah Praktikum 1 sampai 6, termasuk cara kerja Validator, PeminjamanService, custom exception, logging, dan unit test JUnit.
Merapikan kode. Memformat ulang Validator.java, ValidatorTest.java, dan PeminjamanServiceTest.java (indentasi, urutan import). Logika kode tidak diubah. AI juga membantu membuang karakter dan teks nyasar hasil salin dari PDF yang menyebabkan error kompilasi.
Memperbaiki masalah teknis. Meminta bantuan saat file test salah lokasi (harus di Test Packages), nama paket yang salah ketik, dan git push yang ditolak.
Catatan eksperimen. Meminta bantuan menyusun kerangka dan analisis awal untuk eksperimen Praktikum 6. Hasilnya saya jalankan dan cocokkan sendiri dengan keluaran Maven di komputer saya
# P13



# P12 data buku tersimpan di MySQL melalui BukuDaoJdbc

# Deklarasi AI
 AI yang digunakan Claude AI
 Digunakan Untuk Menjelaskan Modul Praktikum dan membantu menyelasaikan eksperimen

# Hasil Eksperimen Praktikum 6

### Eksperimen 1: Tambah buku, tutup aplikasi, jalankan lagi

**Hasil:** Buku yang ditambahkan tetap ada setelah aplikasi dijalankan ulang.

**Perbandingan dengan Pertemuan 10:** Pada Pertemuan 10 data disimpan di `List` dalam memori (`BukuDaoMemori`), sehingga hilang saat aplikasi ditutup. Pada Pertemuan 12 data disimpan di tabel `buku` pada MySQL sehingga bersifat persisten.

![Eksperimen 1](screenshots/eksperimen1.png)

### Eksperimen 2: Menghapus buku PBO-001

**Hasil:** Penghapusan ditolak dengan pesan _"Buku tidak dapat dihapus karena sudah memiliki riwayat peminjaman."_ beserta detail dari MySQL.

**Mengapa ditolak:** Buku PBO-001 sudah dipakai di tabel `peminjaman`. Kolom yang merujuk ke tabel `buku` memiliki foreign key, sehingga MySQL menolak `DELETE` dan melempar `SQLIntegrityConstraintViolationException`.

**Asal pesan:** Dibuat di method `hapus()` pada `BukuDaoJdbc` (blok `catch (SQLIntegrityConstraintViolationException)`), lalu ditangkap oleh `jalankan()` di `BukuController` dan ditampilkan lewat `view.tampilkanKesalahan()`. Bagian "Detail" berasal dari `getCause().getMessage()`, yaitu pesan asli MySQL.

![Eksperimen 2](screenshots/eksperimen2.png)

### Eksperimen 3: Menghentikan MySQL lalu klik Cari

**Hasil:** Muncul dialog kesalahan _"Data buku gagal dibaca."_ dengan detail _Communications link failure_. Aplikasi tidak berhenti dan dapat dipakai lagi setelah MySQL dinyalakan.

**Penjelasan:** `Database.buka()` gagal membuat koneksi dan melempar `SQLException`. Method `query()` di `BukuDaoJdbc` membungkusnya menjadi `DataAksesException`, yang ditangkap di satu tempat oleh `jalankan()` di controller dan diubah menjadi pesan untuk pengguna.

![Eksperimen 3](screenshots/eksperimen3.png)

### Eksperimen 4: UPDATE lewat HeidiSQL, lalu klik Cari

```sql
UPDATE buku SET judul = 'Pro Git Edisi 2' WHERE kode = 'GIT-001';
```

**Hasil:** Judul buku GIT-001 pada tabel aplikasi langsung berubah menjadi "Pro Git Edisi 2".

**Mengapa langsung berubah:** Aplikasi tidak menyimpan salinan data (tanpa cache). Setiap Cari memanggil `muatData()`, lalu `query()` membuka koneksi baru dan menjalankan `SELECT`, sehingga selalu membaca data terkini di database.

![Eksperimen 4](screenshots/eksperimen4.png)

### Eksperimen 5: Kembali ke `BukuDaoMemori.denganContoh()`

**Hasil:** Aplikasi tetap berjalan normal tanpa pesan kesalahan meskipun MySQL mati.

**Penjelasan:** `BukuDaoMemori` menyimpan data di `List` dalam memori dan tidak memanggil `Database.buka()`, sehingga tidak membutuhkan MySQL. Ini menunjukkan manfaat pola DAO: cukup menukar implementasi DAO pada satu baris di `AplikasiBuku`, tanpa mengubah view dan controller.

![Eksperimen 5](screenshots/eksperimen5.png)



# P12 data buku tersimpan di MySQL melalui BukuDaoJdbc


# P11 JDBC Dasar

Program Java yang menjalankan operasi dasar JDBC (tambah, cari, ubah, hapus, dan tampilkan data) pada tabel anggota. Dibangun dengan Maven.

## Menjalankan

1. Salin `config.example.properties` menjadi `config.properties`.
2. Isi alamat database, user, dan kata sandi Anda di `config.properties`.
3. Jalankan dengan Maven:

   mvn compile exec:exec

## Hasil Keluaran

<img width="822" height="512" alt="Screenshot 2026-12-01 210558" src="https://github.com/user-attachments/assets/0c69742e-ed72-4bde-90e5-ba6c59a28022" />


Keluaran di atas menunjukkan program berjalan sampai `BUILD SUCCESS`:

- **Tambah:** anggota baru tersimpan dengan id 7.
- **Cari:** pencarian kata "uji" menemukan anggota 2410099999 (Anggota Uji, Teknik Informatika).
- **Ubah:** email diubah, 1 baris terpengaruh.
- **Hapus:** anggota uji dihapus, 1 baris terpengaruh.
- **Daftar:** daftar akhir berisi 6 anggota (2410010001 sampai 2410020006). Anggota uji sudah tidak ada, sehingga data kembali seperti semula.

# P11: Akses Database dengan JDBC

Proyek `p11-jdbc-dasar` berisi koneksi JDBC terpusat (`KoneksiDatabase`), CRUD buku (`CrudBukuKonsol`), dan CRUD anggota (`CrudAnggotaKonsol`). Semua query memakai `PreparedStatement` dan `try-with-resources`. Kredensial database dibaca dari `config.properties` yang tidak ikut ke GitHub (lihat `.gitignore`).

## Jawaban Eksperimen Praktikum 6

### 1. Laragon di-Stop, lalu menjalankan `UjiKoneksi`

Pesan yang muncul:

```
Koneksi gagal: Communications link failure

The last packet sent successfully to the server was 0 milliseconds ago. The driver has not received any packets from the server.
```

**Penjelasan:** MySQL tidak aktif, sehingga `DriverManager.getConnection()` tidak bisa terhubung ke `localhost:3306` dan melempar `SQLException`. Exception ini ditangkap oleh blok `catch (SQLException e)` di `UjiKoneksi`, lalu pesannya dicetak dengan awalan "Koneksi gagal: ". Program tidak crash.

### 2. `config.properties` diganti nama menjadi `config.txt`, lalu menjalankan `UjiKoneksi`

Exception yang terjadi: **`java.lang.IllegalStateException`** dengan pesan:

```
File config.properties tidak ditemukan. Salin config.example.properties menjadi config.properties.
```

**Dari method mana:** dilempar oleh method `bacaKonfigurasi()` di kelas `KoneksiDatabase`. Method ini dipanggil oleh `KoneksiDatabase.buka()`, yang dipanggil dari `main` di `UjiKoneksi`. Pemeriksaan `Files.exists(FILE_KONFIGURASI)` bernilai `false`, sehingga exception dilempar.

**Catatan:** `IllegalStateException` adalah *unchecked exception* (turunan `RuntimeException`), sedangkan `UjiKoneksi` hanya menangkap `SQLException`. Karena itu exception tidak tertangkap dan program berhenti dengan *stack trace* (`Exception in thread "main" ...`).

### 3. Di `CrudBukuKonsol`, kode `PBO-101` diubah menjadi `PBO-001`

`INSERT` ditolak dengan error seperti:

```
java.sql.SQLIntegrityConstraintViolationException: Duplicate entry 'PBO-001' for key 'buku.kode'
```

**Mengapa ditolak:** kode `PBO-001` sudah dipakai oleh buku "Core Java Fundamentals". Kolom `kode` pada tabel `buku` didefinisikan `VARCHAR(10) NOT NULL UNIQUE`.

**Constraint yang bekerja:** **UNIQUE** pada kolom `kode`. MySQL tidak mengizinkan dua baris dengan nilai `kode` yang sama.

### 4. Di method `cariJudul`, baris `ps.setString(1, "%" + kata + "%")` dihapus

Program melempar `SQLException` saat `ps.executeQuery()` dijalankan:

```
java.sql.SQLException: No value specified for parameter 1
```

**Penjelasan:** query `... WHERE judul LIKE ? ...` memiliki satu tanda tanya (parameter 1). Tanpa `setString(1, ...)`, parameter tersebut tidak punya nilai, sehingga query tidak bisa dijalankan. Baris itu juga yang menambahkan tanda `%` di kiri dan kanan kata agar `LIKE` mencari kata yang "mengandung", bukan yang sama persis.

> Semua perubahan eksperimen sudah dikembalikan seperti semula setelah dicoba.

**Eksperimen tambahan: konfigurasi terpusat.**
Tuliskan di sini apa yang Anda coba dan amati, misalnya:
- Apa yang terjadi jika `config.properties` tidak ada atau kata sandinya salah?
- Apakah `git status` tidak menampilkan `config.properties` setelah `.gitignore` dibuat?


## Konfigurasi Terpusat

Alamat database, user, dan kata sandi tidak ditulis di dalam kode, melainkan dipusatkan di file konfigurasi. Ada tiga file yang berperan:

| File | Masuk GitHub | Isi |
|---|---|---|
| `config.example.properties` | Ya | Contoh alamat, user, dan kata sandi kosong |
| `config.properties` | Tidak | Kredensial asli di komputer masing-masing |
| `.gitignore` | Ya | Daftar file yang tidak boleh di-commit, termasuk `config.properties` |

- **`config.example.properties`** adalah templat. File ini aman dibagikan karena kata sandinya kosong, dan menunjukkan kepada anggota tim kunci apa saja yang harus diisi.
- **`config.properties`** adalah salinan templat yang diisi dengan kredensial asli di komputer masing-masing. File ini tidak boleh masuk GitHub supaya kata sandi tidak bocor.
- **`.gitignore`** memberi tahu Git agar mengabaikan `config.properties`. Dengan begitu file berisi kata sandi tidak ikut ter-commit tanpa sengaja.

## Deklarasi Penggunaan AI

Dalam tugas ini saya menggunakan Claude (Anthropic) sebagai alat bantu untuk **menjelaskan fungsi tiga file pada bagian Konfigurasi Terpusat** (`config.example.properties`, `config.properties`, dan `.gitignore`), yaitu isi tabel dan penjelasan di atas. Kode program, proses menjalankan, dan screenshot keluaran saya kerjakan sendiri. 
# P11 JDBC Dasar




# Jawaban Eksperimen Praktikum 6: SiPerpus MVC
## Eksperimen 1: Mengganti `denganContoh()` menjadi `new BukuDaoMemori()`

**Yang tampil:** tabel kosong dan status bar menampilkan "Menampilkan 0 buku". `denganContoh()` adalah method static yang membuat DAO lalu mengisinya dengan lima buku contoh, sedangkan `new BukuDaoMemori()` hanya membuat DAO dengan daftar kosong.

**Kelas yang diubah:** hanya `AplikasiBuku`, karena di sanalah DAO dibuat. `BukuController`, `PanelBuku`, dan kelas lain tidak perlu diubah karena hanya mengenal interface `BukuDao`.

## Eksperimen 2: Menambahkan buku berkode `PBO-001`

Input lolos validasi format di `DialogBuku`. Setelah itu `BukuController.tambah()` memanggil `dao.cariKode("PBO-001")` dan hasilnya tidak `null`, karena kode itu sudah dipakai buku *Core Java Fundamentals*. Muncul pesan "Kode PBO-001 sudah dipakai buku lain."

Setelah pesan ditutup, dialog muncul kembali dengan isian sebelumnya (kode, judul, penulis, tahun, dan stok) masih terisi. Penyebabnya, perulangan `while (true)` di controller memanggil `view.tampilkanDialog("Tambah Buku", isian)` dengan `isian` dari input terakhir sebagai buku awal. Pengguna cukup mengganti kode tanpa mengetik ulang. Perulangan berhenti jika kode unik atau pengguna menekan Batal (hasil `null`).

## Eksperimen 3: Memindahkan `dao.hapus` ke dalam `PanelBuku`

**Kelas yang harus diimpor:** `id.ac.uniska.pbo2.siperpus.dao.BukuDao`, dan `PanelBuku` perlu atribut atau parameter bertipe `BukuDao`.

**Mengapa melanggar MVC:**
- Aturan praktis modul: view tidak memanggil DAO secara langsung. View hanya menyusun komponen dan menampilkan data.
- Controller seharusnya menjadi penghubung view dan model. Jika view mengakses DAO sendiri, tanggung jawab tercampur seperti pada JFrame Form di Pertemuan 3 sampai 7.
- `PanelBuku` menjadi bergantung pada lapisan data, sehingga sulit dipakai ulang atau diuji tanpa DAO, dan perubahan cara penyimpanan berisiko ikut mengubah kode tampilan.

## Eksperimen 4: Menambahkan `List<Buku> stokHabis();` pada `BukuDao`

**Kelas yang langsung gagal dikompilasi:** `BukuDaoMemori`. Kelas ini `implements BukuDao`, dan kelas konkret wajib mengimplementasikan semua method abstract dari interface. Karena `stokHabis()` belum diimplementasikan, compiler menampilkan error bahwa `BukuDaoMemori` harus mengimplementasikan method tersebut atau dideklarasikan `abstract`.

`BukuController`, `PanelBuku`, dan `AplikasiBuku` tetap dapat dikompilasi karena tidak memakai method baru itu. Setiap implementasi lain dari `BukuDao` (misalnya `BukuDaoJdbc` di Pertemuan 12) juga akan gagal dikompilasi sampai method tersebut ditulis. Inilah fungsi interface sebagai kontrak: semua implementasi dipaksa konsisten.

## Eksperimen 5: Menambahkan tombol Cetak tanpa event

**Kelas yang diubah:** `BukuController`.

Langkahnya:
1. `PanelBuku` hanya ditambah getter `getCetakButton()`, sama seperti getter tombol lain.
2. `BukuController` memasang listener di konstruktor, misalnya `view.getCetakButton().addActionListener(e -> cetak());`, lalu menulis method `cetak()` yang mengambil data dari DAO.

**Mengapa bukan `PanelBuku`:** aksi mencetak adalah tanggapan terhadap tindakan pengguna yang melibatkan pengambilan data dan keputusan alur, dan itu tanggung jawab controller. View hanya menyusun komponen dan menampilkan data. Dengan listener dipasang di controller, `PanelBuku` tetap bebas dari logika dan akses data.

## Penggunaan AI

AI claude
Digunakan Untuk Membantu menjawab eksperimen saja dan menjelaskan beberapa lagkah yang saya kurang pahami





# P07-mini-Proyek
## Deklarasi Ai
Claude Ai 
Chat Gpt

Membantu membuat Source Code di bagian KatalogBuku dan DialogBuku

## Tautan Video Demo Katalog Buku
https://drive.google.com/file/d/1VNPYTsvW8ZUDyiiyRHum32v_M8et-E-4/view?usp=drive_link
# P07-mini-proyek


# P07-Label-dan-Menu

## Deklarasi Ai
Claude Ai
Menjelaskan beberapa Langkah yang saya masih kurang Pahami dan membantu untuk memperbaiki sebagian source di Bagian p07-label-dan-menu
## Eksperimen 5
1: Tidak. Tabel tidak diberi tahu ada baris baru, jadi tampilannya baru berubah setelah dimuat ulang (misalnya lewat pencarian).

2: Nama kontak yang salah (kontak di baris 0 daftar asli, bukan Ahmad Fauzi). getSelectedRow() mengembalikan indeks tampilan hasil filter, sedangkan model memakai indeks data asli. Perlu convertRowIndexToModel.

3: Jendela utama bisa diklik saat dialog terbuka, dan kontak tidak ditambahkan. Dialog tidak lagi modal, sehingga kode pemanggil jalan terus tanpa menunggu hasil dialog.

4: Menu Ubah dan Hapus nonaktif saat tidak ada baris dipilih, dan item menu nonaktif mengabaikan accelerator-nya.

5: Baris hapusItem.setAccelerator(...) berubah dari KeyStroke VK_D + CTRL_DOWN_MASK menjadi VK_DELETE dengan modifier 0.

6: NullPointerException, karena model masih null saat initComponents() memakainya. Model harus dibuat sebelum initComponents().
# P07-Label-dan-Menu

# P06-Validasi_Input_dan_Kegunaan

## Tangkapan Layar Label Pesan
<img width="1317" height="782" alt="image" src="https://github.com/user-attachments/assets/17e5977a-491e-4ec8-8e78-45dbb72ae467" />

## Tangkapan Layar dengan Pesan Kesalahan
<img width="466" height="581" alt="image" src="https://github.com/user-attachments/assets/9fdd0a73-8869-4161-8d08-f314fe2fe94f" />

## Tabel Riview

| No. | Temuan dari Teman | Perbaikan yang Dilakukan | Commit |
|---|---|---|---|
| 1 | Input NPM berjalan dengan baik dan hanya menerima angka. | Tidak ada perbaikan. | Tidak ada |
| 2 | Validasi email berjalan dengan baik. | Tidak ada perbaikan. | Tidak ada |
| 3 | Isian Nama berfungsi dengan baik. | Tidak ada perbaikan. | Tidak ada |
| 4 | Tombol Daftar berjalan dengan baik. | Tidak ada perbaikan. | Tidak ada |
| 5 | Tombol Batal menampilkan konfirmasi dengan benar. | Tidak ada perbaikan. | Tidak ada |


## Peer Riview
### Dinilai Oleh Sopiya Nabila
<img width="1053" height="663" alt="image" src="https://github.com/user-attachments/assets/1b220d0c-452f-43da-9bfa-59af549a69b8" />
<img width="1087" height="372" alt="image" src="https://github.com/user-attachments/assets/42e1a63f-3661-470d-a2bd-5fdb97838075" />


## Deklarasi Ai
Claude Ai

Digunakan untuk menjelaskan beberapa langkah yang masih saya tidak pahami

## Eksperimen 4
1. NPM: Huruf tidak bisa dimasukkan karena program hanya mengizinkan angka. Baris penyebabnya adalah evt.consume().
2. Email: Pesan kesalahan muncul saat menekan Tab karena kolom email kehilangan fokus dan format email tidak valid.
3. Nama: Tidak muncul pesan kesalahan karena validasi Nama tidak dijalankan saat kolom kehilangan fokus.
4. Daftar: Fokus kembali ke kolom Nama karena merupakan isian pertama yang wajib diisi.
5. Alt + N: Fokus berpindah ke kolom Nama. Diatur menggunakan properti DisplayedMnemonic dan LabelFor.
6. Batal: Data tetap ada karena memilih No berarti membatalkan proses penghapusan data.

# P06-Validasi_Input_dan_Kegunaan
# P05-event-handling

## Deklarasi Ai
[Deklarasi Ai-P05.txt](https://github.com/user-attachments/files/33704415/Deklarasi.Ai-P05.txt)
Deklarasi Ai

Ai Yang di pakai: Claude Ai

1. Menjelaskan Sebagian Materi yang masih saya kurang pahami
2. membuat coding/ source koding di bagian FormAnggota Perpustakaan untuk melanjutkan pertemuan 4
3. membantu membuat eksperimen dan table pengamatan



## Eksperimen 4
[eksperimen 4-p05.txt](https://github.com/user-attachments/files/33704321/eksperimen.4-p05.txt)


1. Pesan "kali" tercetak 2 kali setiap tombol diklik.
   Event dari Events dan lambda di konstruktor sama-sama mendaftarkan
   ActionListener pada kaliButton, jadi keduanya dipanggil.
   Satu tombol sebaiknya satu cara karena aksi berjalan dobel, kode
   tersebar di dua tempat sehingga sulit dilacak, dan urutan eksekusi
   antar-listener tidak boleh diandalkan.

2. Tombol % (modulus).
   Tab Design:
   - Tambah JButton dari Palette, text "%".
   - Ganti nama variabel menjadi modButton.
   - Rapikan posisi dan ukuran.
   Tab Source:
   - Buat handler actionPerformed untuk modButton (satu cara saja).
   - Tambah operasi hasil = a % b;
   - Tangani pembagi nol (int: ArithmeticException, double: NaN).
   - Jangan edit blok initComponents() yang berwarna abu-abu.

3. Kursor langsung di isian pertama karena handler Hapus memanggil
   setText("") lalu requestFocus() / requestFocusInWindow() pada isian
   pertama. Tanpa itu, fokus tetap di tombol dan pengguna harus
   mengklik isian dulu.

## Eksperimen 3


1. Pesan "item berubah" tercetak 2 kali setiap pilihan diganti.
   ItemListener dipanggil dua kali: sekali untuk DESELECTED (item lama)
   dan sekali untuk SELECTED (item baru). Pemeriksaan getStateChange()
   == SELECTED sebelumnya menyaring pemanggilan pertama.

2. Hasil terlambat satu karakter karena saat keyPressed dijalankan,
   karakter yang baru ditekan belum masuk ke teks field. getText()
   masih mengembalikan isi sebelumnya (mengetik "25" baru "2" yang
   dikonversi). Pada keyReleased teks sudah terbarui, sehingga sinkron.

3. Di jendela Output muncul stack trace:
   java.lang.NumberFormatException: For input string: "a"
   (atau "empty String" jika isian kosong).
   Aplikasi tidak tertutup, tetapi label hasil tidak diperbarui dan
   error terus muncul setiap tombol dilepas. Karena itu try-catch
   diperlukan untuk menangani input yang tidak valid.[eksperiman 3-p05.txt](https://github.com/user-attachments/files/33704304/eksperiman.3-p05.txt)


## Tabel Pengamatan 
<img width="607" height="393" alt="Screenshot 2026-10-20 122647" src="https://github.com/user-attachments/assets/b0a54511-c258-4bfa-a347-b8165afae768" />


## Event Tombol Daftar
<img width="1911" height="1013" alt="Screenshot 2026-10-20 123440" src="https://github.com/user-attachments/assets/1f67c92c-fb31-4724-8195-59f065f5d71d" />



## Peta Event
| Komponen | Menu Events | Aksi |
|---|---|---|
| Kotak centang setuju | Item: itemStateChanged | Tombol Daftar hanya aktif jika dicentang |
| Tombol Batal | Action: actionPerformed | Kosongkan semua isian dan kembalikan fokus ke NPM |
| Tombol Daftar | Action: actionPerformed | Tampilkan ringkasan data dengan JOptionPane |
| Isian NPM | Key: keyReleased | Label kecil menampilkan jumlah digit, misalnya "8 dari 10 digit" |
| Form (JFrame) | Window: windowClosing | Minta konfirmasi sebelum aplikasi ditutup |
<img width="695" height="33" alt="Screenshot 2026-10-20 124437" src="https://github.com/user-attachments/assets/92c114cf-b4ec-426b-86d7-23f7e4067455" />

## Tampilan Perpustakaan awal saat di jalankan
<img width="640" height="602" alt="Screenshot 2026-10-20 124647" src="https://github.com/user-attachments/assets/1a3ee467-4e23-4df5-8980-7324ffd8a7f2" />

## Dialog Konfirmasi Keluar
<img width="647" height="596" alt="Screenshot 2026-10-20 124721" src="https://github.com/user-attachments/assets/62528c1c-8dd1-4d4b-9ceb-683ef178d122" />

## Dialog Tampilan Ringkasan
<img width="505" height="563" alt="Screenshot 2026-10-20 124703" src="https://github.com/user-attachments/assets/dc83a1ab-bf67-481f-980f-709c5e89453f" />

# P05-event-handling

# P04-Hasil Keluaran Layout Manager
1.Desaign dan Navigator
<img width="1233" height="875" alt="Desaign Dan Navigator" src="https://github.com/user-attachments/assets/a1e5504e-09e2-413b-8e29-94ee1fbbc920" />

2.Hasil saat di lebarkan 
<img width="1790" height="638" alt="Tampilan saat dilebarkan" src="https://github.com/user-attachments/assets/8461a234-2475-48ed-aaa8-a42fa476b96d" />
3.Hasil saat di jalankan
<img width="1911" height="1022" alt="tampilan awal" src="https://github.com/user-attachments/assets/b931181b-de4b-4f6c-a3fb-fe47211ddda3" />

# Eksperimen 1 P04
[1. flowPanel: Alignment = Center

Yang berubah saat jendela dikecilkan: FlowLayout menyusun komponen dari kiri ke kanan. Saat lebar panel tidak cukup, tombol turun ke baris berikutnya. Dengan Alignment Center, setiap baris (termasuk baris sisa yang isinya lebih sedikit) berada di tengah panel. Pada Left, tombol selalu rata ke kiri.

2.gridPanel: Rows = 0, Columns = 2

Jumlah baris yang terbentuk adalah ⌈n / 2⌉, dengan n jumlah komponen di panel. Misalnya 4 tombol menjadi 2 baris, dan 5 tombol menjadi 3 baris (baris terakhir hanya terisi satu sel).

3. boxPanel: maximumSize dan Vertical Strut

Perubahan lebar tombol: BoxLayout menghormati maximumSize komponen. Tanpa pengaturan ini, tombol hanya selebar ukuran pilihannya (preferredSize), jadi lebarnya berbeda-beda sesuai teks. Dengan maximumSize = (32767, tinggi tombol), tombol boleh melebar sampai batas hampir tak terhingga. Pada BoxLayout sumbu Y, keempat tombol akan melebar memenuhi lebar panel dan seragam, serta ikut melebar atau menyempit saat jendela diubah ukurannya. Tingginya tetap, karena batas maksimumnya sama dengan tinggi tombol

Uploading Eksperimen 1 p04.txt…]()

# eksperimen 2 P04
[Uploadi1. Weight X namaField = 0.0, lalu jendela dilebarkan
---------------------------------------------------
Hasil : namaField tetap ikut melebar bersama isian lain.
Sebab : Weight X dihitung per KOLOM (diambil nilai terbesar di kolom
        itu). Isian lain di kolom 1 masih ber-Weight 1.0, jadi kolom
        tetap melebar, dan Fill = Horizontal membuat namaField
        memenuhi selnya.
Catatan: namaField baru berhenti melebar jika Fill-nya diubah ke None
        atau semua isian di kolom 1 ber-Weight 0.
 
2. Direction formPanel dari North menjadi Center, lalu jendela ditinggikan
--------------------------------------------------------------------------
North  : form tetap menempel di atas, sisa tinggi kosong di bawah.
Center : formPanel dipaksa mengisi seluruh tinggi isiPanel. Karena
         Weight Y = 0, grid berada di tengah secara vertikal, sehingga
         form tampak melayang di tengah, tidak lagi rapat di atas.
Kesimpulan: North dipakai agar baris form tetap di atas.
 
3. Hapus setMinimumSize(getSize()), lalu jendela dikecilkan sekecil mungkin
---------------------------------------------------------------------------
Hasil : kolom isian (text field, combo box, spinner) menyusut dan
        terpotong lebih dulu, lalu tombol Batal/Simpan ikut terpotong.
        Label di kiri bertahan lebih lama karena lebarnya sudah pas
        dengan teksnya.
Sebab : tanpa batas minimum, jendela bisa lebih kecil dari ukuran
        yang dibutuhkan komponen. setMinimumSize(getSize()) setelah
        pack() mencegah hal itu.
 ng Eksperimen 2 p04.txt…]()

# Refleksi
[Refleksi G - P04 .txt](https://github.com/user-attachments/files/33700152/Refleksi.G.-.P04.txt)
1. Mengapa Null/Absolute Layout dihindari?

Komponen memakai koordinat piksel tetap, sehingga tidak menyesuaikan saat jendela diubah ukurannya, tampilannya bisa rusak di platform, DPI, atau font berbeda, dan sulit dipelihara saat komponen ditambah atau dihapus.

2. FlowLayout vs GridLayout saat dilebarkan
FlowLayout: ukuran komponen tetap, hanya posisinya bergeser (dan turun baris jika sempit).
GridLayout: semua sel dan komponen ikut melebar sama besar.
3. Fungsi Weight X dan Fill
Weight X: menentukan pembagian sisa ruang horizontal ke kolom (0 = tidak melebar, 1.0 = menerima sisa ruang).
Fill: menentukan apakah komponen mengisi penuh cell-nya (None, Horizontal, Vertical, Both).

Keduanya dipakai bersama agar text field ikut memanjang.

4. Mengapa formPanel dibungkus isiPanel dan diletakkan di North?

Agar form tidak ditarik memenuhi seluruh tinggi jendela. Di North, tinggi form tetap sesuai isinya, lebarnya tetap ikut melebar, dan ruang kosong berada di bawah sehingga baris form tetap rapat.

5. Dua prinsip desain
Konsistensi: label rata kiri di satu kolom, input sejajar dengan lebar sama, jarak antar baris seragam (Insets [0, 0, 6, 0]).
Pengelompokan (proximity): label berdekatan dengan inputnya, radio button Jenis Anggota dikelompokkan dalam satu ButtonGroup, dan tombol Simpan/Hapus dipisah di tombolPane bagian South.

# Deklarasi Ai:
AI: Claude Ai

 1.menjelaskan beberapa Praktikum Yang masih saya tidak pahami 
 2.membantu saya untuk beberapa letak panel di Frame yang masih saya tidak pahami 
 3.membantu saya dibagian layout seperti di bagian gridbaglayout 



#  Saling Menilai
<img width="673" height="511" alt="Screenshot 2026-10-13 165845" src="https://github.com/user-attachments/assets/1f75fecd-952f-47c6-ae29-68519fd18522" />


# Sketsa Jframe
<img width="1243" height="1280" alt="6228970956516955380" src="https://github.com/user-attachments/assets/753aca41-92d4-429b-b246-fdcce0bf148b" />

# Table rancangan
<img width="511" height="287" alt="image" src="https://github.com/user-attachments/assets/ea18f214-e443-4619-ae9f-46e57b2af337" />


# P04-Hasil Keluaran Layout Manager


# P03-Komponen GUI Swing

# Mode Gelap
<img width="1152" height="757" alt="Screenshot 2026-10-02 194046" src="https://github.com/user-attachments/assets/e46249e1-f9ec-44c1-8eca-6607a82747ed" />


# Mode Terang
<img width="822" height="592" alt="Screenshot 2026-10-02 194040" src="https://github.com/user-attachments/assets/22b2552c-f89a-4c0a-bb77-984e4bd41e61" />

# Desaign dan Navigator FromTiketTravel
<img width="1046" height="832" alt="Screenshot 2026-10-13 140946" src="https://github.com/user-attachments/assets/5caadfd7-5c2d-4753-bd46-461c24ca90ec" />

# Refleksi G


1. Top-level container, intermediate container, atomic component
   - Top-level container: wadah paling luar yang punya jendela sendiri
     dan menjadi akar hierarki. Contoh: JFrame.
   - Intermediate container: wadah di dalam top-level untuk
     mengelompokkan dan mengatur tata letak komponen. Contoh: JPanel.
   - Atomic component: komponen dasar yang berinteraksi langsung dengan
     pengguna dan tidak menampung komponen lain. Contoh: JButton.

2. JRadioButton perlu buttonGroup yang sama agar saling eksklusif:
   memilih satu otomatis membatalkan yang lain. Tanpa grup, beberapa
   radio bisa terpilih bersamaan.

3. Pilih JComboBox jika pilihan banyak atau ruang form terbatas
   (contoh: program studi). Pilih JRadioButton jika pilihan sedikit
   (2-4) dan sebaiknya terlihat sekaligus (contoh: jenis anggota).

4. initComponents() adalah kode otomatis NetBeans yang dibuat ulang
   setiap tab Design berubah, sehingga edit manual akan tertimpa atau
   merusak sinkronisasi Design dan Source. Kode tambahan ditulis di
   konstruktor setelah initComponents(), di method handler event, atau
   di method buatan sendiri di luar blok abu-abu.

5. FlatLightLaf.setup() harus dipanggil sebelum form dibuat karena look
   and feel dipasang saat komponen dibuat. Jika dipanggil setelahnya,
   komponen tetap memakai tampilan lama. Letakkan di awal main, sebelum
   new FormAnggotaPerpustakaan().setVisible(true).

# P03-Komponen GUI Swing
