package com.penfight.core;

import com.penfight.manager.ScoreManager;
import com.penfight.manager.TimerManager;
import com.penfight.model.Pen;
import com.penfight.model.Player;
import com.penfight.model.Table;
import com.penfight.model.Vector2D;
import com.penfight.physics.CollisionManager;
import com.penfight.physics.CollisionResult;
import com.penfight.physics.PenPhysics;
import com.penfight.physics.Shot;
import com.penfight.physics.ShootingMechanism;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs one match. It contains no physics formulas, scoring rules or drawing
 * code: it coordinates small classes (composition) and announces events.
 * It has no JavaFX dependency, so it can be unit tested.
 *
 * Turn flow:  AIMING (10 s timer, one player may drag and release)
 *          -> MOVING (pens slide, timer off, wait until everything stops)
 *          -> next player's AIMING.   No shot in 10 s = turn skipped.
 */
public class GameEngine {

    public static final double COUNTDOWN_SECONDS = 3.0;
    /** Extra click area around the pen so it is easy to grab (units). */
    public static final double GRAB_TOLERANCE = 14.0;

    private static final double MAX_PHYSICS_STEP = 1.0 / 120;
    private static final double MIN_IMPACT_FOR_EVENT = 40.0;
    private static final double EVENT_COOLDOWN_SECONDS = 0.15;
    private static final double MAX_MOVING_SECONDS = 20.0;           // safety net
    private static final int TURN_WARNING_SECONDS = 3;

    private final Table table;
    private final List<Player> players;
    private final PenPhysics physics = new PenPhysics();
    private final CollisionManager collisions = new CollisionManager();
    private final ShootingMechanism shooting;
    private final ScoreManager scores = new ScoreManager();
    private final TimerManager timer = new TimerManager();
    private final TurnManager turns;
    private final AimState aim = new AimState();
    private final List<Updatable> updatables = new ArrayList<>();
    private final List<GameEventListener> listeners = new ArrayList<>();

    private GameState state = GameState.READY;
    private double countdownLeft = COUNTDOWN_SECONDS;
    private int lastTick = 0;
    private int lastTurnTick = 0;
    private double playingSeconds = 0;
    private double movingSeconds = 0;
    private double collisionEventCooldown = 0;

    public GameEngine(Table table, List<Player> players, int durationMinutes) {
        this(table, players, durationMinutes, new ShootingMechanism(), new TurnTimer());
    }

