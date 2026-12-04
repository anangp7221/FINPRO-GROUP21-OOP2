package com.finpro.frontend.match;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayDeque;
import java.util.Random;

/** Simulasi visual lapangan 11 vs 11. Murni tampilan: hasil aksi tetap ditentukan Match/Command. */
public class PitchSim {
    public static final float W = 105f, H = 68f;
    public static final int USER = 8;   // AMF milik pemain (home 0..10, away 11..21)
    private static final float RUN = 8f, PRESS = 9f, CARRY = 3.5f, USER_RUN = 7f, BALL = 30f;
    private static final float KICKOFF_RUN = 24f, KICKOFF_PAUSE = 1.6f;
    /** Lama selebrasi gol (detik) sebelum semua balik ke posisi kick-off. */
    private static final float CELEBRATE = 1.8f;
    /** 4-2-3-1, home menyerang ke kanan. Away dicerminkan. Indeks 8 = AMF pemain. */
    private static final float[][] FORM = {
            {.05f, .5f}, {.25f, .15f}, {.22f, .38f}, {.22f, .62f}, {.25f, .85f},
            {.40f, .35f}, {.40f, .65f}, {.62f, .2f}, {.68f, .5f}, {.62f, .8f}, {.80f, .5f}};

    private enum Mode { PLAY, ROUTE, USER_HOLD, KICKOFF, HOLD }

    private final Random random;
    private final Vector2[] pos = new Vector2[22];
    private final Vector2 ball = new Vector2();
    private final Vector2 tmp = new Vector2();
    private final ArrayDeque<Vector2> route = new ArrayDeque<>();
    private final int[] pressers = {-1, -1};
    private Mode mode = Mode.PLAY, after = Mode.PLAY;
    private int holder = 10, pendingHolder = -1;
    private float holdTimer = 1f, time, kickTimer;
    private boolean nextKickHome;
    private Vector2 userGoal;

    // selebrasi gol
    private float celebrateTimer, celebX, celebY;
    private boolean celebrateHome;
    private int goalEvent;   // 0 = tidak ada, 1 = tim kita cetak gol, 2 = lawan cetak gol

    public PitchSim(Random random) {
        this.random = random;
        for (int i = 0; i < 22; i++) pos[i] = new Vector2();
        beginKickoff(true, true, false);   // awal match: tim kita kick-off
    }

    // ---------- untuk renderer ----------
    public Vector2 getPos(int i) { return pos[i]; }
    public Vector2 getBall() { return ball; }
    public boolean isHome(int i) { return i < 11; }
    public boolean isUserReady() { return mode == Mode.USER_HOLD; }
    /** true selama bola di titik tengah / selebrasi menunggu kick-off (MatchScreen menahan turn berikutnya). */
    public boolean isKickoff() { return mode == Mode.KICKOFF; }

    /** Ambil kejadian gol (sekali saja): 0 = tidak ada, 1 = tim kita cetak gol, 2 = lawan cetak gol. */
    public int pollGoal() {
        int g = goalEvent;
        goalEvent = 0;
        return g;
    }

    /** Risiko umpan ke teman (0..15): makin dekat lawan ke jalur umpan, makin besar. */
    public int passRisk(int target) {
        float min = 99f;
        for (int i = 11; i < 22; i++) {
            if (i == pressers[0] || i == pressers[1]) continue;   // yang nempel di AMF jangan dihitung
            min = Math.min(min, Intersector.distanceSegmentPoint(pos[USER], pos[target], pos[i]));
        }
        return (int) MathUtils.clamp((6f - min) * 2.5f, 0f, 15f);
    }

    // ---------- hook dari MatchScreen ----------
    /** Mulai kick-off (dipakai saat babak kedua dimulai). */
    public void kickoff(boolean homeKicks) { beginKickoff(homeKicks, false, false); }

    /** Hentikan permainan (turun minum / peluit akhir): bola ke tengah, semua balik ke posisi awal dan diam. */
    public void hold() {
        mode = Mode.HOLD;
        route.clear();
        pendingHolder = -1;
        userGoal = null;
        holder = 10;
        celebrateTimer = 0;
    }

