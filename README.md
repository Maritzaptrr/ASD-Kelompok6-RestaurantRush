# RESTAURANT RUSH: KITCHEN CRISIS

Permainan simulasi manajemen restoran berbasis Java Console. Pemain mengelola pesanan selama satu shift 60 menit, memilih pesanan yang akan dimasak, dan menyelesaikan tahapan resep sesuai dependensi graph.

## 1. Kebutuhan

- Java JDK 11 atau lebih baru.
- Terminal yang mendukung ANSI escape sequence untuk pembaruan tampilan Cooking Station.

## 2. Menjalankan permainan

### Windows

1. Ekstrak ZIP.
2. Buka folder `RestaurantRush_Final`.
3. Jalankan `run.bat` atau jalankan melalui Command Prompt/PowerShell.

### macOS/Linux

```bash
chmod +x run.sh
./run.sh
```

Atau jalankan secara manual:

```bash
javac -d out src/*.java
java -cp out Main
```

## 3. Jadwal pesanan final

Deadline pada tabel adalah waktu absolut dalam Game Time. Di implementasi, `Order` tetap menghitung deadline dengan rumus `Arrival Time + Preparation Time`.

| Order ID | Menu | Arrival Time | Deadline | Durasi resep |
|---|---|---:|---:|---:|
| #0050 | Steak | 0 | 30 | 11 menit |
| #0020 | Fried Rice | 0 | 31 | 6 menit |
| #0080 | Pasta | 2 | 15 | 7 menit |
| #0035 | Steak | 12 | 54 | 11 menit |
| #0065 | Fried Rice | 18 | 55 | 6 menit |
| #0090 | Fried Rice | 26 | 36 | 6 menit |
| #0005 | Pasta | 26 | 43 | 7 menit |
| #0010 | Fried Rice | 50 | 60 | 6 menit |

Pesanan yang datang pada waktu yang sama dimasukkan ke Order Board pada siklus kedatangan yang sama. Pesanan yang belum tiba tidak ditampilkan.

## 4. Aturan permainan

- Durasi shift: 60 menit.
- Selesai tepat waktu (waktu selesai <= deadline): **+100 poin**.
- Selesai terlambat: **+50 poin**.
- Pesanan dibatalkan: **-100 poin**.
- Pesanan masih aktif dan overdue saat shift berakhir: **-100 poin**.
- Pesanan masih aktif tetapi belum overdue saat shift berakhir: **0 poin**.
- Pesanan yang belum selesai ketika melewati batas shift tidak dihitung sebagai completed.
- Shift berakhir otomatis pada menit ke-60. Tidak ada opsi menutup dapur lebih awal.
- `Quit Game` keluar tanpa evaluasi skor akhir.

### Target skor

| Skor akhir | Hasil | Bintang |
|---|---|---:|
| 800 atau lebih | Perfect Win | 3 |
| 700–799 | Win | 2 |
| Di bawah 700 | Lose | 0 |

## 5. Alur memasak

- Setiap menu memiliki `RecipeGraph` berbentuk Directed Acyclic Graph (DAG).
- Pemain hanya dapat memilih tahapan berstatus `READY`.
- `LOCKED` berarti prasyarat belum terpenuhi; `DONE` berarti tahapan sudah selesai.
- Durasi setiap tahapan menambah Game Time.
- Progress memasak disimpan per pesanan, sehingga proses satu pesanan tidak mengubah progress pesanan lain.
- Order Board hanya menampilkan pesanan aktif dan diurutkan berdasarkan deadline menggunakan Selection Sort.

## 6. Struktur data dan algoritma

- **Binary Search Tree (BST):** menyimpan dan mencari pesanan berdasarkan Order ID.
- **Selection Sort:** mengurutkan pesanan aktif berdasarkan deadline.
- **Graph (adjacency list):** merepresentasikan dependensi tahapan resep.
- **Topological Sort (Kahn):** memvalidasi bahwa graph resep tidak memiliki siklus.
- **In-degree dan set tahapan selesai:** menentukan tahapan resep yang tersedia dan menjaga progress tiap pesanan.

## 7. Pengujian skenario

Smoke test menggunakan `GameManager` dan menjalankan tahapan graph resep yang sebenarnya, bukan mengganti durasi resep dengan angka simulasi.

Jalankan di Windows/macOS/Linux dengan JDK 11+:

```bash
./test.sh
```

Di Windows, gunakan:

```bat
test.bat
```

Skenario yang diuji:

1. Perfect Win: 800 poin.
2. Satu kesalahan awal: 750 poin.
3. Rute simulasi Shift 03: memilih #0050, #0080, #0020, #0035, #0090, #0005, #0065, lalu #0010: 650 poin.
4. Jalur alternatif: memilih #0050, #0020, #0080, #0035, #0005, #0065, #0090, lalu #0010: 700 poin.

**Catatan balancing:** kesalahan memilih #0035 pada menit ke-24 tidak otomatis membuat pemain kalah pada semua kemungkinan urutan berikutnya. Jalur alternatif tertentu masih dapat menghasilkan tepat 700 poin. Hasil pengujian ini dipertahankan secara transparan; tidak ada klaim bahwa satu kesalahan tertentu selalu memaksa pemain kalah.

## 8. Struktur folder

```text
RestaurantRush_Final/
├── src/          # Source code Java
├── tests/        # Smoke test skenario balancing
├── run.bat       # Menjalankan permainan di Windows
├── run.sh        # Menjalankan permainan di macOS/Linux
├── test.bat      # Menjalankan smoke test di Windows
├── test.sh       # Menjalankan smoke test di macOS/Linux
├── README.md
└── CHANGELOG.md
```
