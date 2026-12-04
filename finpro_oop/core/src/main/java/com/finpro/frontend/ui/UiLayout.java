package com.finpro.frontend.ui;

/**
 * SEMUA posisi, ukuran, dan nama file gambar UI ada di sini.
 * Koordinat virtual 1280x720, titik (0,0) di KIRI BAWAH (y naik ke atas).
 * Selesai menggambar dan ukurannya beda? Ubah angkanya di sini saja, layar lain tidak perlu disentuh.
 *
 * Nama gambar = path di assets/images/ tanpa ".png". Contoh "ui/panel_header" -> assets/images/ui/panel_header.png
 */
public final class UiLayout {
    private UiLayout() { }

    /** Persegi panjang: x,y = pojok kiri bawah. */
    public record R(float x, float y, float w, float h) {
        public float right() { return x + w; }
        public float top() { return y + h; }
    }

    public record Size(float w, float h) { }

    public static R at(float x, float y, Size s) { return new R(x, y, s.w(), s.h()); }

    // ---------- ukuran standar tombol (gambar tombol digambar persis segini) ----------
    public static final Size LARGE = new Size(400, 80);
    public static final Size MEDIUM = new Size(340, 60);
    public static final Size SMALL = new Size(200, 60);
    public static final Size CHOICE = new Size(1200, 64);

    // ---------- nama skin tombol (tiap skin: _normal wajib; _hover, _disabled, _selected opsional) ----------
    public static final String BTN_LARGE = "ui/btn_large";
    public static final String BTN_MEDIUM = "ui/btn_medium";
    public static final String BTN_SMALL = "ui/btn_small";
    public static final String BTN_CHOICE = "ui/btn_choice";

    // ---------- bar (stat / energi) ----------
    public static final String BAR_FRAME = "ui/bar_frame";
    public static final String BAR_FILL_PASSING = "ui/bar_fill_passing";
    public static final String BAR_FILL_SHOOTING = "ui/bar_fill_shooting";
    public static final String BAR_FILL_STAMINA = "ui/bar_fill_stamina";
    public static final String BAR_FILL_ENERGY = "ui/bar_fill_energy";
    /** Jarak (px) isi bar dari tepi frame bar. */
    public static final float BAR_INSET = 2f;

    // ---------- gambar yang dipakai beberapa layar ----------
    public static final String PANEL_BIG = "ui/panel_big";

    // =====================================================================
    public static final class MenuLayout {
        private MenuLayout() { }
        public static final R LOGO = new R(320, 480, 640, 180);           // images/logo.png
        public static final R NAME_FIELD = new R(470, 340, 340, 56);      // ui/input_name
        public static final String NAME_FIELD_IMG = "ui/input_name";
        public static final float NAME_LABEL_X = 470, NAME_LABEL_Y = 425;
        public static final float NAME_TEXT_X = 485, NAME_TEXT_Y = 378;
        public static final R BTN_NEW = at(470, 240, MEDIUM);
        public static final R BTN_CONTINUE = at(470, 165, MEDIUM);
        public static final R BTN_QUIT = at(470, 90, MEDIUM);
        public static final R BTN_ACCOUNT = at(40, 640, SMALL);
        public static final R BTN_BOARD = at(1040, 640, SMALL);
        public static final float ACCOUNT_TEXT_X = 260, ACCOUNT_TEXT_Y = 680;
    }

    // =====================================================================
    public static final class CareerLayout {
        private CareerLayout() { }
        public static final R HEADER = new R(40, 620, 1200, 80);          // ui/panel_header
        public static final String HEADER_IMG = "ui/panel_header";
        public static final R CARD_PLAYER = new R(40, 250, 390, 350);     // ui/panel_card
        public static final R CARD_TRAIN = new R(445, 250, 390, 350);
        public static final R CARD_TACTIC = new R(850, 250, 390, 350);
        public static final String CARD_IMG = "ui/panel_card";
        public static final R INFO = new R(40, 30, 780, 200);             // ui/panel_info
        public static final String INFO_IMG = "ui/panel_info";

        public static final R PLAYER_SPRITE = new R(310, 470, 110, 110);  // images/player.png

