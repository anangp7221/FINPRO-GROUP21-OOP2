package com.finpro.frontend.ui;

public final class UiLayout {
    private UiLayout() { }

    public record R(float x, float y, float w, float h) {
        public float right() { return x + w; }
        public float top() { return y + h; }
    }

    public record Size(float w, float h) { }

    public static R at(float x, float y, Size s) { return new R(x, y, s.w(), s.h()); }

    public static final Size LARGE = new Size(400, 80);
    public static final Size MEDIUM = new Size(340, 60);
    public static final Size SMALL = new Size(200, 60);
    public static final Size CHOICE = new Size(1200, 64);
    public static final Size TRAIN_BTN = new Size(340, 44);

    public static final String BTN_LARGE = "ui/btn_large";
    public static final String BTN_MEDIUM = "ui/btn_medium";
    public static final String BTN_SMALL = "ui/btn_small";
    public static final String BTN_CHOICE = "ui/btn_choice";

    public static final String BAR_FRAME = "ui/bar_frame";
    public static final String BAR_FILL_PASSING = "ui/bar_fill_passing";
    public static final String BAR_FILL_SHOOTING = "ui/bar_fill_shooting";
    public static final String BAR_FILL_STAMINA = "ui/bar_fill_stamina";
    public static final String BAR_FILL_ENERGY = "ui/bar_fill_energy";
    public static final float BAR_INSET = 2f;

    public static final String PANEL_BIG = "ui/panel_big";

    public static final class MenuLayout {
        private MenuLayout() { }
        public static final R LOGO = new R(320, 480, 640, 180);
        public static final R NAME_FIELD = new R(470, 340, 340, 56);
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

    public static final class CareerLayout {
        private CareerLayout() { }
        public static final R HEADER = new R(40, 625, 1200, 75);
        public static final String HEADER_IMG = "ui/panel_header";
        public static final R CARD_PLAYER = new R(40, 210, 390, 400);
        public static final R CARD_TRAIN = new R(445, 210, 390, 400);
        public static final R CARD_TACTIC = new R(850, 210, 390, 400);
        public static final String CARD_IMG = "ui/panel_card";
        public static final R INFO = new R(40, 25, 795, 170);
        public static final String INFO_IMG = "ui/panel_info";

        public static final R PLAYER_SPRITE = new R(310, 495, 100, 100);

        public static R trainButton(int i) { return at(470, 486 - i * 48, TRAIN_BTN); }
        public static final R UNDO = at(470, 232, TRAIN_BTN);
        public static R tacticButton(int i) { return at(875, 485 - i * 70, MEDIUM); }
        public static final R PLAY = at(845, 115, LARGE);
        public static final R SAVE = at(845, 35, SMALL);
        public static final R MENU = at(1045, 35, SMALL);
    }

    public static final class MatchLayout {
        private MatchLayout() { }
        public static final R SCOREBOARD = new R(340, 610, 600, 95);
        public static final String SCOREBOARD_IMG = "ui/scoreboard";
        public static final R INFO_LEFT = new R(40, 620, 280, 85);
        public static final R INFO_RIGHT = new R(960, 620, 280, 85);
        public static final String SMALL_IMG = "ui/panel_small";
        public static final R MESSAGE = new R(340, 540, 600, 55);
        public static final String MESSAGE_IMG = "ui/panel_message";
        public static final R LOG = new R(960, 230, 280, 370);
        public static final String LOG_IMG = "ui/panel_log";
        public static final R ACTIONS = new R(40, 20, 900, 210);
        public static final String ACTIONS_IMG = "ui/panel_actions";

        public static final R ENERGY_BAR = new R(300, 190, 200, 16);

        public static final R PITCH = new R(40, 235, 900, 300);

        public static final R NEXT = at(290, 45, LARGE);
        public static final R PASS = at(65, 116, SMALL);
        public static final R SHOOT = at(285, 116, SMALL);
        public static final R DRIBBLE = at(505, 116, SMALL);
        public static final R SKIP = at(65, 44, SMALL);
        public static final R UNDO = at(285, 44, SMALL);
        public static R tacticButton(int i) { return at(65 + i * 220, 116, SMALL); }
    }

    public static final class StoryLayout {
        private StoryLayout() { }
        public static final R PORTRAIT = new R(60, 380, 300, 300);
        public static final R DIALOG = new R(390, 340, 850, 340);
        public static final String DIALOG_IMG = "ui/dialog_box";
        public static final R NAMETAG = new R(410, 655, 260, 50);
        public static final String NAMETAG_IMG = "ui/nametag";
        public static R choiceButton(int i) { return at(40, 250 - i * 76, CHOICE); }
        public static final R NEXT = at(440, 150, LARGE);
    }

    public static final class ResultLayout {
        private ResultLayout() { }
        public static final R PANEL = new R(190, 60, 900, 600);
        public static final R NEXT = at(440, 90, LARGE);
    }

    public static final class EndLayout {
        private EndLayout() { }
        public static final R PANEL = new R(190, 60, 900, 600);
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