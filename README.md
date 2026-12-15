# Rogue Dungeon

Game dungeon Java Swing untuk desktop. Pilih satu ruangan per bagian, kelola HP dan perlengkapan, lalu kalahkan Minotaur di akhir floor 3.

## Menjalankan dari nol

Pasang Git, **JDK 21** (bukan hanya JRE) dan Apache Maven 3.8.7 atau lebih baru. Gunakan sesi desktop dengan layar grafis dan koneksi internet untuk unduhan Maven pertama. Buka terminal:

```sh
git clone https://github.com/Laplace0021/game.git
cd game/Roguelike
java -version
mvn -version
mvn compile exec:java
```

Pastikan kedua pemeriksaan versi menunjukkan Java 21. Jika muncul `release version 21 not supported`, arahkan `JAVA_HOME` ke folder JDK 21 dan letakkan direktori `bin`-nya di awal `PATH`. Jika Maven tidak menemukan proyek, pastikan direktori aktif berisi `pom.xml`.

Game dibuka dalam layar penuh tanpa bingkai. Tekan **F11** untuk beralih ke ukuran jendela atau kembali ke layar penuh. Saat pertama kali bermain, isi nama hero lalu tekan Enter atau **Save Name**. Nama tersimpan di komputer ini; gunakan **Change Name** untuk menggantinya. **Begin Adventure** langsung memulai perjalanan baru. Klik kartu tujuan atau tekan angka yang tertera pada kartu untuk masuk. Di Campfire, HP pulih otomatis. Klik di mana saja setelah pesan pemulihan muncul untuk lanjut. Gunakan tombol di jendela game, bukan terminal. Pilih **Exit Dungeon** di menu untuk berhenti.

## Struktur

Di dalam `Roguelike/`:

- `pom.xml`: konfigurasi Maven dan titik masuk Swing, `gui.MainFrame`.
- `src/main/java/com/laplace/roguelike/`: `gui/` untuk panel dan dialog, `core/` untuk pertarungan, pilihan ruangan dan hadiah, `room/` untuk jenis ruangan, `entity/` untuk hero dan musuh, `item/` dan `Inventory/` untuk barang dan perlengkapan.
- `src/main/resources/sprites/`: aset PNG yang dimuat oleh `AssetManager`.
- `src/test/java/`: pengujian logika dan rendering tanpa layar. Jalankan `mvn -B -q verify` dari `Roguelike/`.
- `target/`: hasil build lokal, bukan sumber untuk diedit atau di-commit.

## Mengganti sprite

Tutup game. Ganti `src/main/resources/sprites/<nama>.png` dengan PNG valid bernama sama, termasuk huruf kecilnya. Contoh: `player.png` untuk hero, `scene-object-chest.png` untuk peti di ruangan, `item-sword.png` untuk ikon pedang, `scene-camp.png` untuk latar Campfire dan `mimic.png` untuk wujud aslinya. Pertahankan ukuran kanvas dan transparansi aset lama agar posisinya konsisten. Jalankan lagi `mvn compile exec:java` dari `Roguelike/` agar Maven menyalin aset dan cache gambar dimulai ulang. Periksa hasilnya di ruangan terkait, bukan hanya di menu.

Lihat [checklist QA manual](QA.md) untuk pengujian dan pembagian file.
