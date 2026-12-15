# QA manual Rogue Dungeon

Catat revisi, OS, versi JDK/Maven, nama hero, rute dan hasil tiap percobaan. Mulai dari [panduan instalasi](README.md). Setelah game terbuka, jangan ketik apa pun di terminal. Di setiap langkah, pastikan jendela tetap responsif, tidak ada exception dan satu klik lanjut hanya memindahkan satu bagian. Catat floor, bagian, HP, aksi terakhir dan tangkapan layar bila gagal.

## Alur utama

- [ ] Tekan **F11** di menu dan saat membuka Character. Ukuran layar berubah tanpa title bar atau tombol X, dan panel tetap berada di dalam game.

- [ ] Saat pertama masuk, simpan nama di menu. Nama kosong ditolak. Mulai ulang dan periksa nama tetap tersimpan. **Begin Adventure** langsung membuka pilihan ruangan. Pastikan nama benar pada floor 1 bagian 1.
- [ ] Saat penunjuk di luar kartu, pastikan tidak ada kartu tersorot sebelum menekan Tab. Klik kartu **Enter**. Di ruangan berikutnya, coba tekan angka pada kartu. Pastikan lanjut terkunci sebelum ruangan selesai. Buka dan tutup **Character** tanpa berpindah ruangan.
- [ ] Selesaikan satu perjalanan tanpa restart: floor 1 bagian 1–6 → floor 2 bagian 1–7 → floor 3 bagian 1–8. Pastikan hero, barang dan gold terbawa. Prioritaskan Training dan pulihkan HP sebelum Boss.
- [ ] Pada perjalanan terpisah, terus bertarung tanpa menyembuhkan hero sampai HP habis. Tutup **Game Over** dan mulai lagi. Pastikan hero baru mulai dari awal tanpa hadiah lama.

- [ ] **Character** — Pasang pedang dan armor. Periksa kedua slot dan label EQUIPPED, lalu bandingkan perubahan ATK atau DEF dengan nilai aktual setelah mengganti item. Coba gunakan potion saat HP hampir penuh dan pastikan prediksi berhenti di HP maksimum. Saat HP penuh, tombol HP FULL harus nonaktif dan stok tetap. Pastikan item di bawah baris keempat dapat dipilih dengan menggulir tas.

## Per ruangan

- [ ] **Hadiah** — Tanpa membuka Log, periksa gold, EXP jika ada, kenaikan level, ikon dan nama item setelah Monster, Treasure dan Mimic. Pastikan nilai duplikat sudah termasuk dalam total gold dan hadiah tetap terlihat sampai Continue.

Pilih **Fight** (Boss) atau **Open Chest** (Treasure), lalu **Continue** setelah selesai. Buka dan tutup **Log** di ruangan dan battle; catatan tidak tampil permanen. Ulangi perjalanan untuk cabang acak yang belum muncul; jangan tandai lulus jika belum diuji.

- [ ] **Monster** — Klik kartu atau tekan angka rutenya. Pastikan battle langsung menampilkan sprite, nama dan HP musuh tanpa tombol **Fight**. Tekan **Attack**, tunggu serangan balik, ulangi sampai musuh kalah. Pastikan HP berubah, hadiah diberikan sekali, serangan terkunci dan lanjut membuka pilihan berikutnya.
- [ ] **Boss** — Di floor 3 bagian 8 hanya ada Boss. Kalahkan Minotaur, pilih **Finish Dungeon**, periksa dialog **Victory** lalu tutup. Menu harus muncul, bukan floor 4.
- [ ] **Treasure biasa** — Cari kartu Treasure di floor 1 bagian 6 atau floor 2 bagian 7. Buka peti, periksa kenaikan gold dan hadiah tanpa battle. Interaksi kedua tidak boleh menggandakan hadiah.
- [ ] **Treasure Mimic** — Ulangi Treasure hingga peti memicu battle. Serang, periksa perubahan peti menjadi Mimic saat serangan balasan pertama. Kalahkan Mimic, cek hadiah sekali lalu lanjut.
- [ ] **Campfire** — Masuk dengan HP berkurang (tersedia di floor 3 bagian 7). HP otomatis penuh dan pesan menunjukkan jumlah yang pulih. Klik di mana saja untuk maju satu ruangan. Ulangi saat HP penuh; pastikan pesan sesuai dan Enter juga bisa digunakan.
- [ ] **Training** — Catat statistik di **Character**. Pilihan Attack, Defense atau Max HP langsung muncul. Pilih satu, cek bonus dan EXP, lalu klik area kosong atau tekan Enter untuk maju tepat sekali. Uji pilihan lain pada kunjungan berikutnya.
- [ ] **Shop** — Masuk ke Shop di floor 2 atau 3 bagian 4. Daftar barang harus langsung terlihat. Pilih barang terjangkau, klik **Buy Item** dan cek gold serta inventaris. Coba pembelian dengan dana kurang; saldo tidak boleh negatif. Klik **Exit** dan pastikan langsung berpindah ke pilihan ruangan berikutnya. Ulangi tanpa membeli.

## Batas perubahan

- Accessibility Lead: paket `gui/` dan `src/main/resources/` di modul Roguelike. Mulai dari hasil visual terbaru, jangan menimpa pekerjaan visual yang belum diintegrasikan.
- CI Optimiser: `.github/`, `Roguelike/pom.xml` dan `Roguelike/src/test/`.
- Project Lead: README, checklist ini, `.gitignore`, integrasi logika di luar GUI dan keputusan merge. Koordinasikan perpindahan kepemilikan sebelum mengedit file lintas area.

Tahan merge sampai hasil visual pengguna tersedia, build dari checkout bersih berhasil, dan alur akhir diuji pada gabungan perubahan.