        public static R trainButton(int i) { return at(470, 458 - i * 66, MEDIUM); }
        public static final R UNDO = at(470, 258, MEDIUM);
        public static R tacticButton(int i) { return at(875, 500 - i * 70, MEDIUM); }
        public static final R PLAY = at(840, 130, LARGE);
        public static final R SAVE = at(840, 40, SMALL);
        public static final R MENU = at(1040, 40, SMALL);
    }

    // =====================================================================
    public static final class MatchLayout {
        private MatchLayout() { }
        public static final R SCOREBOARD = new R(340, 610, 600, 95);      // ui/scoreboard
        public static final String SCOREBOARD_IMG = "ui/scoreboard";
        public static final R INFO_LEFT = new R(40, 620, 280, 85);        // ui/panel_small
        public static final R INFO_RIGHT = new R(960, 620, 280, 85);
        public static final String SMALL_IMG = "ui/panel_small";
        public static final R MESSAGE = new R(340, 540, 600, 55);         // ui/panel_message
        public static final String MESSAGE_IMG = "ui/panel_message";
        public static final R LOG = new R(960, 230, 280, 370);            // ui/panel_log
        public static final String LOG_IMG = "ui/panel_log";
        public static final R ACTIONS = new R(40, 20, 900, 210);          // ui/panel_actions
        public static final String ACTIONS_IMG = "ui/panel_actions";

        public static final R ENERGY_BAR = new R(330, 205, 200, 16);

        /** Area lapangan: 105x68 m diregangkan ke kotak ini. */
        public static final R PITCH = new R(40, 235, 900, 300);

        public static final R NEXT = at(290, 45, LARGE);
        public static final R PASS = at(60, 130, SMALL);
        public static final R SHOOT = at(280, 130, SMALL);
        public static final R DRIBBLE = at(500, 130, SMALL);
        public static final R SKIP = at(60, 55, SMALL);
        public static final R UNDO = at(280, 55, SMALL);
        public static R tacticButton(int i) { return at(60 + i * 220, 130, SMALL); }
    }

    // =====================================================================
    public static final class StoryLayout {
        private StoryLayout() { }
        public static final R PORTRAIT = new R(60, 380, 300, 300);        // coach/journalist/teammate/player.png
        public static final R DIALOG = new R(390, 340, 850, 340);         // ui/dialog_box
        public static final String DIALOG_IMG = "ui/dialog_box";
        public static final R NAMETAG = new R(410, 655, 260, 50);         // ui/nametag
        public static final String NAMETAG_IMG = "ui/nametag";
        public static R choiceButton(int i) { return at(40, 250 - i * 76, CHOICE); }
        public static final R NEXT = at(440, 150, LARGE);
    }

    // =====================================================================
    public static final class ResultLayout {
        private ResultLayout() { }
        public static final R PANEL = new R(190, 60, 900, 600);           // ui/panel_big
        public static final R NEXT = at(440, 90, LARGE);
    }

    // =====================================================================
    public static final class EndLayout {
        private EndLayout() { }
        public static final R PANEL = new R(190, 60, 900, 600);           // ui/panel_big
        public static final R AGAIN = at(260, 90, MEDIUM);
        public static final R MENU = at(680, 90, MEDIUM);
    }

    public static final class LoginLayout {
        private LoginLayout() { }
        public static final R USER_FIELD = new R(470, 450, 340, 56);
        public static final R PASS_FIELD = new R(470, 340, 340, 56);
        public static final R BTN_LOGIN = at(470, 250, MEDIUM);
        public static final R BTN_REGISTER = at(470, 175, MEDIUM);
        public static final R BTN_SKIP = at(470, 100, MEDIUM);
    }

    public static final class LeaderboardLayout {
        private LeaderboardLayout() { }
        public static final R PANEL = new R(190, 60, 900, 600);
        public static final R BACK = at(440, 90, LARGE);
        public static final float TITLE_Y = 635;
        public static final float HEADER_Y = 570;
        public static final float ROW_Y = 535;
        public static final float ROW_GAP = 32;
        public static final float COL_RANK = 230, COL_PLAYER = 280, COL_USER = 540, COL_GOAL = 800, COL_ASSIST = 900;
    }
}