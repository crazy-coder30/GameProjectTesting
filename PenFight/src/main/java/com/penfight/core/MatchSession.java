package com.penfight.core;

import com.penfight.effect.EffectManager;
import com.penfight.input.mouse.MouseController;
import com.penfight.manager.SoundManager;
import com.penfight.model.Player;
import com.penfight.model.PlayerProfile;
import com.penfight.model.StandardPen;
import com.penfight.model.Table;
import com.penfight.render.AimRenderer;
import com.penfight.render.EffectRenderer;
import com.penfight.render.HudRenderer;
import com.penfight.render.PenRenderer;
import com.penfight.render.Renderer;
import com.penfight.render.TableRenderer;
import com.penfight.ui.MatchView;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.function.Consumer;

/**
 * One match from READY to the winner screen: builds the engine, players,
 * effects, mouse controller and renderers, and owns the single GameLoop of
 * the match. Creating a new session for a rematch guarantees nothing is
 * left over from the previous match.
 */
public class MatchSession {

    public static final double TABLE_MARGIN = 40;
    public static final double CANVAS_WIDTH = Table.DEFAULT_WIDTH + 2 * TABLE_MARGIN;
    public static final double CANVAS_HEIGHT = Table.DEFAULT_HEIGHT + 2 * TABLE_MARGIN;
    private static final double END_DELAY_SECONDS = 1.6;
    private static final double MESSAGE_SECONDS = 3.0;
    private static final Color FLOOR_COLOR = Color.web("#3a2616");

    private final GameEngine engine;
    private final EffectManager effects = new EffectManager();
    private final List<Renderer> renderers;
    private final GameLoop loop;
    private final MatchView view;
    private final MouseController mouse;
    private final Consumer<GameResult> onFinished;

    private GameResult pendingResult;
    private double endDelayLeft = END_DELAY_SECONDS;
    private boolean finished;

    public MatchSession(GameSettings settings, SoundManager sound,
                        MatchView view, Consumer<GameResult> onFinished) {
        this.view = view;
        this.onFinished = onFinished;

        Table table = new Table(Table.DEFAULT_WIDTH, Table.DEFAULT_HEIGHT);
        List<Player> players = List.of(
                createPlayer(settings.getPlayer1(), table, 0),
                createPlayer(settings.getPlayer2(), table, 1));

        engine = new GameEngine(table, players, settings.getDurationMinutes());
        engine.addListener(sound);
        engine.addListener(effects);
        engine.addListener(new StatusMessages());

        renderers = List.of(new TableRenderer(), new PenRenderer(), new AimRenderer(),
                new EffectRenderer(effects), new HudRenderer());
        mouse = new MouseController(view.getCanvas(), engine, TABLE_MARGIN);
        mouse.attach();
        loop = new GameLoop(this::onFrame);
    }

    private static Player createPlayer(PlayerProfile profile, Table table, int index) {
        StandardPen pen = new StandardPen(table.getSpawnPoint(index), table.getSpawnAngle(index));
        return new Player(profile.name(), profile.color(), pen);
    }

    public void start() { loop.start(); }

    /** Stops the loop, the mouse and the effects: nothing of this match keeps running. */
    public void stop() {
        loop.stop();
        mouse.detach();
        effects.clear();
    }

    public boolean pause()  { return engine.pause(); }
    public boolean resume() { return engine.resume(); }

    public GameEngine getEngine() { return engine; }

    /** One frame: update, then draw. */
    private void onFrame(double deltaSeconds) {
        if (finished) {
            return;
        }
        engine.update(deltaSeconds);
        if (engine.getState() != GameState.PAUSED) {
            effects.update(deltaSeconds);
        }
        view.updateHud(engine, deltaSeconds);
        draw();

        if (pendingResult != null) {                       // short "TIME UP!" pause, then winner screen
            endDelayLeft -= deltaSeconds;
            if (endDelayLeft <= 0) {
                finished = true;
                stop();
                onFinished.accept(pendingResult);
            }
        }
    }

    private void draw() {
        GraphicsContext gc = view.getCanvas().getGraphicsContext2D();
        gc.setFill(FLOOR_COLOR);
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        gc.save();
        gc.translate(TABLE_MARGIN, TABLE_MARGIN);
        for (Renderer renderer : renderers) {
            renderer.render(gc, engine);                   // polymorphism
        }
        gc.restore();
    }

    /** Turns game events into short messages in the turn panel and the final result. */
    private final class StatusMessages implements GameEventListener {

        @Override
        public void onTurnTimeout(Player player) {
            view.showMessage(player.getName() + " ran out of time - turn skipped!", MESSAGE_SECONDS);
        }

        @Override
        public void onPenOut(Player player, com.penfight.model.Vector2D exitPosition) {
            view.showMessage(player.getName() + " left the table: -1 point", MESSAGE_SECONDS);
        }

        @Override
        public void onMatchEnd(GameResult result) {
            pendingResult = result;
        }
    }
}
