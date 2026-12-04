# Panduan Aset UI

Semua tampilan sekarang diambil dari gambar buatanmu. Kode tidak lagi menggambar kotak, panel, tombol, atau bar sendiri.
Yang tetap ditulis kode hanya **teks** (nama, skor, dialog, angka stat), karena isinya berubah-ubah.

## Cara kerjanya

- Taruh PNG di `assets/images/` (atau `assets/images/ui/`) dengan **nama file persis** seperti di tabel. Tanpa ubah kode.
- Ukuran di tabel = ukuran yang dipakai di layar (layar virtual 1280x720). Kalau gambarmu beda ukuran, gambar tetap ditarik ke ukuran itu. Supaya pixel art tetap rapi, gambar persis segitu.
- Gambar yang belum ada ditandai **garis magenta + nama file + ukuran** supaya kamu tahu apa yang kurang dan di mana letaknya. Nama yang kurang juga dicetak ke console: `[ART] belum ada: ...`.
- Kalau semua gambar sudah jadi, ubah `SHOW_PLACEHOLDERS` jadi `false` di `ui/Art.java`. Setelah itu gambar yang hilang tidak digambar sama sekali.
- Posisi dan ukuran semua elemen ada di satu file: `ui/UiLayout.java`. Mau geser panel setelah menggambar? Ubah angkanya di situ saja.
- Koordinat: (0,0) di kiri bawah.

## 1. Latar (1280x720)

| File | Dipakai di | Status |
|---|---|---|
| `bg_menu.png` | Menu utama dan layar ending | sudah ada (nama file lamamu `bg_menu 1.png` sudah diganti, karena kode mencari `bg_menu`) |
| `bg_career.png` | Layar karier dan layar hasil | sudah ada |
| `bg_match.png` | Match (lapangan tanpa pemain dan bola) | sudah ada |
| `bg_story.png` | Layar cerita (ruang ganti) | sudah ada |

## 2. Karakter dan objek (PNG transparan)

| File | Ukuran gambar | Tampil sebagai | Status |
|---|---|---|---|
| `player.png` | 256x256 | 110px di karier, 150px di match, 300px di cerita | sudah ada |
| `teammate.png` | 256x256 | 130px di match, 300px di cerita (Rafi) | sudah ada |
| `opponent.png` | 256x256 | 150px di match, menghadap kiri | **belum** |
| `coach.png` | 256x256 | 300px di cerita (Coach Bima) | **belum** |
| `journalist.png` | 256x256 | 300px di cerita (Maya) | **belum** |
| `ball.png` | 48x48 | 48px di match | **belum** |
| `logo.png` | 640x180 | menu utama (judul game) | **belum** |

## 3. Panel dan bingkai (folder `images/ui/`)

Semua ini **belum ada**. Area dalam panel dipakai teks, jadi beri ruang kosong sekitar 15-20px dari tepi.

| File | Ukuran | Dipakai di | Catatan |
|---|---|---|---|
| `ui/panel_header.png` | 1200x80 | karier: bar judul atas | judul ronde di kiri, info lawan di kanan |
| `ui/panel_card.png` | 390x350 | karier: 3 kartu (Pemain, Latihan, Taktik) | satu gambar dipakai 3 kali |
| `ui/panel_info.png` | 780x200 | karier: kotak bawah (info lawan, rekor, pesan status) | |
| `ui/scoreboard.png` | 600x95 | match: papan skor tengah atas | nama tim + skor di baris atas, menit di baris bawah |
| `ui/panel_small.png` | 280x85 | match: kotak info ronde (kiri atas) dan kotak agregat (kanan atas) | satu gambar dipakai 2 kali |
| `ui/panel_message.png` | 600x55 | match: kotak pesan kejadian terakhir | |
| `ui/panel_log.png` | 280x370 | match: log kejadian (kanan) | judul "KEJADIAN" di atas, daftar teks di bawahnya |
| `ui/panel_actions.png` | 900x210 | match: panel bawah tempat tombol aksi | |
| `ui/panel_big.png` | 900x600 | layar hasil dan layar ending | satu gambar dipakai 2 kali |
| `ui/dialog_box.png` | 850x340 | cerita: kotak dialog | teks dialog mulai dari kiri atas |
| `ui/nametag.png` | 260x50 | cerita: label nama pembicara (menempel di atas dialog) | tidak muncul untuk Narator dan Pemain |
| `ui/input_name.png` | 340x56 | menu: kolom ketik nama | |

## 4. Bar stat dan energi

Frame digambar dulu, lalu isi digambar **dipotong** sesuai persentase (tidak diperkecil), jadi isi aman kalau punya motif.

