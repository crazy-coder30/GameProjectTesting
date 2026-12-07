package com.penfight.ui;

import com.penfight.controller.GameController;
import com.penfight.core.GameEngine;
import com.penfight.core.GameSettings;
import com.penfight.core.GameState;
import com.penfight.model.PenColor;
import com.penfight.model.Player;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The match screen: HUD (names, scores, match timer) and turn panel on top,
 * the scaled canvas in the middle, buttons at the bottom. It only shows
 * data; MatchSession feeds it every frame.
 */
public class MatchView implements View {

    private final BorderPane root = new BorderPane();
    private final Canvas canvas = new Canvas(1080, 640);
    private final Label score1 = UiFactory.label("5", "hud-score");
    private final Label score2 = UiFactory.label("5", "hud-score");
    private final Label timer = UiFactory.label("05:00", "hud-timer");
    private final VBox box1;
    private final VBox box2;
    private final TurnPanel turnPanel = new TurnPanel();
    private final Button pauseButton;
    private final Button resumeButton;

    public MatchView(GameController controller, GameSettings settings, double canvasWidth, double canvasHeight) {
        canvas.setWidth(canvasWidth);
        canvas.setHeight(canvasHeight);

        // ----- top: names, scores, match timer -----
        box1 = playerBox(settings.getPlayer1().name(), settings.getPlayer1().color(), score1, Pos.CENTER_LEFT);
        box2 = playerBox(settings.getPlayer2().name(), settings.getPlayer2().color(), score2, Pos.CENTER_RIGHT);
        VBox middle = new VBox(UiFactory.label("MATCH TIME LEFT", "hud-caption"), timer);
        middle.setAlignment(Pos.CENTER);

        GridPane hud = new GridPane();
        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(33.33);
            hud.getColumnConstraints().add(column);
        }
        hud.add(box1, 0, 0);
        hud.add(middle, 1, 0);
        hud.add(box2, 2, 0);
        hud.getStyleClass().add("hud-bar");
        root.setTop(new VBox(hud, turnPanel));

        // ----- center: the scaled canvas -----
        StackPane center = new StackPane(canvas);
        center.setMinSize(0, 0);
        center.setPrefSize(900, 520);
        DoubleBinding scale = Bindings.createDoubleBinding(
                () -> Math.max(0.2, Math.min(center.getWidth() / canvas.getWidth(),
                                             center.getHeight() / canvas.getHeight())),
                center.widthProperty(), center.heightProperty());
        canvas.scaleXProperty().bind(scale);
        canvas.scaleYProperty().bind(scale);
        root.setCenter(center);

        // ----- bottom: mouse help and match buttons -----
        pauseButton = gameButton("Pause", controller::onPause);
        resumeButton = gameButton("Resume", controller::onResume);
        Button restart = gameButton("Restart", controller::onRestart);
        Button menu = gameButton("Menu", controller::onMainMenu);
        HBox buttons = new HBox(10, pauseButton, resumeButton, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        Label help = UiFactory.label("Drag your pen BACKWARD and release to shoot (right click cancels)", "controls-label");
        Label keys = UiFactory.label("P / ESC: pause", "controls-label");
        HBox bottom = new HBox(20, help, spacer(), buttons, spacer(), keys);
        bottom.setAlignment(Pos.CENTER);
        bottom.getStyleClass().add("hud-bar");
        root.setBottom(bottom);

        root.getStyleClass().add("match-root");
    }

    public Canvas getCanvas() { return canvas; }

    /** Shows a short message in the turn panel. */
    public void showMessage(String text, double seconds) {
        turnPanel.showMessage(text, seconds);
    }

    /** Refreshes scores, timers, active player highlight and buttons. Called every frame. */
    public void updateHud(GameEngine engine, double deltaSeconds) {
        Player first = engine.getPlayers().get(0);
        Player second = engine.getPlayers().get(1);
        setText(score1, String.valueOf(engine.getScores().getScore(first)));
        setText(score2, String.valueOf(engine.getScores().getScore(second)));
        setText(timer, engine.getTimer().format());

        boolean playing = engine.getState() == GameState.PLAYING;
        boolean warning = playing && engine.getTimer().getRemainingSeconds() <= 10;
        setStyleClass(timer, "timer-warning", warning);

        boolean playerOneActive = playing && engine.getTurns().getActivePlayer() == first;
        boolean playerTwoActive = playing && engine.getTurns().getActivePlayer() == second;
        setStyleClass(box1, "active-player", playerOneActive);
        setStyleClass(box2, "active-player", playerTwoActive);

        turnPanel.update(engine, deltaSeconds);
        pauseButton.setDisable(engine.getState() != GameState.PLAYING);
        resumeButton.setDisable(engine.getState() != GameState.PAUSED);
    }

    private static void setText(Label label, String text) {
        if (!text.equals(label.getText())) {
            label.setText(text);
        }
    }

    private static void setStyleClass(javafx.scene.Node node, String styleClass, boolean on) {
        boolean has = node.getStyleClass().contains(styleClass);
        if (on && !has) {
            node.getStyleClass().add(styleClass);
        } else if (!on && has) {
            node.getStyleClass().remove(styleClass);
        }
    }

    private static VBox playerBox(String name, PenColor color, Label score, Pos alignment) {
        Label nameLabel = UiFactory.label(name, "hud-name");
        nameLabel.setGraphic(UiFactory.swatch(color, 9));
        nameLabel.setGraphicTextGap(8);
        VBox box = new VBox(0, nameLabel, score);
        box.setAlignment(alignment);
        box.setPadding(new Insets(2, 18, 2, 18));
        box.getStyleClass().add("player-box");
        return box;
    }

    private static Button gameButton(String text, Runnable action) {
        Button button = UiFactory.button(text, action);
        button.getStyleClass().add("small-button");
        button.setFocusTraversable(false);          // keys must never press buttons
        return button;
    }

    private static StackPane spacer() {
        StackPane spacer = new StackPane();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    @Override
    public Parent getRoot() { return root; }
}
