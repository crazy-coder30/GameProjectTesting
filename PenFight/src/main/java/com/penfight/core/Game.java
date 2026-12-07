package com.penfight.core;

import com.penfight.controller.GameController;
import com.penfight.manager.SoundManager;
import com.penfight.ui.GameSetupView;
import com.penfight.ui.HowToPlayView;
import com.penfight.ui.MainMenuView;
import com.penfight.ui.MatchView;
import com.penfight.ui.PlayerSetupView;
import com.penfight.ui.ScreenNavigator;
import com.penfight.ui.SettingsView;
import com.penfight.ui.WinnerView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Top-level object: owns the window, settings, sound and the current match,
 * and moves between screens. It never draws and has no physics.
 */
public class Game {

    private final Stage stage;
    private final ScreenNavigator navigator;
    private final GameSettings settings = new GameSettings();
    private final SoundManager sound = new SoundManager(settings);
    private final GameController controller = new GameController(this);

    private GameState screenState = GameState.MENU;
    private MatchSession match;

    public Game(Stage stage) {
        this.stage = stage;
        Scene scene = new Scene(new StackPane(), 1240, 860);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        this.navigator = new ScreenNavigator(scene);
        installKeyHandlers(scene);

        stage.setTitle("PenFight");
        stage.setMinWidth(900);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> shutdown());
        stage.focusedProperty().addListener((obs, was, is) -> {
            if (!is) {                                   // lost focus: cancel any drag and pause
                pauseMatch();
            }
        });
    }

    // ---------- screens ----------

    public void showMainMenu() {
        leaveMatch();
        screenState = GameState.MENU;
        navigator.show(new MainMenuView(controller));
    }

    public void showHowToPlay() {
        screenState = GameState.MENU;
        navigator.show(new HowToPlayView(controller));
    }

    public void showSettings() {
        screenState = GameState.MENU;
        navigator.show(new SettingsView(controller));
    }

    public void showPlayerSetup() {
        screenState = GameState.PLAYER_SETUP;
        navigator.show(new PlayerSetupView(controller));
    }

    public void showGameSetup() {
        screenState = GameState.GAME_SETUP;
        navigator.show(new GameSetupView(controller));
    }

    // ---------- match ----------

    /** Starts a fresh match (also used for Restart and Rematch). */
    public void startMatch() {
        leaveMatch();
        MatchView view = new MatchView(controller, settings,
                MatchSession.CANVAS_WIDTH, MatchSession.CANVAS_HEIGHT);
        match = new MatchSession(settings, sound, view, this::finishMatch);
        navigator.show(view);
        match.start();
    }

    public void pauseMatch() {
        if (match != null) {
            match.pause();                               // also cancels a drag in progress
        }
    }

    public void resumeMatch() {
        if (match != null) {
            match.resume();
        }
    }

    public void togglePause() {
        if (match == null) {
            return;
        }
        if (!match.pause()) {
            match.resume();
        }
    }

    private void finishMatch(GameResult result) {
        leaveMatch();
        screenState = GameState.GAME_OVER;
        navigator.show(new WinnerView(controller, result));
    }

    /** Stops the current match completely (loop, mouse, effects). */
    private void leaveMatch() {
        if (match != null) {
            match.stop();
            match = null;
        }
    }

    // ---------- state and settings ----------

    public GameState getState() {
        return match != null ? match.getEngine().getState() : screenState;
    }

    /** The running engine, or null when no match is active (used by tests). */
    public GameEngine getCurrentEngine() {
        return match != null ? match.getEngine() : null;
    }

    public GameSettings getSettings() { return settings; }

    public void applySoundSettings() { sound.applySettings(); }

    public void exit() {
        shutdown();
        Platform.exit();
    }

    private void shutdown() {
        leaveMatch();
        sound.dispose();
    }

    // ---------- keyboard (only the pause shortcut; shooting is done with the mouse) ----------

    private void installKeyHandlers(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (match == null || event.isShortcutDown()) {
                return;
            }
            KeyCode code = event.getCode();
            if (code == KeyCode.P || code == KeyCode.ESCAPE) {
                controller.onTogglePause();
                event.consume();
            }
        });
    }
}
