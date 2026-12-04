package com.finpro.frontend.app;

import com.finpro.frontend.command.CommandHistory;
import com.finpro.frontend.command.CommandResult;
import com.finpro.frontend.command.TrainCommand;
import com.finpro.frontend.engine.GameManager;
import com.finpro.frontend.event.EventBus;
import com.finpro.frontend.match.Match;
import com.finpro.frontend.match.MatchStrategy;
import com.finpro.frontend.match.Tactic;
import com.finpro.frontend.model.Career;
import com.finpro.frontend.model.Stat;
import com.finpro.frontend.story.StoryBook;
import com.finpro.frontend.story.StoryManager;
import com.finpro.frontend.tournament.TieOutcome;
import com.finpro.frontend.tournament.Tournament;
import java.util.Random;

/** Menyatukan objek yang hidup selama satu karier: cerita, turnamen, match, taktik, riwayat latihan. */
public class GameSession {
    private final GameManager gm = GameManager.getInstance();
    private final Random random = new Random();
    private final CommandHistory training = new CommandHistory();

    private StoryManager story;
    private Tournament tournament;
    private Match match;
    private MatchStrategy tactic = Tactic.BALANCED;
    private int announcedIndex = -1;

    private TieOutcome lastOutcome;
    private int lastRoundIndex;
    private int lastHomeGoals;
    private int lastAwayGoals;

    // ---------- karier ----------

    public void startNewCareer(String name) {
        String clean = name == null || name.isBlank() ? "Pemain" : name.trim();
        gm.newCareer(clean);
        attach(false);
    }

    public CommandResult loadCareer() {
        CommandResult r = gm.loadCareer();
        if (r.success()) attach(true);
        return r;
    }

    public CommandResult saveCareer() { return gm.saveCareer(); }

    public boolean hasSave() { return gm.hasSave(); }

    public boolean hasCareer() { return gm.hasCareer(); }

    private void attach(boolean loaded) {
        EventBus bus = gm.getEventBus();
        if (story != null) bus.unsubscribe(story);
        Career career = gm.getCareer();
        story = new StoryManager(career, bus, StoryBook.defaultBook());
        bus.subscribe(story);
        tournament = new Tournament(career, bus, random);
        match = null;
        tactic = Tactic.BALANCED;
        training.clear();
        lastOutcome = null;
        // karier yang di-load tidak mengulang scene pembuka (mencegah farming stat lewat save/load)
        announcedIndex = loaded ? tournament.currentIndex() : -1;
    }

    // ---------- alur ronde ----------

    /** Umumkan ronde baru (sekali per ronde). True kalau ada scene cerita yang harus ditampilkan. */
    public boolean announceRoundIfNeeded() {
        if (tournament.isOver()) return false;
        if (announcedIndex != tournament.currentIndex()) {
            announcedIndex = tournament.currentIndex();
            tournament.announceRound();
        }
        return story.hasActiveScene();
    }

    public CommandResult train(Stat stat) { return training.execute(new TrainCommand(getCareer(), stat)); }

    public CommandResult undoTraining() { return training.undo(); }

    public boolean canUndoTraining() { return training.canUndo(); }

    public Match startMatch() {
        training.clear();
        lastRoundIndex = tournament.currentIndex();
        match = tournament.createMatch(tactic);
        return match;
    }

    public TieOutcome finishMatch() {
        lastHomeGoals = match.getHome().getGoals();
        lastAwayGoals = match.getAway().getGoals();
        lastOutcome = tournament.finishMatch(lastRoundIndex, lastHomeGoals, lastAwayGoals);
        return lastOutcome;
    }

    // ---------- akses ----------

    public Career getCareer() { return gm.getCareer(); }
    public GameManager getManager() { return gm; }
    public StoryManager getStory() { return story; }
    public Tournament getTournament() { return tournament; }
    public Match getMatch() { return match; }
    public MatchStrategy getTactic() { return tactic; }
    public void setTactic(MatchStrategy tactic) { this.tactic = tactic; }
    public TieOutcome getLastOutcome() { return lastOutcome; }
    public int getLastRoundIndex() { return lastRoundIndex; }
    public int getLastHomeGoals() { return lastHomeGoals; }
    public int getLastAwayGoals() { return lastAwayGoals; }
}
