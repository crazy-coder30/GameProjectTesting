package com.penfight.core;

import com.penfight.model.Player;
import java.util.Optional;

/** Final outcome of a match: who won (or draw) and the scores. */
public class GameResult {

    private final Player first;
    private final Player second;
    private final int firstScore;
    private final int secondScore;

    public GameResult(Player first, int firstScore, Player second, int secondScore) {
        this.first = first;
        this.firstScore = firstScore;
        this.second = second;
        this.secondScore = secondScore;
    }

    public Player getFirst()     { return first; }
    public Player getSecond()    { return second; }
    public int getFirstScore()   { return firstScore; }
    public int getSecondScore()  { return secondScore; }

    public boolean isDraw() { return firstScore == secondScore; }

    /** The player with the higher score, empty for a draw. */
    public Optional<Player> getWinner() {
        if (isDraw()) {
            return Optional.empty();
        }
        return Optional.of(firstScore > secondScore ? first : second);
    }

    public String getHeadline() {
        return isDraw() ? "IT'S A DRAW!" : "VICTORY!";
    }
}
