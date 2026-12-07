package com.penfight.render;

import com.penfight.core.GameEngine;
import com.penfight.core.GameState;
import com.penfight.core.TurnPhase;
import com.penfight.model.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Draws big messages on the table: 3-2-1, GO!, "PLAYER 1'S TURN", PAUSED and TIME UP. */
public class HudRenderer extends Renderer {

    private static final double GO_SECONDS = 0.8;
    private static final double TURN_SPLASH_SECONDS = 1.1;

    @Override
    public void render(GraphicsContext gc, GameEngine engine) {
        double w = engine.getTable().getWidth();
        double h = engine.getTable().getHeight();
        GameState state = engine.getState();

        switch (state) {
            case READY -> {
                dim(gc, w, h, 0.25);
                bigText(gc, "GET READY", w / 2, h / 2 - 90, 40, Color.WHITE);
                bigText(gc, String.valueOf(engine.getCountdownSeconds()), w / 2, h / 2 + 50, 150, Color.web("#ffd54a"));
            }
            case PLAYING -> {
                if (engine.getPlayingSeconds() < GO_SECONDS) {
                    bigText(gc, "GO!", w / 2, h / 2 + 40, 130, Color.web("#7dff7a"));
                } else {
                    drawTurnSplash(gc, engine, w, h);
                }
            }
            case PAUSED -> {
                dim(gc, w, h, 0.55);
                bigText(gc, "PAUSED", w / 2, h / 2, 90, Color.WHITE);
                bigText(gc, "Press P or click Resume", w / 2, h / 2 + 50, 24, Color.web("#f3e3c0"));
            }
            case GAME_OVER -> {
                dim(gc, w, h, 0.45);
                bigText(gc, "TIME UP!", w / 2, h / 2 + 30, 110, Color.web("#ff8a4d"));
            }
            default -> { }
        }
    }

    /** "PLAYER 1'S TURN" fades out in the first second of every turn. */
    private void drawTurnSplash(GraphicsContext gc, GameEngine engine, double w, double h) {
        if (engine.getTurns().getPhase() != TurnPhase.AIMING) {
            return;
        }
        double elapsed = engine.getTurns().getTimer().getElapsedSeconds();
        if (elapsed >= TURN_SPLASH_SECONDS) {
            return;
        }
        double fade = 1.0 - elapsed / TURN_SPLASH_SECONDS;
        Player active = engine.getTurns().getActivePlayer();
        Color color = Color.web(active.getColor().getHex()).brighter();
        gc.save();
        gc.setGlobalAlpha(Math.min(1.0, fade * 1.6));
        bigText(gc, active.getName().toUpperCase() + "'S TURN", w / 2, h / 2 + 18, 64, color);
        gc.restore();
    }

    private void dim(GraphicsContext gc, double w, double h, double opacity) {
        gc.setFill(Color.rgb(0, 0, 0, opacity));
        gc.fillRect(0, 0, w, h);
    }

    private void bigText(GraphicsContext gc, String text, double x, double y, double size, Color color) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, size));
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillText(text, x + 4, y + 4);
        gc.setFill(color);
        gc.fillText(text, x, y);
    }
}
