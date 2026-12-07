package com.penfight.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.penfight.manager.ScoreManager;
import com.penfight.model.Pen;
import com.penfight.model.PenColor;
import com.penfight.model.Player;
import com.penfight.model.StandardPen;
import com.penfight.model.Table;
import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    private static final double DT = 1.0 / 60;

    private Table table;
    private Player first;
    private Player second;
    private GameEngine engine;
    private final List<String> events = new ArrayList<>();
    private GameResult result;

    @BeforeEach
    void setUp() {
        events.clear();
        result = null;
        table = new Table(Table.DEFAULT_WIDTH, Table.DEFAULT_HEIGHT);
        first = new Player("Ali", PenColor.BLUE, new StandardPen(table.getSpawnPoint(0), table.getSpawnAngle(0)));
        second = new Player("Rina", PenColor.RED, new StandardPen(table.getSpawnPoint(1), table.getSpawnAngle(1)));
        engine = new GameEngine(table, List.of(first, second), 3);
        engine.addListener(new GameEventListener() {
            @Override public void onMatchStart()                    { events.add("start"); }
            @Override public void onTurnStart(Player p)             { events.add("turn:" + p.getName()); }
            @Override public void onTurnTimeout(Player p)           { events.add("timeout:" + p.getName()); }
            @Override public void onShot(Player p, Shot s)          { events.add("shot:" + p.getName()); }
            @Override public void onPenOut(Player p, Vector2D at)   { events.add("out:" + p.getName()); }
            @Override public void onMatchEnd(GameResult r)          { events.add("end"); result = r; }
        });
    }

    private void run(double seconds) {
        for (double t = 0; t < seconds; t += DT) {
            engine.update(DT);
        }
    }

    private void startPlaying() {
        run(GameEngine.COUNTDOWN_SECONDS + 0.2);
    }

    private boolean shoot(Player who, Vector2D grab, Vector2D dragTo) {
        if (!engine.beginAim(grab)) {
            return false;
        }
        engine.updateAim(dragTo);
        return engine.releaseAim();
    }

    private Vector2D centre(Player p) {
        return p.getPen().getPosition();
    }

    private void waitUntilTurnIsAiming() {
        for (int i = 0; i < 60 * 40 && !engine.getTurns().isAiming(); i++) {
            engine.update(DT);
        }
    }

    // ---- start -------------------------------------------------------

    @Test
    void countdownThenPlayerOneHasTheFirstTurn() {
        assertEquals(GameState.READY, engine.getState());
        assertFalse(engine.canGrab(centre(first)), "no aiming during the countdown");
        startPlaying();
        assertEquals(GameState.PLAYING, engine.getState());
        assertSame(first, engine.getTurns().getActivePlayer());
        assertTrue(events.contains("start"));
        assertTrue(events.contains("turn:Ali"));
        assertEquals(10, engine.getTurns().getSecondsLeft() <= 10 ? 10 : 0);
    }

    // ---- who may aim -------------------------------------------------

    @Test
    void inactivePlayersPenIgnoresTheMouse() {
        startPlaying();
        assertFalse(engine.canGrab(centre(second)));
        assertFalse(engine.beginAim(centre(second)));
        assertFalse(engine.getAim().isActive());
        assertTrue(engine.canGrab(centre(first)));
    }

    @Test
    void anyPartOfTheActivePenCanBeGrabbed() {
        startPlaying();
        Pen pen = first.getPen();
        assertTrue(engine.canGrab(pen.getTail().add(new Vector2D(8, 2))));
        assertTrue(engine.canGrab(pen.getTip().subtract(new Vector2D(8, 2))));
        assertTrue(engine.canGrab(pen.getPosition().add(new Vector2D(0, 8))));
        assertFalse(engine.canGrab(new Vector2D(500, 50)), "empty table");
    }

    // ---- shooting ----------------------------------------------------

    @Test
    void dragBackwardAndReleaseShootsTheOtherWay() {
        startPlaying();
        Vector2D grab = centre(first);
        assertTrue(shoot(first, grab, grab.add(new Vector2D(-100, 0))));
        assertTrue(first.getPen().getVelocity().getX() > 700);
        assertEquals(0, first.getPen().getVelocity().getY(), 1e-6);
        assertEquals(TurnPhase.MOVING, engine.getTurns().getPhase());
        assertTrue(events.contains("shot:Ali"));
    }

    @Test
    void speedGrowsWithTheDragDistance() {
        double[] speeds = new double[3];
        double[] drags = {20, 60, 120};
        for (int i = 0; i < 3; i++) {
            setUp();
            startPlaying();
            Vector2D grab = centre(first);
            shoot(first, grab, grab.add(new Vector2D(-drags[i], 0)));
            speeds[i] = first.getPen().getVelocity().length();
        }
        assertTrue(speeds[0] < speeds[1] && speeds[1] < speeds[2]);
    }

    @Test
    void tooShortADragDoesNothingAndTheTurnContinues() {
        startPlaying();
        Vector2D grab = centre(first);
        assertFalse(shoot(first, grab, grab.add(new Vector2D(-5, 0))));
        assertEquals(TurnPhase.AIMING, engine.getTurns().getPhase());
        assertSame(first, engine.getTurns().getActivePlayer());
        assertFalse(first.getPen().isMoving());
        assertFalse(engine.getAim().isActive());
    }

    @Test
    void cancelAimDiscardsTheDrag() {
        startPlaying();
        Vector2D grab = centre(first);
        engine.beginAim(grab);
        engine.updateAim(grab.add(new Vector2D(-100, 0)));
        engine.cancelAim();
        assertFalse(engine.releaseAim());
        assertFalse(first.getPen().isMoving());
    }

    @Test
    void noSecondShotAndNoAimingWhileThePenMoves() {
        startPlaying();
        Vector2D grab = centre(first);
        shoot(first, grab, grab.add(new Vector2D(0, 100)));
        assertFalse(engine.canGrab(centre(first)));
        assertFalse(engine.canGrab(centre(second)));
        assertFalse(engine.beginAim(centre(first)));
    }

    @Test
    void penStaysCompletelyStillWhileAiming() {
        startPlaying();
        Pen pen = first.getPen();
        Vector2D pos = pen.getPosition();
        double angle = pen.getAngle();
        Vector2D[] grabs = {pen.getTail().add(new Vector2D(6, 0)), pen.getPosition(), pen.getTip().subtract(new Vector2D(6, 0))};
        for (Vector2D grab : grabs) {
            assertTrue(engine.beginAim(grab));
            for (int i = 1; i <= 30; i++) {
                double a = i * 0.4;
                engine.updateAim(grab.add(new Vector2D(Math.cos(a) * 5 * i, Math.sin(a) * 5 * i)));
                run(0.05);
                assertEquals(pos.getX(), pen.getPosition().getX(), 1e-12);
                assertEquals(pos.getY(), pen.getPosition().getY(), 1e-12);
                assertEquals(angle, pen.getAngle(), 1e-12);
                assertEquals(0, pen.getVelocity().length(), 1e-12);
            }
            engine.cancelAim();
        }
    }

    @Test
    void dragInAnyDirectionShootsOppositeAndKeepsRotationAtRelease() {
        startPlaying();
        Pen pen = first.getPen();
        double angle = pen.getAngle();
        Vector2D grab = centre(first);
        assertTrue(shoot(first, grab, grab.add(new Vector2D(60, 80))));      // drag down-right
        Vector2D v = pen.getVelocity();
        assertTrue(v.getX() < 0 && v.getY() < 0, "goes up-left: " + v);
        assertEquals(angle, pen.getAngle(), 1e-12);
    }

    // ---- turn switching ----------------------------------------------

    @Test
    void turnPassesToPlayerTwoOnlyAfterEveryPenStops() {
        startPlaying();
        Vector2D grab = centre(first);
        shoot(first, grab, grab.add(new Vector2D(0, 90)));            // shoot upwards, away from the opponent
        boolean switchedWhileMoving = false;
        for (int i = 0; i < 60 * 25 && !engine.getTurns().isAiming(); i++) {
            engine.update(DT);
            if (engine.getTurns().isAiming()) {
                break;
            }
            if (engine.getTurns().getActivePlayer() != first) {
                switchedWhileMoving = true;
            }
        }
        assertFalse(switchedWhileMoving);
        assertTrue(engine.getTurns().isAiming());
        assertSame(second, engine.getTurns().getActivePlayer());
        assertFalse(first.getPen().isMoving());
        assertFalse(second.getPen().isMoving());
        assertTrue(events.contains("turn:Rina"));
        assertEquals(10, engine.getTurns().getSecondsLeft());
    }

    @Test
    void afterTheSwitchPlayerOneIsLockedOut() {
        startPlaying();
        Vector2D grab = centre(first);
        shoot(first, grab, grab.add(new Vector2D(0, 90)));
        waitUntilTurnIsAiming();
        assertFalse(engine.canGrab(centre(first)));
        assertTrue(engine.canGrab(centre(second)));
    }

    @Test
    void playersAlternateOverSeveralShots() {
        startPlaying();
        Player[] expected = {first, second, first, second};
        for (Player shooter : expected) {
            assertSame(shooter, engine.getTurns().getActivePlayer());
            Vector2D grab = centre(shooter);
            Vector2D back = shooter == first ? new Vector2D(0, 60) : new Vector2D(0, -60);
            assertTrue(shoot(shooter, grab, grab.add(back)));
            waitUntilTurnIsAiming();
        }
        assertSame(first, engine.getTurns().getActivePlayer());
    }

    // ---- timer -------------------------------------------------------

    @Test
    void timerCountsDownDuringAiming() {
        startPlaying();
        run(3.0);
        assertTrue(engine.getTurns().getSecondsLeft() <= 7);
        assertTrue(engine.getTurns().getSecondsLeft() >= 6);
    }

    @Test
    void timeoutSkipsTheTurnCancelsTheAimAndRestartsTheClock() {
        startPlaying();
        Vector2D grab = centre(first);
        assertTrue(engine.beginAim(grab));
        engine.updateAim(grab.add(new Vector2D(-100, 0)));
        run(10.5);
        assertTrue(events.contains("timeout:Ali"));
        assertFalse(engine.getAim().isActive(), "aiming cancelled");
        assertSame(second, engine.getTurns().getActivePlayer());
        assertTrue(engine.getTurns().isAiming());
        assertTrue(engine.getTurns().getSecondsLeft() >= 9);
        assertFalse(engine.releaseAim(), "late release cannot shoot");
        assertFalse(first.getPen().isMoving());
    }

    @Test
    void skippedTurnsKeepAlternatingWithoutAnyInput() {
        startPlaying();
        run(10.6);
        assertSame(second, engine.getTurns().getActivePlayer());
        run(10.1);
        assertSame(first, engine.getTurns().getActivePlayer());
        assertEquals(2, events.stream().filter(e -> e.startsWith("timeout")).count());
    }

    @Test
    void pauseFreezesTheTurnTimerAndCancelsAiming() {
        startPlaying();
        Vector2D grab = centre(first);
        engine.beginAim(grab);
        assertTrue(engine.pause());
        assertFalse(engine.getAim().isActive());
        int before = engine.getTurns().getSecondsLeft();
        run(15);
        assertEquals(before, engine.getTurns().getSecondsLeft());
        assertSame(first, engine.getTurns().getActivePlayer());
        assertTrue(engine.resume());
        run(1.2);
        assertTrue(engine.getTurns().getSecondsLeft() < before);
    }

    // ---- scoring -----------------------------------------------------

    @Test
    void penLeavingTheTableLosesAPointAndRespawnsProtected() {
        startPlaying();
        Pen pen = first.getPen();
        Vector2D grab = centre(first);
        shoot(first, grab, grab.add(new Vector2D(0, 140)));           // full power straight up
        boolean out = false;
        for (int i = 0; i < 60 * 15 && !out; i++) {
            engine.update(DT);
            out = events.contains("out:Ali");
        }
        assertTrue(out, "a full power shot should fly off the 560 tall table edge");
        assertEquals(ScoreManager.STARTING_SCORE - 1, engine.getScores().getScore(first));
        assertEquals(ScoreManager.STARTING_SCORE, engine.getScores().getScore(second));
        assertEquals(table.getSpawnPoint(0).getX(), pen.getPosition().getX(), 1e-6);
        assertTrue(pen.isProtected());
    }

    @Test
    void scoreNeverGoesBelowZero() {
        startPlaying();
        for (int i = 0; i < 20; i++) {
            engine.getScores().penalize(first);
        }
        assertEquals(0, engine.getScores().getScore(first));
    }

    @Test
    void headOnMaxPowerShotPushesTheOpponent() {
        startPlaying();
        Vector2D grab = centre(first);
        Vector2D before = centre(second);
        shoot(first, grab, grab.add(new Vector2D(-140, 0)));
        run(1.5);
        assertTrue(events.contains("shot:Ali"));
        assertNotNull(second.getPen());
        assertTrue(centre(second).getX() > before.getX() + 20 || events.contains("out:Rina"),
                "opponent moved: " + centre(second));
    }

    // ---- end ---------------------------------------------------------

    @Test
    void matchEndsWhenTimeIsUpAndReportsAResult() {
        startPlaying();
        run(3 * 60 + 1);
        assertEquals(GameState.GAME_OVER, engine.getState());
        assertNotNull(result);
        assertTrue(result.isDraw());
        assertFalse(engine.canGrab(centre(first)));
        assertTrue(events.contains("end"));
    }
}
