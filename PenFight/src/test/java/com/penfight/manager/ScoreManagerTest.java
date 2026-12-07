package com.penfight.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.core.GameResult;
import com.penfight.model.PenColor;
import com.penfight.model.Player;
import com.penfight.model.StandardPen;
import com.penfight.model.Vector2D;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScoreManagerTest {

    private ScoreManager scores;
    private Player first;
    private Player second;

    @BeforeEach
    void setUp() {
        scores = new ScoreManager();
        first = new Player("Ali", PenColor.BLUE, new StandardPen(Vector2D.ZERO, 0));
        second = new Player("Rina", PenColor.RED, new StandardPen(Vector2D.ZERO, 0));
        scores.register(first);
        scores.register(second);
    }

    @Test
    void playersStartWithStartingScore() {
        assertEquals(ScoreManager.STARTING_SCORE, scores.getScore(first));
    }

    @Test
    void penaltyLowersScoreByOne() {
        scores.penalize(first);
        assertEquals(ScoreManager.STARTING_SCORE - 1, scores.getScore(first));
    }

    @Test
    void scoreNeverGoesBelowZero() {
        for (int i = 0; i < ScoreManager.STARTING_SCORE + 5; i++) {
            scores.penalize(first);
        }
        assertEquals(0, scores.getScore(first));
    }

    @Test
    void higherScoreWins() {
        scores.penalize(second);
        GameResult result = scores.buildResult(List.of(first, second));
        assertFalse(result.isDraw());
        assertEquals("Ali", result.getWinner().orElseThrow().getName());
        assertEquals("VICTORY!", result.getHeadline());
    }

    @Test
    void equalScoresAreADraw() {
        scores.penalize(first);
        scores.penalize(second);
        GameResult result = scores.buildResult(List.of(first, second));
        assertTrue(result.isDraw());
        assertTrue(result.getWinner().isEmpty());
    }

    @Test
    void resetRestoresStartingScores() {
        scores.penalize(first);
        scores.reset();
        assertEquals(ScoreManager.STARTING_SCORE, scores.getScore(first));
    }
}
