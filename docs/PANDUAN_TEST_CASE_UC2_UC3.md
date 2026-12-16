# Panduan Pengujian End-to-End — CekDapur (Use Case 2 & Use Case 3)

Dokumen ini berisi daftar *test case* untuk anggota kelompok yang memegang **Use Case 2 (Pengingat Kedaluwarsa)** dan **Use Case 3 (Riwayat Stok)** setelah integrasi ke branch `main`.

---

## Persiapan Sebelum Menguji

1. Pastikan sudah berada di branch `main` versi terbaru:
   ```powershell
   git checkout main
   git pull origin main
   ```
2. Pastikan file `secrets.properties` di root project sudah berisi `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY` yang valid.
3. Di Android Studio: klik **File → Sync Project with Gradle Files**, lalu jalankan ke HP fisik / emulator dengan tombol **Run (`▶`)**.
4. *(Opsional)* Jika ingin menguji kondisi instalasi baru (termasuk *auto-seed* data demo `Susu UHT`, `Roti Tawar`, `Telur Ayam`, `Mie Instan`), *uninstall* aplikasi lama terlebih dahulu sebelum **Run (`▶`)**.

---

## A. Test Case Anggota 2 — Use Case 2: Pengingat Kedaluwarsa

| No | Skenario Uji | Langkah Pengujian | Hasil yang Diharapkan |
|----|--------------|-------------------|-----------------------|
| **UC2-01** | **Izin Notifikasi (Android 13+)** | Buka aplikasi pertama kali di HP/emulator Android 13+. | Muncul dialog sistem permintaan izin notifikasi (`POST_NOTIFICATIONS`). Jika disetujui, aplikasi siap menampilkan notifikasi pengingat. |
| **UC2-02** | **Pengelompokan & Urgensi Pengingat** | Siapkan beberapa item stok di UC1 dengan variasi tanggal kedaluwarsa (`< 0` hari / lewat, `0` hari / hari ini, `1` hari / besok, `2–3` hari, `4–7` hari, dan `> 7` hari). Buka tab **Pengingat**. | Item tampil sesuai kelompok yang benar (`SUDAH KEDALUWARSA`, `HARI INI`, `BESOK`, `3 HARI LAGI`, `MINGGU INI` untuk 4–7 hari, dan `MASIH AMAN (> 7 HARI)` untuk > 7 hari). |
| **UC2-03** | **Notifikasi Kedaluwarsa Otomatis** | Tambah/ubah item dengan tanggal kedaluwarsa **hari ini** atau **besok** (dalam rentang `daysBefore` pengaturan). Atau buka **Pengaturan Pengingat** lalu klik **Simpan Pengaturan**. | Notifikasi sistem Android muncul menampilkan nama bahan makanan yang mendekati/melewati kedaluwarsa. |
| **UC2-04** | **Tunda Pengingat (`SnoozeBottomSheet`)** | Di tab **Pengingat**, tekan tombol **Tunda** pada salah satu item → pilih durasi tunda pada sheet *"Tunda pengingat?"* → tekan **Tunda**. | Sheet tertutup dan item langsung disembunyikan dari daftar pengingat hingga tanggal tunda berakhir. |
| **UC2-05** | **Persistensi Tunda Pengingat** | Tutup aplikasi (*force close* dari *Recent Apps*), lalu buka kembali tab **Pengingat**. | Item yang ditunda tetap tidak muncul di daftar pengingat. |
| **UC2-06** | **Pengaturan Pengingat (Aktif & Jadwal)** | Tekan ikon **Pengaturan (⚙)** di kanan atas → aktifkan toggle pengingat, ubah jumlah hari sebelum kedaluwarsa dan jam pengingat → tekan **Simpan Pengaturan**. | Kembali ke tab **Pengingat**. Saat halaman **Pengaturan Pengingat** dibuka ulang, nilai yang baru disimpan tetap tampil dan jadwal WorkManager diperbarui. |
| **UC2-07** | **Nonaktifkan Pengingat** | Buka **Pengaturan Pengingat** → matikan toggle pengingat → tekan **Simpan Pengaturan**. | Jadwal WorkManager dibatalkan dan aplikasi tidak mengirim notifikasi pengingat otomatis. |
| **UC2-08** | **Titik Sambung *"Tandai Habis"* (UC2 → UC1)** | Di tab **Pengingat**, tekan **Tandai Habis** pada salah satu item. | Navigasi berpindah ke **Detail Barang** (UC1) untuk item tersebut agar user dapat mencatat pemakaian (*Dipakai* / *Dibuang*). |
| **UC2-09** | **Rotasi Layar di Pengingat** | Di tab **Pengingat**, putar layar ke **Landscape** lalu kembali ke **Portrait**. | Daftar pengingat tetap tampil dengan rapi tanpa *crash*. |