    public void startUserChance() {
        holder = USER;
        pendingHolder = -1;
        Vector2 p = pos[USER];
        // AMF lari ke zona serang sambil menerima bola
        userGoal = new Vector2(MathUtils.clamp(p.x + 6f, 60f, 82f), MathUtils.clamp(p.y, 18f, 50f));
        go(Mode.USER_HOLD, -1, pos[USER]);   // referensi live ke AMF
    }

    public void userPass(int t, boolean ok) {
        Vector2 mid = pos[USER].cpy().lerp(pos[t], 0.5f);
        // sukses: bola ke teman lalu balik (wall pass). gagal: bola lepas setengah jalan lalu balik
        go(Mode.USER_HOLD, -1, ok ? pos[t] : mid, pos[USER]);
    }

    public void userDribble(boolean ok) {
        if (ok) {
            userGoal = new Vector2(Math.min(pos[USER].x + 8f, W - 6f), pos[USER].y + (H / 2 - pos[USER].y) * 0.2f);
        } else {
            userGoal = null;
            int o = nearestOutfield(USER, 11, 22);
            go(Mode.PLAY, o, pos[o]);
        }
    }

    public void userShoot(boolean goal) {
        userGoal = null;
        float off = goal ? 0.5f + random.nextFloat() * 2.5f : 4f + random.nextFloat() * 6f;
        if (random.nextBoolean()) off = -off;
        if (goal) {
            nextKickHome = false;   // lawan yang kick-off
            go(Mode.KICKOFF, -1, new Vector2(W, H / 2 + off));
        } else {
            go(Mode.PLAY, 11, new Vector2(W, H / 2 + off), pos[11]);   // kiper away menangkap
        }
    }

    /** Bola dilepas ke rekan setim. goal = true kalau rekan setim akhirnya mencetak gol. */
    public void userRelease(boolean goal) {
        userGoal = null;
        int t = nearestOutfield(USER, 0, 11);
        if (goal) {
            float off = (random.nextBoolean() ? 1f : -1f) * (0.5f + random.nextFloat() * 2.5f);
            nextKickHome = false;
            go(Mode.KICKOFF, -1, pos[t], new Vector2(W, H / 2 + off));
        } else {
            go(Mode.PLAY, t, pos[t]);
        }
    }

    public void opponentAttack(boolean goal) {
        userGoal = null;
        holder = 21;                 // striker away membawa bola
        float off = goal ? 0.5f + random.nextFloat() * 2.5f : 4f + random.nextFloat() * 6f;
        if (random.nextBoolean()) off = -off;
        if (goal) {
            nextKickHome = true;     // tim kita yang kick-off
            go(Mode.KICKOFF, -1, pos[21], new Vector2(0, H / 2 + off));
        } else {
            go(Mode.PLAY, 0, pos[21], new Vector2(0, H / 2 + off), pos[0]);   // kiper home menangkap
        }
    }

    // ---------- update ----------
    public void update(float dt) {
        time += dt;
        if (celebrateTimer > 0) celebrateTimer -= dt;
        findPressers();
        moveDots(dt);
        switch (mode) {
            case USER_HOLD -> ball.set(pos[USER]);
            case ROUTE -> { if (fly(dt)) arrive(); }
            case HOLD -> ball.set(W / 2, H / 2);
            case KICKOFF -> {
                if (celebrateTimer > 0) ball.set(celebX, celebY);   // bola nyangkut di gawang
                else ball.set(W / 2, H / 2);
                kickTimer -= dt;
                if (kickTimer <= 0) {
                    mode = Mode.PLAY;
                    holdTimer = 0.5f;
                }
            }
            case PLAY -> {
                ball.set(pos[holder]);
                holdTimer -= dt;
                if (holdTimer <= 0) autoPass();
            }
        }
    }