| File | Ukuran | Catatan |
|---|---|---|
| `ui/bar_frame.png` | 200x16 | bingkai kosong, dipakai untuk semua bar |
| `ui/bar_fill_passing.png` | 196x12 | isi bar Passing (kamu bebas kasih warna sendiri) |
| `ui/bar_fill_shooting.png` | 196x12 | isi bar Shooting |
| `ui/bar_fill_stamina.png` | 196x12 | isi bar Stamina |
| `ui/bar_fill_energy.png` | 196x12 | isi bar Energi (karier dan match) |

Isi bar digambar 2px di dalam frame (`BAR_INSET` di `UiLayout`).

## 5. Tombol

Ada **4 ukuran** tombol. Teks label ditulis kode di tengah gambar, jadi gambar tombol dibuat **kosong tanpa tulisan**.

| Skin | Ukuran | Dipakai untuk |
|---|---|---|
| `ui/btn_large` | 400x80 | MAIN PERTANDINGAN, LANJUT (match, cerita, hasil), PELUIT AKHIR |
| `ui/btn_medium` | 340x60 | menu utama (3), 3 tombol Latih, Batalkan latihan, 3 pilihan Taktik di karier, ending (2) |
| `ui/btn_small` | 200x60 | SIMPAN, MENU UTAMA, UMPAN, TEMBAK, LEPAS, BATAL, 3 pilihan Taktik saat turun minum |
| `ui/btn_choice` | 1200x64 | tiga pilihan jawaban di layar cerita |

Tiap skin punya hingga 4 kondisi. Hanya `_normal` yang wajib:

| File | Kapan tampil | Kalau tidak dibuat |
|---|---|---|
| `ui/btn_large_normal.png` | biasa | **wajib** |
| `ui/btn_large_hover.png` | kursor di atas tombol | `_normal` dicerahkan otomatis |
| `ui/btn_large_disabled.png` | tombol mati (energi habis, dll) | `_normal` digelapkan otomatis |
| `ui/btn_large_selected.png` | terpilih (taktik yang aktif) | `_normal` diberi warna kuning otomatis |

Pola yang sama untuk `btn_medium_*`, `btn_small_*`, `btn_choice_*`.
`_selected` hanya terpakai di `btn_medium` (taktik karier) dan `btn_small` (taktik turun minum).

Jadi minimal kamu menggambar **4 file tombol** (`_normal`), sisanya bonus.

### Opsional: gambar khusus per tombol (teks ikut digambar)

Mau tombol tertentu punya desain sendiri dengan tulisan di dalam gambar? Buat `ui/btn_<id>_normal.png`
(plus `_hover`, `_disabled`, `_selected` kalau mau) dengan ukuran sesuai skin-nya. Kalau file ini ada,
tombol itu memakainya dan kode **tidak menulis label** lagi. Kalau tidak ada, tombol memakai skin umum.

| id | Tombol | Ukuran |
|---|---|---|
| `menu_new`, `menu_continue`, `menu_quit` | MULAI KARIER BARU, LANJUTKAN, KELUAR | 340x60 |
| `career_play` | MAIN PERTANDINGAN | 400x80 |
| `career_undo` | Batalkan latihan | 340x60 |
| `career_save`, `career_menu` | SIMPAN, MENU UTAMA | 200x60 |
| `match_finish` | PELUIT AKHIR | 400x80 |
| `match_pass`, `match_shoot`, `match_skip`, `match_undo` | UMPAN, TEMBAK, LEPAS, BATAL | 200x60 |
| `result_next`, `story_next` | LANJUT | 400x80 |
| `end_again`, `end_menu` | MAIN LAGI, MENU UTAMA | 340x60 |

Contoh: `ui/btn_menu_new_normal.png`. Tombol yang labelnya berubah-ubah (Latih, Taktik, pilihan cerita, LANJUT di match)
tidak punya versi khusus, karena teksnya tidak bisa digambar permanen.

## 6. Font (opsional)

Taruh BitmapFont buatanmu (`.fnt` + `.png`, bisa dibuat dengan Hiero) di `assets/fonts/`:
`font.fnt` (teks biasa), `big.fnt` (judul), `small.fnt` (teks kecil). Kalau tidak ada, dipakai font bawaan libGDX.
Kalau fontmu bukan pixel art, ubah `PIXEL_FONT` jadi `false` di `ui/Ui.java`.

## Ringkasan

- Wajib: 32 file. Sudah ada 6 (4 latar, player, teammate), **jadi tinggal 26 file**:
  5 karakter/objek (opponent, coach, journalist, ball, logo) + 12 panel + 5 bar + 4 tombol `_normal`.
- Opsional: kondisi hover/disabled/selected tombol, gambar khusus per tombol, font.
