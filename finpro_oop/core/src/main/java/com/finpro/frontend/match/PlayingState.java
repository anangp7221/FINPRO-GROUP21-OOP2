package com.finpro.frontend.match;

/** Kerangka satu babak (Template Method): subclass cuma menentukan menit akhir dan state berikutnya. */
public abstract class PlayingState implements MatchState {
    /** Persen giliran yang berisi serangan. Sisanya permainan di tengah lapangan tanpa peluang. */
    static final int ATTACK_TURN_CHANCE = 55;

    protected abstract int endMinute();

    protected abstract MatchState next();

    @Override
    public TurnResult onTurn(Match m) {
        m.advanceMinute();
        if (m.getRandom().nextInt(100) >= ATTACK_TURN_CHANCE) {
            checkEnd(m);
            return new TurnResult(m.getMinute(), TurnType.QUIET, "Permainan berjalan di tengah lapangan.");
        }
        int homeW = m.getHome().getStrategy().attackWeight();
        int awayW = m.getAway().getStrategy().attackWeight();
        boolean homeAttacks = m.getRandom().nextInt(homeW + awayW) < homeW;

        TurnResult result = homeAttacks ? m.openPlayerChance() : m.resolveOpponentAttack();
        if (!m.isAwaitingPlayer()) {
            checkEnd(m);
        }
        return result;
    }

    @Override
    public void onTurnClosed(Match m) {
        checkEnd(m);
    }

    private void checkEnd(Match m) {
        if (m.getMinute() >= endMinute()) {
            m.setState(next());
        }
    }
}