    private void beginKickoff(boolean homeKicks, boolean snap, boolean celebrate) {
        mode = Mode.KICKOFF;
        kickTimer = snap ? 0.8f : celebrate ? CELEBRATE + KICKOFF_PAUSE : KICKOFF_PAUSE;
        holder = homeKicks ? 10 : 21;
        pendingHolder = -1;
        userGoal = null;
        route.clear();
        celebrateTimer = celebrate ? CELEBRATE : 0f;
        if (!celebrate) ball.set(W / 2, H / 2);
        if (snap) {
            for (int i = 0; i < 22; i++) pos[i].set(kickoffPos(i));
        }
    }

    /** Posisi kick-off: formasi di setengah lapangan sendiri, penendang di titik tengah. */
    private Vector2 kickoffPos(int i) {
        boolean home = i < 11;
        float[] f = FORM[i % 11];
        float x = (home ? f[0] : 1f - f[0]) * W;
        float y = f[1] * H;
        if (i == holder) return tmp.set(W / 2 + (home ? -0.8f : 0.8f), H / 2);
        x = home ? Math.min(x, W / 2 - 3f) : Math.max(x, W / 2 + 3f);
        return tmp.set(x, y);
    }

    /** Dua pemain tim yang sedang bertahan yang paling dekat bola akan menekan. */
    private void findPressers() {
        int lo = holder < 11 ? 11 : 0;
        int a = -1, b = -1;
        float da = Float.MAX_VALUE, db = Float.MAX_VALUE;
        for (int i = lo + 1; i < lo + 11; i++) {
            float d = pos[i].dst2(ball);
            if (d < da) { b = a; db = da; a = i; da = d; }
            else if (d < db) { b = i; db = d; }
        }
        pressers[0] = a;
        pressers[1] = b;
    }

    private void moveDots(float dt) {
        for (int i = 0; i < 22; i++) {
            if (mode == Mode.KICKOFF || mode == Mode.HOLD) {
                if (mode == Mode.KICKOFF && celebrateTimer > 0 && (i < 11) == celebrateHome && i % 11 != 0) {
                    // tim yang mencetak gol berlari menyerbu gawang buat selebrasi
                    float ang = i * 1.7f;
                    float tx = celebX + (celebrateHome ? -9f : 9f) + MathUtils.cos(ang) * 4f;
                    float ty = MathUtils.clamp(celebY + MathUtils.sin(ang) * 8f, 4f, H - 4f);
                    step(pos[i], tmp.set(tx, ty), 20f * dt);
                } else {
                    step(pos[i], kickoffPos(i), KICKOFF_RUN * dt);   // semua balik ke posisi awal
                }
                continue;
            }
            if (i == USER && userGoal != null) {
                step(pos[i], userGoal, USER_RUN * dt);
                continue;
            }
            if (i == pressers[0] || i == pressers[1]) {
                step(pos[i], pressTarget(i == pressers[0] ? 0 : 1), PRESS * dt);
                continue;
            }
            if (i == holder && mode == Mode.PLAY && i % 11 != 0) {
                float dir = i < 11 ? 1f : -1f;
                tmp.set(MathUtils.clamp(pos[i].x + dir * 6f, 3f, W - 3f), pos[i].y + (H / 2 - pos[i].y) * 0.2f);
                step(pos[i], tmp, CARRY * dt);
                continue;
            }
            step(pos[i], target(i), RUN * dt);
        }
    }

    private Vector2 pressTarget(int k) {
        tmp.set(ball);
        if (mode == Mode.USER_HOLD) tmp.add(4.5f, k == 0 ? 3.5f : -3.5f);   // menghadang di depan AMF
        else tmp.add(0f, k == 0 ? 2.5f : -2.5f);
        return tmp;
    }

