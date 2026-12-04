package com.finpro.frontend.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.Main;
import com.finpro.frontend.command.Command;
import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.command.DribbleCommand;
import com.finpro.frontend.command.PassCommand;
import com.finpro.frontend.command.ShootCommand;
import com.finpro.frontend.match.HalfTimeState;
import com.finpro.frontend.match.Match;
import com.finpro.frontend.match.PitchSim;
import com.finpro.frontend.match.Tactic;
import com.finpro.frontend.match.TurnResult;
import com.finpro.frontend.match.TurnType;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Player;
import com.finpro.frontend.model.Stat;
import com.finpro.frontend.tournament.Round;
import com.finpro.frontend.ui.Ui;
import com.finpro.frontend.ui.UiButton;
import com.finpro.frontend.ui.UiLayout;
import com.finpro.frontend.ui.UiLayout.MatchLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MatchScreen extends BaseScreen {
    private static final float TURN_SECONDS = 1.6f;
    private static final float CELEB_SECONDS = 2.6f;
    private static final Color GRASS = new Color(0.13f, 0.45f, 0.20f, 1f);
    private static final Color CHALK = new Color(1f, 1f, 1f, 0.7f);
    private static final Color HOME = new Color(0.90f, 0.30f, 0.30f, 1f); // tim lu: biru
    private static final Color AWAY = new Color(0.30f, 0.55f, 1f, 1f); // lawan: merah

    private static final Color[] CONFETTI = {
            new Color(0.98f, 0.80f, 0.25f, 1f), new Color(1f, 1f, 1f, 1f), new Color(0.95f, 0.35f, 0.45f, 1f),
            new Color(0.30f, 0.75f, 1f, 1f), new Color(0.45f, 0.90f, 0.45f, 1f), new Color(0.80f, 0.45f, 1f, 1f)};

    /** Satu keping confetti (koordinat virtual layar). */
    private static final class Particle {
        float x, y, vx, vy, life;
        Color color;
    }

    private final Match match;
    private final Career career;
    private final Round round;
    private final Random random = new Random();
    private final PitchSim pitch = new PitchSim(random);
    private final UiButton next, finish, pass, shoot, dribble, skip, undo;
    private final UiButton[] tacticButtons = new UiButton[Tactic.values().length];
    private final List<Particle> particles = new ArrayList<>();
    private final Color tint = new Color();
    private String lastText;
    private float turnTimer;
    private boolean chanceShown;
    private boolean pickingTarget;
    private boolean pitchHeld;

    // selebrasi gol
    private float celebTimer;
    private boolean celebHome;

    public MatchScreen(Main app, Match match) {
        super(app);
        this.match = match;
        this.career = match.getCareer();
        this.round = session.getTournament().roundAt(session.getLastRoundIndex());
        this.lastText = match.getMinute() == 0 ? "Peluit kick-off dibunyikan!" : "Pertandingan berlanjut.";

        // MULAI BABAK KEDUA labelnya berubah, jadi pakai skin umum (tanpa gambar khusus)
        next = add(new UiButton("LANJUT", UiLayout.BTN_LARGE, MatchLayout.NEXT, this::advance));
        finish = add(new UiButton("PELUIT AKHIR", UiLayout.BTN_LARGE, "match_finish", MatchLayout.NEXT, app::afterMatch));
        pass = add(new UiButton("UMPAN (-5)", UiLayout.BTN_SMALL, "match_pass", MatchLayout.PASS,
                () -> pickingTarget = !pickingTarget));
        shoot = add(new UiButton("TEMBAK (-10)", UiLayout.BTN_SMALL, "match_shoot", MatchLayout.SHOOT, this::shootAction));
        dribble = add(new UiButton("DRIBEL (-8)", UiLayout.BTN_SMALL, MatchLayout.DRIBBLE, this::dribbleAction));
        skip = add(new UiButton("LEPAS", UiLayout.BTN_SMALL, "match_skip", MatchLayout.SKIP, this::skipChance));
        undo = add(new UiButton("BATAL", UiLayout.BTN_SMALL, "match_undo", MatchLayout.UNDO, this::undoAction));

        Tactic[] tactics = Tactic.values();
        for (int i = 0; i < tactics.length; i++) {
            final Tactic t = tactics[i];
            tacticButtons[i] = add(new UiButton(t.getName(), UiLayout.BTN_SMALL, MatchLayout.tacticButton(i),
                    () -> match.getHome().setStrategy(t)));
        }
    }

    // ---------- aksi ----------

    /** Dipakai tombol MULAI BABAK KEDUA: maju sampai ada kejadian penting. */
    private void advance() {
        boolean wasHalf = match.getState() instanceof HalfTimeState;
        int guard = 0;
        TurnResult tr;
        do {
            tr = match.nextTurn();
            lastText = tr.text();
            guard++;
        } while (guard < 40 && !match.isAwaitingPlayer() && !match.isFinished()
                && tr.type() != TurnType.BREAK && !(match.getState() instanceof HalfTimeState)
                && !session.getStory().hasActiveScene());
        if (wasHalf) pitch.kickoff(false);   // babak kedua: lawan yang kick-off
        checkStory();
    }

    /** Satu turn otomatis. */
    private void playTurn() {
        int awayBefore = match.getAway().getGoals();
        TurnResult tr = match.nextTurn();
        lastText = tr.text();
        if (tr.type() == TurnType.OPPONENT_ATTACK) {
            pitch.opponentAttack(match.getAway().getGoals() > awayBefore);
        }
        checkStory();
    }

    private CommandResult act(Command c) {
        CommandResult r = match.playerAct(c);
        lastText = c.getName() + ": " + r.message();
        turnTimer = -1.5f;   // kasih waktu animasi sebelum turn berikutnya
        checkStory();
        return r;
    }

    private void shootAction() {
        pickingTarget = false;
        ShootCommand c = new ShootCommand(career, random, match.getShotBonus());
        if (act(c).success()) pitch.userShoot(c.scored());
    }

    private void dribbleAction() {
        pickingTarget = false;
        DribbleCommand c = new DribbleCommand(career, random, match);
        if (act(c).success()) pitch.userDribble(c.won());
    }

    /** Dipanggil saat rekan setim (indeks 1..10, bukan USER) diklik pada mode pilih target. */
    private void passTo(int target) {
        pickingTarget = false;
        PassCommand c = new PassCommand(career, random, pitch.passRisk(target));
        if (act(c).success()) pitch.userPass(target, c.succeeded());
    }

    private void skipChance() {
        pickingTarget = false;
        int before = match.getHome().getGoals();
        lastText = match.skipChance().message();
        pitch.userRelease(match.getHome().getGoals() > before);
        turnTimer = -1.5f;
        checkStory();
    }

    private void undoAction() { lastText = match.undoLast().message(); }

    private void checkStory() {
        if (session.getStory().hasActiveScene()) {
            app.showStory(app::showMatch);
        }
    }

    // ---------- selebrasi gol ----------

    private void startCelebration(boolean home) {
        celebHome = home;
        celebTimer = CELEB_SECONDS;
        UiLayout.R r = MatchLayout.PITCH;
        for (int i = 0; i < 110; i++) {
            Particle p = new Particle();
            p.x = r.x() + random.nextFloat() * r.w();
            p.y = r.top() + random.nextFloat() * 40f;
            p.vx = (random.nextFloat() - 0.5f) * 180f;
            p.vy = -(30f + random.nextFloat() * 120f);
            p.life = 1.8f + random.nextFloat() * 1.2f;
            p.color = CONFETTI[random.nextInt(CONFETTI.length)];
            particles.add(p);
        }
    }

    private void updateCelebration(float dt) {
        if (celebTimer > 0) celebTimer -= dt;
        float floor = MatchLayout.PITCH.y();
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.vy -= 260f * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0 || p.y < floor) particles.remove(i);
        }
    }

    private void drawCelebration() {
        UiLayout.R r = MatchLayout.PITCH;
        for (Particle p : particles) {
            ui.rect(p.x, p.y, 6, 4, p.color);
        }
        if (celebTimer <= 0) return;

        float t = CELEB_SECONDS - celebTimer;          // detik sejak gol
        Color team = celebHome ? HOME : AWAY;

        // kilatan warna tim di lapangan
        float flash = Math.max(0f, 1f - t / 0.6f) * 0.5f;
        if (flash > 0f) {
            tint.set(team.r, team.g, team.b, flash);
            ui.rect(r.x(), r.y(), r.w(), r.h(), tint);
        }

        // tulisan GOL! muncul membesar lalu berdenyut, memudar di akhir
        float pop = Math.min(1f, t / 0.2f);
        float scale = pop * (1f + 0.12f * MathUtils.sin(t * 10f));
        float alpha = Math.min(1f, celebTimer / 0.5f);
        BitmapFont f = ui.big;
        float sx = f.getData().scaleX, sy = f.getData().scaleY;
        f.getData().setScale(sx * 1.6f * scale, sy * 1.6f * scale);
        float cy = r.y() + r.h() / 2f + 45f * scale;
        tint.set(0f, 0f, 0f, alpha * 0.7f);
        ui.textCentered(f, "GOL!", r.x() + 3, cy - 3, r.w(), tint);
        tint.set(Ui.GOLD.r, Ui.GOLD.g, Ui.GOLD.b, alpha);
        ui.textCentered(f, "GOL!", r.x(), cy, r.w(), tint);
        f.getData().setScale(sx, sy);

        String who = celebHome ? match.getHome().getName() : match.getAway().getName();
        tint.set(1f, 1f, 1f, alpha);
        ui.textCentered(ui.font, who + " mencetak gol!", r.x(), r.y() + r.h() / 2f - 35f, r.w(), tint);
    }

    // ---------- tampilan ----------

    @Override
    protected void update(float dt) {
        pitch.update(dt);
        int goal = pitch.pollGoal();
        if (goal != 0) startCelebration(goal == 1);
        updateCelebration(dt);

        boolean awaiting = match.isAwaitingPlayer();
        boolean fin = match.isFinished();
        boolean half = match.getState() instanceof HalfTimeState;
        Player p = career.getPlayer();

        if (awaiting && !chanceShown) { chanceShown = true; pitch.startUserChance(); }
        if (!awaiting) { chanceShown = false; pickingTarget = false; }
        boolean ready = awaiting && pitch.isUserReady();

        // turun minum / peluit akhir: hentikan simulasi lapangan
        if ((half || fin) && !pitchHeld) { pitchHeld = true; pitch.hold(); }
        if (!half && !fin) pitchHeld = false;

        // klik rekan setim di lapangan untuk umpan
        if (pickingTarget && ready && Gdx.input.justTouched()) {
            int t = hoverTarget(ui.mouse());
            if (t >= 0) passTo(t);
        }

        // jalan otomatis (ditahan selama kick-off / selebrasi)
        if (!awaiting && !fin && !half && !pitch.isKickoff() && !session.getStory().hasActiveScene()) {
            turnTimer += dt;
            if (turnTimer >= TURN_SECONDS) {
                turnTimer = 0;
                playTurn();
            }
        }

        next.visible = half;
        next.setLabel("MULAI BABAK KEDUA");
        finish.visible = fin;
        pass.visible = awaiting;
        shoot.visible = awaiting;
        dribble.visible = awaiting;
        skip.visible = awaiting;
        undo.visible = awaiting;
        pass.enabled = ready && p.getEnergy() >= 5;
        shoot.enabled = ready && p.getEnergy() >= 10;
        dribble.enabled = ready && p.getEnergy() >= 8;
        skip.enabled = ready;
        undo.enabled = ready && match.canUndo();
        pass.selected = pickingTarget;
        Tactic[] tactics = Tactic.values();
        for (int i = 0; i < tactics.length; i++) {
            tacticButtons[i].visible = half;
            tacticButtons[i].selected = match.getHome().getStrategy() == tactics[i];
        }
    }

    @Override
    protected void draw() {
        drawPitch();
        drawCelebration();
        Player p = career.getPlayer();

        // papan skor
        art.image(ui, MatchLayout.SCOREBOARD_IMG, MatchLayout.SCOREBOARD);
        String score = match.getHome().getName() + "  " + match.getHome().getGoals() + " - "
                + match.getAway().getGoals() + "  " + match.getAway().getName();
        ui.textCentered(ui.font, score, 340, 685, 600, Color.WHITE);
        ui.textCentered(ui.font, match.getMinute() + "'  |  " + match.getState().getName(), 340, 640, 600, Ui.GOLD);

        art.image(ui, MatchLayout.SMALL_IMG, MatchLayout.INFO_LEFT);
        ui.text(ui.small, round.getName(), 55, 695, Color.WHITE);
        ui.text(ui.small, round.getVenueLabel() + " vs " + match.getAway().getName(), 55, 668, Ui.GRAY);
        ui.text(ui.small, "Taktik: " + match.getHome().getStrategy().getName(), 55, 641, Ui.GRAY);

        art.image(ui, MatchLayout.SMALL_IMG, MatchLayout.INFO_RIGHT);
        if (round.legs() == 1) {
            ui.text(ui.font, "FINAL", 980, 690, Ui.GOLD);
            ui.text(ui.small, "Satu pertandingan penentu", 980, 660, Ui.GRAY);
        } else if (round.leg() == 1) {
            ui.text(ui.font, "LEG PERTAMA", 980, 690, Ui.GOLD);
            ui.text(ui.small, "Agregat dihitung di leg 2", 980, 660, Ui.GRAY);
        } else {
            ui.text(ui.font, "AGREGAT", 980, 690, Ui.GOLD);
            ui.text(ui.font, (career.getTieFor() + match.getHome().getGoals()) + " - "
                    + (career.getTieAgainst() + match.getAway().getGoals()), 980, 660, Color.WHITE);
        }

        // pesan terakhir
        art.image(ui, MatchLayout.MESSAGE_IMG, MatchLayout.MESSAGE);
        ui.textWrapped(ui.small, lastText, 355, 583, 570, Color.WHITE);

        // log kejadian
        art.image(ui, MatchLayout.LOG_IMG, MatchLayout.LOG);
        ui.text(ui.small, "KEJADIAN", 975, 590, Ui.GRAY);
        List<String> log = session.getManager().getEventLog().last(12);
        float y = 565;
        // gambar dari yang terbaru supaya kejadian terakhir selalu terlihat, lalu susun ke bawah
        ArrayList<String> shown = new ArrayList<>();
        float used = 0;
        for (int i = log.size() - 1; i >= 0; i--) {
            float h = ui.measureWrapped(ui.small, log.get(i), 250) + 12;
            if (used + h > 325) break;
            shown.add(0, log.get(i));
            used += h;
        }
        for (String line : shown) {
            float h = ui.textWrapped(ui.small, line, 975, y, 250, Color.WHITE);
            y -= h + 12;
        }

        // panel aksi
        art.image(ui, MatchLayout.ACTIONS_IMG, MatchLayout.ACTIONS);
        boolean half = match.getState() instanceof HalfTimeState;
        ui.text(ui.font, half ? "TURUN MINUM - ganti taktik bila perlu" : "ENERGI " + p.getEnergy() + "/" + Player.MAX_ENERGY,
                60, 222, half ? Ui.GOLD : Color.WHITE);
        if (!half) {
            art.bar(ui, UiLayout.BAR_FRAME, UiLayout.BAR_FILL_ENERGY, MatchLayout.ENERGY_BAR.x(), MatchLayout.ENERGY_BAR.y(),
                    MatchLayout.ENERGY_BAR.w(), MatchLayout.ENERGY_BAR.h(), p.getEnergy() / (float) Player.MAX_ENERGY);
        }
        if (match.isAwaitingPlayer()) {
            ui.text(ui.font, "PELUANG! Pilih aksimu.", 660, 222, Ui.GOLD);
        }
        if (pickingTarget) {
            ui.text(ui.small, "Klik rekan setim di lapangan", 660, 195, Ui.GRAY);
        }
    }

    // ---------- lapangan ----------

    private float px(float x) { return MatchLayout.PITCH.x() + x / PitchSim.W * MatchLayout.PITCH.w(); }

    private float py(float y) { return MatchLayout.PITCH.y() + y / PitchSim.H * MatchLayout.PITCH.h(); }

    /** Indeks rekan setim (bukan kiper, bukan AMF kita) di bawah mouse, atau -1. */
    private int hoverTarget(Vector2 m) {
        for (int i = 1; i < 11; i++) {
            if (i == PitchSim.USER) continue;
            Vector2 p = pitch.getPos(i);
            if (Math.hypot(m.x - px(p.x), m.y - py(p.y)) < 16) return i;
        }
        return -1;
    }

    private void drawPitch() {
        art.background(ui, "bg_match");
        UiLayout.R r = MatchLayout.PITCH;
        ui.rect(r.x(), r.y(), r.w(), r.h(), GRASS);
        ui.outline(r.x(), r.y(), r.w(), r.h(), CHALK, 2);
        ui.rect(r.x() + r.w() / 2 - 1, r.y(), 2, r.h(), CHALK);
        ui.ring(r.x() + r.w() / 2, r.y() + r.h() / 2, 40, CHALK);
        float bw = r.w() * 16.5f / 105f, bh = r.h() * 40.3f / 68f;
        ui.outline(r.x(), r.y() + (r.h() - bh) / 2, bw, bh, CHALK, 2);
        ui.outline(r.right() - bw, r.y() + (r.h() - bh) / 2, bw, bh, CHALK, 2);

        boolean pick = pickingTarget && pitch.isUserReady();
        int hover = pick ? hoverTarget(new Vector2(ui.mouse())) : -1;

        for (int i = 0; i < 22; i++) {
            Vector2 p = pitch.getPos(i);
            boolean user = i == PitchSim.USER;
            Color c = user ? Ui.GOLD : pitch.isHome(i) ? HOME : AWAY;
            ui.dot(px(p.x), py(p.y), user ? 9 : 7, c);
            ui.dot(px(p.x), py(p.y), user ? 9 : 7, c);
            if (user) {
                ui.ring(px(p.x), py(p.y), 13, Color.WHITE);
            } else if (pick && i < 11 && i != 0) {
                ui.ring(px(p.x), py(p.y), 13, i == hover ? Color.WHITE : Ui.GREEN);
            }
        }
        if (hover >= 0) {
            Vector2 u = pitch.getPos(PitchSim.USER), t = pitch.getPos(hover);
            ui.line(px(u.x), py(u.y), px(t.x), py(t.y), 2, Color.WHITE);
            int ok = Math.min(PassCommand.MAX_CHANCE, Math.max(0,
                    career.getPlayer().getStat(Stat.PASSING) + PassCommand.EASE - pitch.passRisk(hover)));
            ui.textCentered(ui.small, ok + "%", px(t.x) - 30, py(t.y) + 32, 60, Ui.GOLD);
        }
        Vector2 b = pitch.getBall();
        ui.dot(px(b.x), py(b.y), 5, Color.BLACK);
        ui.dot(px(b.x), py(b.y), 3.5f, Color.WHITE);
    }
}