    public GameEngine(Table table, List<Player> players, int durationMinutes,
                      ShootingMechanism shooting, TurnTimer turnTimer) {
        this.table = table;
        this.players = List.copyOf(players);
        this.shooting = shooting;
        this.turns = new TurnManager(this.players, turnTimer);
        for (Player player : this.players) {
            scores.register(player);
            updatables.add(player.getPen());          // polymorphism: stored as Updatable
        }
        timer.configure(durationMinutes);
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    // ------------------------------------------------------------------
    // frame update
    // ------------------------------------------------------------------

    /** Called once per frame by the game loop. */
    public void update(double deltaSeconds) {
        switch (state) {
            case READY -> updateCountdown(deltaSeconds);
            case PLAYING -> updatePlaying(deltaSeconds);
            default -> { }                                // PAUSED, GAME_OVER: frozen
        }
    }

    private void updateCountdown(double deltaSeconds) {
        countdownLeft -= deltaSeconds;
        int seconds = (int) Math.ceil(countdownLeft);
        if (seconds > 0 && seconds != lastTick) {
            lastTick = seconds;
            listeners.forEach(l -> l.onCountdownTick(seconds));
        }
        if (countdownLeft <= 0) {
            state = GameState.PLAYING;
            timer.start();
            turns.start();                                // Player 1 begins
            listeners.forEach(GameEventListener::onMatchStart);
            announceTurnStart();
        }
    }

    private void updatePlaying(double deltaSeconds) {
        playingSeconds += deltaSeconds;
        collisionEventCooldown = Math.max(0, collisionEventCooldown - deltaSeconds);
        timer.tick(deltaSeconds);

        runPhysics(deltaSeconds);
        handlePensOutsideTable();
        updateTurn(deltaSeconds);

        if (timer.isFinished()) {
            finishMatch();
        }
    }

    /** Physics runs in small steps so fast pens can never jump through each other. */
    private void runPhysics(double deltaSeconds) {
        int steps = Math.max(1, (int) Math.ceil(deltaSeconds / MAX_PHYSICS_STEP));
        double step = deltaSeconds / steps;
        for (int i = 0; i < steps; i++) {
            for (Player player : players) {
                physics.applyFriction(player.getPen(), step);
            }
            for (Updatable updatable : updatables) {
                updatable.update(step);                   // each object updates itself
            }
            handlePenCollisions();
        }
    }

    private boolean anyPenMoving() {
        for (Player player : players) {
            if (player.getPen().isMoving()) {
                return true;
            }
        }
        return false;
    }

    private void handlePenCollisions() {
        if (aim.isActive() && !anyPenMoving()) {
            return;                                       // a pen being aimed is a fixed object: nothing may nudge it
        }
        for (int i = 0; i < players.size(); i++) {
            for (int j = i + 1; j < players.size(); j++) {
                Player first = players.get(i);
                Player second = players.get(j);
                CollisionResult result = collisions.resolve(first.getPen(), second.getPen());
                if (result.impactSpeed() > MIN_IMPACT_FOR_EVENT && collisionEventCooldown <= 0) {
                    collisionEventCooldown = EVENT_COOLDOWN_SECONDS;
                    listeners.forEach(l -> l.onCollision(first, second, result.point(), result.impactSpeed()));
                }
            }
        }
    }

    private void handlePensOutsideTable() {
        for (Player player : players) {
            Pen pen = player.getPen();
            if (!pen.isProtected() && table.isFullyOutside(pen)) {
                Vector2D exitPosition = pen.getPosition();
                scores.penalize(player);
                pen.respawn();
                listeners.forEach(l -> l.onPenOut(player, exitPosition));
            }
        }
    }

    // ------------------------------------------------------------------
    // turns
    // ------------------------------------------------------------------

    private void updateTurn(double deltaSeconds) {
        if (turns.isAiming()) {
            if (turns.tickAiming(deltaSeconds)) {
                skipTurnBecauseOfTimeout();
            } else {
                announceTurnWarning();
            }
        } else {
            movingSeconds += deltaSeconds;
            boolean allStopped = allPensAtRest();
            if (allStopped || movingSeconds > MAX_MOVING_SECONDS) {
                if (!allStopped) {
                    stopAllPens();                        // should never happen; keeps the game alive
                }
                beginNextTurn();
            }
        }
    }

    private void skipTurnBecauseOfTimeout() {
        Player skipped = turns.getActivePlayer();
        aim.clear();                                      // cancel any drag in progress
        listeners.forEach(l -> l.onTurnTimeout(skipped));
        beginNextTurn();
    }

    private void beginNextTurn() {
        turns.advance();
        announceTurnStart();
    }

    private void announceTurnStart() {
        lastTurnTick = 0;
        Player active = turns.getActivePlayer();
        listeners.forEach(l -> l.onTurnStart(active));
    }

    private void announceTurnWarning() {
        int seconds = turns.getSecondsLeft();
        if (seconds <= TURN_WARNING_SECONDS && seconds > 0 && seconds != lastTurnTick) {
            lastTurnTick = seconds;
            listeners.forEach(l -> l.onTurnTick(seconds));
        }
    }

    private boolean allPensAtRest() {
        for (Player player : players) {
            if (!physics.isAtRest(player.getPen())) {
                return false;
            }
        }
        return true;
    }

    private void stopAllPens() {
        for (Player player : players) {
            player.getPen().setVelocity(Vector2D.ZERO);
            player.getPen().setAngularVelocity(0);
        }
    }

    // ------------------------------------------------------------------
    // mouse aiming (called by MouseController with table coordinates)
    // ------------------------------------------------------------------

    /** True if a press at this point would start aiming (right phase, active player's pen). */
    public boolean canGrab(Vector2D point) {
        return state == GameState.PLAYING
                && turns.isAiming()
                && !aim.isActive()
                && turns.getActivePlayer().getPen().containsPoint(point, GRAB_TOLERANCE);
    }

    /** Mouse pressed. Accepted only on the ACTIVE player's pen, any part of it. */
    public boolean beginAim(Vector2D point) {
        if (!canGrab(point)) {
            return false;                                 // inactive pens and empty table are ignored
        }
        aim.begin(point);
        return true;
    }

    /** Mouse dragged. */
    public void updateAim(Vector2D point) {
        if (!aim.isActive() || state != GameState.PLAYING || !turns.isAiming()) {
            return;
        }
        Pen pen = turns.getActivePlayer().getPen();
        aim.update(point, shooting.calculate(aim.getAnchor(), point, pen));
    }

    /** Mouse released. Returns true if the pen was shot. */
    public boolean releaseAim() {
        if (!aim.isActive()) {
            return false;
        }
        Shot shot = aim.getShot();
        aim.clear();
        if (state != GameState.PLAYING || !turns.isAiming() || !shot.valid()) {
            return false;                                 // too short a drag: nothing happens, timer keeps running
        }
        Player shooter = turns.getActivePlayer();
        if (!turns.shotFired()) {
            return false;                                 // one shot per turn
        }
        shooter.getPen().launch(shot.velocity());
        movingSeconds = 0;
        listeners.forEach(l -> l.onShot(shooter, shot));
        return true;
    }

    /** Forget the current drag (right click, pause, lost focus). */
    public void cancelAim() {
        aim.clear();
    }

    // ------------------------------------------------------------------
    // pause / end
    // ------------------------------------------------------------------

    public boolean pause() {
        if (state != GameState.PLAYING) {
            return false;
        }
        aim.clear();
        state = GameState.PAUSED;
        timer.stop();
        return true;
    }

    public boolean resume() {
        if (state != GameState.PAUSED) {
            return false;
        }
        state = GameState.PLAYING;
        timer.start();
        return true;
    }

    private void finishMatch() {
        aim.clear();
        state = GameState.GAME_OVER;
        timer.stop();
        GameResult result = scores.buildResult(players);
        listeners.forEach(l -> l.onMatchEnd(result));
    }

    // ------------------------------------------------------------------
    // read access for HUD and renderers
    // ------------------------------------------------------------------

    public GameState getState()          { return state; }
    public Table getTable()              { return table; }
    public List<Player> getPlayers()     { return players; }
    public ScoreManager getScores()      { return scores; }
    public TimerManager getTimer()       { return timer; }
    public TurnManager getTurns()        { return turns; }
    public AimState getAim()             { return aim; }
    public ShootingMechanism getShooting() { return shooting; }
    public PenPhysics getPhysics()       { return physics; }
    public double getPlayingSeconds()    { return playingSeconds; }

    /** 3, 2, 1 while READY. */
    public int getCountdownSeconds() {
        return (int) Math.ceil(Math.max(0, countdownLeft));
    }
}