---

## B. Test Case Anggota 3 — Use Case 3: Riwayat Stok

| No | Skenario Uji | Langkah Pengujian | Hasil yang Diharapkan |
|----|--------------|-------------------|-----------------------|
| **UC3-01** | **Pencatatan Otomatis Aksi `added`** | Tambah 1 barang baru di tab **Stok** (UC1), lalu buka tab **Riwayat**. | Muncul entri baru bertipe **Ditambahkan** dengan nama barang, jumlah setelah ditambah, satuan, dan label waktu (mis. `HARI INI`). |
| **UC3-02** | **Pencatatan Otomatis Aksi `used` / `wasted` (Sebagian)** | Buka **Detail Barang** di UC1 → tekan **Catat Pemakaian** → pilih **Dipakai** (atau **Dibuang**) → kurangi sebagian stok → tekan **Simpan ke Riwayat**. Lalu buka tab **Riwayat**. | Muncul entri bertipe **Dipakai** (atau **Dibuang**) dengan jumlah sebelum → sesudah, dan **Ringkasan Bulan Ini** di bagian atas ter-update (`X Dipakai` / `Y Dibuang`). |
| **UC3-03** | **Pencatatan Otomatis Aksi `used` / `wasted` (Habis Sampai 0)** | Di **Detail Barang**, tekan **Catat Pemakaian** → habiskan seluruh sisa stok hingga `0` → tekan **Simpan ke Riwayat**. Lalu buka tab **Riwayat**. | Item hilang dari daftar **Stok** (UC1), dan di tab **Riwayat** tetap tercatat sebagai **Dipakai** (atau **Dibuang**), bukan *Dihapus*. |
| **UC3-04** | **Pencatatan Otomatis Aksi `deleted`** | Di **Detail Barang**, tekan **Hapus** → konfirmasi **Hapus**. Lalu buka tab **Riwayat**. | Entri riwayat untuk barang tersebut tetap tersimpan dengan tipe **Dihapus**. |
| **UC3-05** | **Filter Tipe Kejadian (`FilterRiwayat`)** | Di tab **Riwayat**, klik setiap chip filter secara bergantian (`Semua`, `Ditambahkan`, `Dipakai`, `Dibuang`, dst.). | Daftar riwayat tersaring sesuai tipe kejadian yang dipilih. |
| **UC3-06** | **Detail Riwayat (`DetailRiwayatScreen`)** | Klik salah satu item pada daftar **Riwayat**. | Membuka halaman **Detail Riwayat** dengan nama barang, badge tipe kejadian, waktu (`d MMM yyyy, HH.mm`), jumlah sebelum, jumlah sesudah, dan selisih perubahan. |
| **UC3-07** | **Tombol Back dari Detail Riwayat** | Di **Detail Riwayat**, tekan tombol **Back** di header maupun tombol Back sistem Android. | Kembali ke daftar **Riwayat** (bukan keluar dari aplikasi). |
| **UC3-08** | **Rotasi Layar di Riwayat (`LazyList` State)** | Di tab **Riwayat** dan saat membuka **Detail Riwayat**, putar layar ke **Landscape** lalu kembali ke **Portrait**. | Daftar riwayat dan halaman detail yang sedang dibuka tetap terjaga tanpa hilang. |
| **UC3-09** | **Titik Sambung *"Lihat semua"* (UC1 → UC3)** | Di **Detail Barang** (UC1), tekan **Lihat semua** pada bagian *"RIWAYAT BARANG INI"*. | Langsung berpindah ke tab **Riwayat** dengan tab aktif di bottom bar berpindah ke **Riwayat**. |
