package com.penfight.manager;

import com.penfight.core.GameResult;
import com.penfight.model.Player;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Owns all scoring rules. The score map is private; nobody can set -5. */
public class ScoreManager {

    /** Every player starts with 5 points (see SRS design decision). */
    public static final int STARTING_SCORE = 5;

    private final Map<Player, Integer> scores = new LinkedHashMap<>();

    public void register(Player player) { scores.put(player, STARTING_SCORE); }

    public int getScore(Player player) { return scores.getOrDefault(player, 0); }

    /** Lose one point, never below zero. */
    public void penalize(Player player) {
        scores.put(player, Math.max(0, getScore(player) - 1));
    }

    public void reset() { scores.replaceAll((player, score) -> STARTING_SCORE); }

    /** Result for a two-player match (higher score wins, equal = draw). */
    public GameResult buildResult(List<Player> players) {
        Player first = players.get(0);
        Player second = players.get(1);
        return new GameResult(first, getScore(first), second, getScore(second));
    }
}
