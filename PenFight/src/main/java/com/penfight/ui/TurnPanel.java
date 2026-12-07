package com.penfight.ui;

import com.penfight.core.GameEngine;
import com.penfight.core.GameState;
import com.penfight.core.TurnManager;
import com.penfight.model.Player;
import com.penfight.physics.Shot;
import com.penfight.render.AimRenderer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Shows whose turn it is, the 10 second turn countdown, the shooting power,
 * an instruction line and short game messages. It only reads the engine.
 */
public class TurnPanel extends VBox {

    private final Label turnTitle = UiFactory.label("", "turn-title");
    private final Label secondsBig = UiFactory.label("10", "turn-number");
    private final Label timeLabel = UiFactory.label("Time Remaining: 10 Seconds", "turn-info");
    private final ProgressBar timeBar = new ProgressBar(1.0);
    private final Label powerLabel = UiFactory.label("Power: 0%", "turn-info");
    private final ProgressBar powerBar = new ProgressBar(0.0);
    private final Label instruction = UiFactory.label("", "instruction-label");
    private final Label message = UiFactory.label("", "message-label");

    private double messageSecondsLeft;
    private String lastTitleColor = "";
    private String lastPowerColor = "";

    public TurnPanel() {
        timeBar.setPrefWidth(260);
        powerBar.setPrefWidth(200);

        VBox timeBox = new VBox(3, timeLabel, timeBar);
        HBox timeGroup = new HBox(12, secondsBig, timeBox);
        timeGroup.setAlignment(Pos.CENTER);
        VBox powerBox = new VBox(3, powerLabel, powerBar);
        powerBox.setAlignment(Pos.CENTER_LEFT);

        HBox top = new HBox(24, turnTitle, spacer(), timeGroup, spacer(), powerBox);
        top.setAlignment(Pos.CENTER);

        HBox bottom = new HBox(20, instruction, spacer(), message);
        bottom.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(top, bottom);
        setSpacing(4);
        setPadding(new Insets(6, 18, 6, 18));
        getStyleClass().add("turn-panel");
    }

    /** Shows a short status message such as "Ali ran out of time". */
    public void showMessage(String text, double seconds) {
        message.setText(text);
        messageSecondsLeft = seconds;
    }

    /** Called every frame. */
    public void update(GameEngine engine, double deltaSeconds) {
        if (messageSecondsLeft > 0) {
            messageSecondsLeft -= deltaSeconds;
            if (messageSecondsLeft <= 0) {
                message.setText("");
            }
        }
        GameState state = engine.getState();
        TurnManager turns = engine.getTurns();
        Player active = turns.getActivePlayer();

        if (state == GameState.READY) {
            setText(turnTitle, "GET READY");
            setTitleColor("#fff3c4");
            setText(instruction, engine.getPlayers().get(0).getName() + " shoots first. Get ready!");
            setText(powerLabel, "Power: 0%");
            powerBar.setProgress(0);
            return;
        }

        setText(turnTitle, active.getName().toUpperCase() + "'S TURN");
        setTitleColor(active.getColor().getHex());

        // ----- 10 second countdown -----
        if (turns.isAiming()) {
            int seconds = turns.getSecondsLeft();
            setText(secondsBig, String.format("%02d", seconds));
            setText(timeLabel, String.format("Time Remaining: %02d Seconds", seconds));
            timeBar.setProgress(turns.getTimer().getFraction());
            setWarning(secondsBig, seconds <= 3);
        } else {
            setText(timeLabel, "Shot fired - timer stopped");
            setWarning(secondsBig, false);
        }

        // ----- power -----
        Shot shot = engine.getAim().isActive() ? engine.getAim().getShot() : Shot.NONE;
        int percent = shot.powerPercent();
        setText(powerLabel, "Power: " + percent + "%");
        powerBar.setProgress(shot.power());
        setPowerColor(AimRendererColor.hex(shot.power()));

        setText(instruction, instructionFor(engine, shot));
    }

    private String instructionFor(GameEngine engine, Shot shot) {
        switch (engine.getState()) {
            case PAUSED:
                return "Game paused.";
            case GAME_OVER:
                return "Time is up!";
            default:
                break;
        }
        if (!engine.getTurns().isAiming()) {
            return "Pens are moving... the next turn starts when everything stops.";
        }
        if (engine.getAim().isActive()) {
            return shot.valid() ? "Release the mouse button to shoot!" : "Drag a little further backward to shoot.";
        }
        return "Instruction: Drag backward from your pen and release to shoot.";
    }

    // ----- small helpers that avoid needless UI updates -----

    private static void setText(Label label, String text) {
        if (!text.equals(label.getText())) {
            label.setText(text);
        }
    }

    private static void setWarning(Label label, boolean warning) {
        boolean has = label.getStyleClass().contains("timer-warning");
        if (warning && !has) {
            label.getStyleClass().add("timer-warning");
        } else if (!warning && has) {
            label.getStyleClass().remove("timer-warning");
        }
    }

    private void setTitleColor(String hex) {
        if (!hex.equals(lastTitleColor)) {
            lastTitleColor = hex;
            turnTitle.setStyle("-fx-text-fill: " + hex + ";");
        }
    }

    private void setPowerColor(String hex) {
        if (!hex.equals(lastPowerColor)) {
            lastPowerColor = hex;
            powerBar.setStyle("-fx-accent: " + hex + ";");
        }
    }

    private static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    /** Converts the aim colour into a CSS hex string. */
    private static final class AimRendererColor {
        private AimRendererColor() { }

        static String hex(double power) {
            javafx.scene.paint.Color c = AimRenderer.powerColor(power);
            return String.format("#%02x%02x%02x",
                    (int) Math.round(c.getRed() * 255), (int) Math.round(c.getGreen() * 255),
                    (int) Math.round(c.getBlue() * 255));
        }
    }
}