    /** Posisi ideal pemain i: formasi + geser ke arah bola + naik/turun sesuai penguasaan bola. */
    private Vector2 target(int i) {
        boolean home = i < 11;
        boolean gk = i % 11 == 0;
        float[] f = FORM[i % 11];
        float x = (home ? f[0] : 1f - f[0]) * W;
        float y = f[1] * H;
        float dir = home ? 1f : -1f;
        boolean mine = home == (holder < 11);
        float calm = mode == Mode.USER_HOLD ? 0.3f : 1f;

        if (gk) {
            x += (ball.x - W / 2) * 0.08f;
        } else {
            x += dir * (mine ? 14f : -3f);                      // tim yang menyerang naik lebih jauh
            x += (ball.x - W / 2) * (i == USER ? 0.1f : 0.3f);
            y += (ball.y - y) * 0.15f;
        }
        x += MathUtils.sin(time * 0.9f + i) * 2.5f * calm;
        y += MathUtils.cos(time * 0.7f + i * 2f) * 3f * calm;
        if (i == USER) x = Math.max(x, W * 0.58f);

        // AMF lu pegang bola: winger dan striker lari ke depan bola jadi opsi umpan
        if (mode == Mode.USER_HOLD && home && (i == 7 || i == 9 || i == 10)) {
            x = Math.max(x, ball.x + (i == 10 ? 16f : 10f));
        }
        return tmp.set(MathUtils.clamp(x, 2f, W - 3f), MathUtils.clamp(y, 2f, H - 2f));
    }

    private void autoPass() {
        int base = holder < 11 ? 0 : 11;
        float dir = base == 0 ? 1f : -1f;
        if (random.nextInt(100) < 12) {
            int t = (base == 0 ? 11 : 0) + 1 + random.nextInt(10);   // umpan terpotong -> penguasaan pindah
            go(Mode.PLAY, t, pos[t]);
            return;
        }
        int best = -1;
        for (int k = 0; k < 10; k++) {
            int t = base + random.nextInt(11);
            if (t == holder) continue;
            float d = pos[t].dst(pos[holder]);
            if (d > 34f || d < 6f) continue;
            boolean backward = (pos[t].x - pos[holder].x) * dir < -4f;
            if (backward && random.nextInt(100) < 70) continue;      // lebih suka umpan ke depan
            best = t;
            break;
        }
        if (best < 0) { holdTimer = 0.4f; return; }
        go(Mode.PLAY, best, pos[best]);
    }

    private void go(Mode end, int newHolder, Vector2... points) {
        route.clear();
        for (Vector2 p : points) route.add(p);
        pendingHolder = newHolder;
        after = end;
        mode = Mode.ROUTE;
    }

    private boolean fly(float dt) {
        Vector2 to = route.peek();
        if (to == null) return true;
        step(ball, to, BALL * dt);
        if (ball.dst(to) < 0.1f) route.poll();
        return route.isEmpty();
    }

    private void arrive() {
        if (after == Mode.KICKOFF) {          // bola masuk gawang -> gol + selebrasi + kick-off
            celebrateHome = !nextKickHome;    // yang kick-off adalah tim yang kebobolan
            celebX = ball.x;
            celebY = ball.y;
            goalEvent = celebrateHome ? 1 : 2;
            beginKickoff(nextKickHome, false, true);
            return;
        }
        mode = after;
        if (mode == Mode.PLAY) userGoal = null;
        if (pendingHolder >= 0) {
            holder = pendingHolder;
            pendingHolder = -1;
            holdTimer = 0.6f + random.nextFloat() * 0.8f;
        }
    }

    private static void step(Vector2 p, Vector2 to, float d) {
        float dist = p.dst(to);
        if (dist <= d) p.set(to);
        else p.add((to.x - p.x) / dist * d, (to.y - p.y) / dist * d);
    }

    /** Pemain terdekat dari 'from' di indeks lo..hi-1, kiper dan 'from' dilewati. */
    private int nearestOutfield(int from, int lo, int hi) {
        int best = -1;
        float bd = Float.MAX_VALUE;
        for (int i = lo; i < hi; i++) {
            if (i == from || i % 11 == 0) continue;
            float d = pos[i].dst2(pos[from]);
            if (d < bd) { bd = d; best = i; }
        }
        return best;
    }
}