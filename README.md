# ![LOGO](finpro_oop/assets/images/logo.png)
# GROUP 21 - OBJECT-ORIENTED PROGRAMMING FINAL PROJECT 
Link GDD: https://docs.google.com/document/d/1dVFCfzCZf9sN-JUIr9bcpiRkWyh5wIY_oC-updXGbVw/edit?usp=sharing

# JAGOAN SEPAK BOLA

## Konsep
Game sepak bola dengan konsep RPG di mana *player* tak hanya akan bermain simulasi sepak bola namun juga dihadapkan dengan pemilihan cerita, *upgrade* kemampuan, dan pemilihan aksi bermain.

## Genre
Sport, RPG

## Selling Point
Kebanyakan game olahraga berputar di mekanisme simulasi bermainnya olahraga tersebut. **Jagoan Sepak Bola** tak hanya mengimplementasikan hal tersebut, namun juga menggabungkannya dengan sistem pilihan cerita dan *player upgrade* ala-ala RPG.

## Loop Inti

```mermaid
flowchart TD
    Start([Start]) --> Interview[PRE-GAME INTERVIEW]
    Interview --> Training[PRE-GAME TRAINING]
    Training --> TrainCheck{TRAIN?}
    TrainCheck -- YES --> Stats[INCREASE STATS]
    TrainCheck -- NO --> Match[MATCH]
    Stats --> Match
    Match --> FinalCheck{FINAL?}
    FinalCheck -- YES --> GameOver([GAME OVER])
    FinalCheck -- NO --> LegCheck{2ND LEG?}
    LegCheck -- NO --> Interview
    LegCheck -- YES --> LoseCheck{LOSE?}
    LoseCheck -- NO --> Interview
    LoseCheck -- YES --> GameOver
```

---

## Objektif dan Progres
*Player* memulai game dengan posisi yang berada di perempat final Liga Champions. Berikut merupakan objektif untuk *player*:
* Memilih pilihan dialog yang berpengaruh terhadap *stats player*.
* Memilih kombinasi aksi dan taktik lapangan saat *match* agar tim dapat mencetak gol dan memenangkan pertandingan.
* Melatih *player* setiap *pre-game training* untuk menaikkan *stats player* di antara bidang *shooting*, *passing*, *stamina*, dan *defending* yang tergantung dari pilihan *player*.

Berkaitan dengan fakta bahwa game ini menyerap elemen RPG, game ini memiliki progres cerita dan juga *stats player* yang berkelanjutan sepanjang kemenangan *player* sampai final.

---

## Sistematika Game

| Nama | Deskripsi | Segmen Pendalaman |
| :--- | :--- | :--- |
| **Turn-Based Match & Tactical System** | Mengatur simulasi pertandingan babak pertama dan kedua berbasis giliran, di mana pemain mengeksekusi aksi taktis serta mengelola stamina dan energi secara langsung di lapangan. | [Link](#turn-based-match--tactical-system) |
| **Player Progression & Training System** | Mengelola atribut pemain serta mekanik latihan di luar pertandingan untuk meningkatkan performa karakter. | [Link](#player-progression--training-system) |
| **Interactive Narrative & Choice System** | Sistem cerita bercabang dengan dialog karakter di mana setiap pilihan pemain memengaruhi alur dan kondisi karier. | [Link](#interactive-narrative--choice-system) |
| **Tournament & Penalty Shootout System** | Mengatur struktur progresi turnamen antar ronde, penentuan hasil seri, hingga mekanik adu penalti sebagai penentu kemenangan. | [Link](#tournament--penalty-shootout-system) |

---

## Interaktivitas
* **Aktivitas Utama:** Pemain bergantian menjalani fase persiapan karier, seperti latihan, menanggapi dialog cerita, dan mengatur strategi, lalu masuk ke simulasi pertandingan untuk memilih aksi taktis di lapangan.
* **Keputusan Jangka Pendek:** Mengatur tempo permainan di tiap giliran pertandingan, menjaga keseimbangan stamina dan energi, serta memilih kapan harus mengoper, menggiring bola, atau menembak ke gawang.
* **Perencanaan Jangka Panjang:** Menentukan fokus latihan untuk menaikkan statistik pemain, menyesuaikan taktik menghadapi lawan yang lebih kuat di tiap babak turnamen, serta memilih opsi dialog yang mendukung perkembangan karier.
* **Keterikatan Emosional:** Rasa tegang dan puas saat membangun karier pemain dari awal hingga babak final, terutama ketika harus menghadapi momen krusial seperti skor imbang atau adu penalti yang menentukan nasib di turnamen.
* **Mekanik Pertandingan & Progresi:** Pemain bebas mengatur jadwal latihan dan merespons interaksi karakter di luar lapangan sebelum memulai pertandingan. Jalannya laga berfokus pada pengambilan keputusan taktis berbasis giliran yang dipengaruhi oleh statistik pemain dan strategi tim, bukan kontrol gerak fisik secara langsung.

---

## Segmen Pendalaman Sistem

### Turn-Based Match & Tactical System
1. **State Machine Babak:** Pertandingan dibagi ke dalam fase terstruktur menggunakan *State Pattern* (`FirstHalfState`, `HalfTimeState`, `SecondHalfState`, `FullTimeState`, `PlayingState`) yang dikendalikan oleh `Match` dan disimulasikan melalui `PitchSim`.
2. **Eksekusi Aksi (Command Pattern):** Aksi pemain di lapangan dienkapsulasi menjadi perintah modular (`ShootCommand`, `PassCommand`, `DribbleCommand`) dengan riwayat eksekusi (`CommandHistory`) yang mengonsumsi stamina.
3. **Strategi & Lawan:** Menggunakan `Tactic`, `MatchStrategy`, dan `ScaledStrategy` untuk menyesuaikan tingkat kesulitan serta gaya bermain tim lawan.

### Player Progression & Training System
1. **Atribut Karakter:** `Player` memiliki statistik yang divisualisasikan pada UI melalui bar indikator (`Energy`, `Passing`, `Shooting`, `Stamina`).
2. **Mekanik Latihan:** Pemain dapat mengeksekusi `TrainCommand` pada fase karier untuk meningkatkan statistik dasar sebelum menghadapi pertandingan berikutnya.

### Interactive Narrative & Choice System
1. **Alur Adegan & Dialog:** `StoryManager` dan `StoryBook` mengatur transisi adegan yang menampilkan interaksi dengan karakter pendukung (`Speaker`: `Coach`, `Journalist`, `Teammate`).
2. **Konsekuensi Pilihan:** Opsi dialog dieksekusi melalui `StoryChoiceCommand`, memberikan dampak langsung terhadap progres cerita maupun kondisi pemain.

### Tournament & Penalty Shootout System
1. **Struktur Kompetisi:** `Tournament` mengatur tahapan gugur melawan berbagai tim.
2. **Resolusi Hasil Seri:** Jika skor imbang di akhir waktu normal, sistem memicu mekanik *Penalty Shootout* untuk menentukan pemenang yang melaju ke ronde selanjutnya.
