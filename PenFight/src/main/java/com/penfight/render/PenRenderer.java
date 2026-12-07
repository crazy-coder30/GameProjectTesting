package com.penfight.render;

import com.penfight.core.GameEngine;
import com.penfight.core.GameState;
import com.penfight.core.TurnPhase;
import com.penfight.model.Pen;
import com.penfight.model.Player;
import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Draws both pens as large ballpoint pens (barrel with ink tube, rubber grip,
 * cone, metal tip, clip and cap) with soft shadows. The active player's pen
 * glows. Pens are drawn rotated to their heading.
 */
public class PenRenderer extends Renderer {

    private static final Color SILVER_LIGHT = Color.web("#f4f6f8");
    private static final Color SILVER_DARK = Color.web("#8d949b");

    @Override
    public void render(GraphicsContext gc, GameEngine engine) {
        Player active = engine.getTurns().getActivePlayer();
        boolean highlight = engine.getState() == GameState.PLAYING
                && engine.getTurns().getPhase() == TurnPhase.AIMING;

        for (Player player : engine.getPlayers()) {
            drawShadow(gc, player.getPen());
        }
        for (Player player : engine.getPlayers()) {
            boolean isActive = highlight && player == active;
            if (isActive) {
                drawActiveGlow(gc, player);
            }
            drawPen(gc, player);
        }
        drawNameTags(gc, engine, highlight ? active : null);
    }

    // ---------- shadow ----------

    private void drawShadow(GraphicsContext gc, Pen pen) {
        Vector2D position = pen.getPosition();
        double half = pen.getHalfLength() + pen.getRadius();
        gc.save();
        gc.translate(position.getX() + 9, position.getY() + 13);        // light comes from the top left
        gc.rotate(Math.toDegrees(pen.getAngle()));
        for (int layer = 3; layer >= 0; layer--) {                       // soft edge from stacked layers
            double grow = layer * 3.5;
            gc.setFill(Color.rgb(0, 0, 0, 0.085));
            gc.fillRoundRect(-half - grow, -pen.getRadius() - grow, 2 * half + 2 * grow,
                    2 * pen.getRadius() + 2 * grow, 24 + grow, 24 + grow);
        }
        gc.restore();
    }

    // ---------- active glow ----------

    private void drawActiveGlow(GraphicsContext gc, Player player) {
        Pen pen = player.getPen();
        Color color = Color.web(player.getColor().getHex());
        double pulse = 0.5 + 0.5 * Math.sin(System.nanoTime() / 1e9 * 5);
        double half = pen.getHalfLength() + pen.getRadius();
        gc.save();
        gc.translate(pen.getPosition().getX(), pen.getPosition().getY());
        gc.rotate(Math.toDegrees(pen.getAngle()));
        for (int layer = 0; layer < 3; layer++) {
            double grow = 6 + layer * 6;
            gc.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(),
                    (0.20 - layer * 0.05) * (0.6 + 0.6 * pulse)));
            gc.fillRoundRect(-half - grow, -pen.getRadius() - grow, 2 * half + 2 * grow,
                    2 * pen.getRadius() + 2 * grow, 40, 40);
        }
        gc.restore();
    }

    // ---------- the pen ----------

    private void drawPen(GraphicsContext gc, Player player) {
        Pen pen = player.getPen();
        Color base = Color.web(player.getColor().getHex());
        double radius = pen.getRadius();
        double half = pen.getHalfLength() + radius;                      // distance from centre to the very end

        double alpha = 1.0;
        if (pen.isProtected()) {                                         // blink while protected
            alpha = 0.55 + 0.35 * Math.sin(System.nanoTime() / 1e9 * 18);
        }
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.translate(pen.getPosition().getX(), pen.getPosition().getY());
        gc.rotate(Math.toDegrees(pen.getAngle()));

        // x runs along the pen: -half = tail, +half = tip
        double tailEnd = -half;
        double capEnd = tailEnd + 24;
        double gripStart = half - 82;
        double coneStart = half - 44;
        double metalStart = half - 14;

        Color dark = base.darker().darker();
        LinearGradient barrelShade = shade(radius, base.brighter().brighter(), base, dark);
        LinearGradient darkShade = shade(radius, base.darker(), dark, dark.darker());
        LinearGradient silverShade = shade(radius, SILVER_LIGHT, SILVER_DARK, SILVER_DARK.darker());

        // tail cap
        gc.setFill(darkShade);
        gc.fillRoundRect(tailEnd, -radius, capEnd - tailEnd + 6, 2 * radius, 2 * radius, 2 * radius);
        // barrel
        gc.setFill(barrelShade);
        gc.fillRect(capEnd, -radius, gripStart - capEnd + 4, 2 * radius);
        // ink tube inside the barrel
        gc.setFill(Color.color(dark.getRed(), dark.getGreen(), dark.getBlue(), 0.55));
        gc.fillRoundRect(capEnd + 10, -2.2, gripStart - capEnd - 18, 4.4, 4, 4);
        gc.setFill(Color.rgb(255, 255, 255, 0.45));
        gc.fillRect(capEnd + 10, -1.1, (gripStart - capEnd - 18) * 0.35, 1.6);
        // band between cap and barrel
        gc.setFill(Color.rgb(255, 255, 255, 0.85));
        gc.fillRect(capEnd - 1, -radius, 4, 2 * radius);
        // clip
        gc.setFill(silverShade);
        gc.fillRoundRect(capEnd + 8, -radius - 1.5, 62, 5, 5, 5);
        gc.fillOval(capEnd + 3, -radius - 2.5, 9, 7);
        // rubber grip with ribs
        gc.setFill(darkShade);
        gc.fillRect(gripStart, -radius - 0.5, coneStart - gripStart + 2, 2 * radius + 1);
        gc.setStroke(Color.rgb(0, 0, 0, 0.35));
        gc.setLineWidth(1.4);
        for (double x = gripStart + 6; x < coneStart - 2; x += 6) {
            gc.strokeLine(x, -radius + 1, x, radius - 1);
        }
        // cone
        gc.setFill(barrelShade);
        gc.fillPolygon(new double[]{coneStart, metalStart, metalStart, coneStart},
                new double[]{-radius, -3.2, 3.2, radius}, 4);
        // metal tip
        gc.setFill(silverShade);
        gc.fillPolygon(new double[]{metalStart - 1, half - 3, half, half - 3, metalStart - 1},
                new double[]{-3.4, -1.6, 0, 1.6, 3.4}, 5);
        gc.setFill(Color.web("#2b2b2b"));
        gc.fillOval(half - 4, -1.6, 3.4, 3.2);
        // glossy highlight along the top
        gc.setFill(Color.rgb(255, 255, 255, 0.38));
        gc.fillRoundRect(capEnd + 4, -radius + 2.2, gripStart - capEnd - 4, 2.4, 3, 3);
        // outline
        gc.setStroke(Color.color(dark.getRed(), dark.getGreen(), dark.getBlue(), 0.85));
        gc.setLineWidth(1.3);
        gc.strokeRoundRect(tailEnd, -radius, 2 * half - 3, 2 * radius, 2 * radius, 2 * radius);

        gc.restore();
    }

    /** Light in the middle, darker at both long edges: makes the pen look round. */
    private LinearGradient shade(double radius, Color highlight, Color middle, Color edge) {
        return new LinearGradient(0, -radius, 0, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, edge), new Stop(0.28, highlight), new Stop(0.6, middle), new Stop(1.0, edge));
    }

    // ---------- name tags ----------

    private void drawNameTags(GraphicsContext gc, GameEngine engine, Player active) {
        gc.setTextAlign(TextAlignment.CENTER);
        for (Player player : engine.getPlayers()) {
            Pen pen = player.getPen();
            Vector2D position = pen.getPosition();
            double lift = Math.abs(Math.sin(pen.getAngle())) * pen.getHalfLength() * 0.9 + 34;
            boolean isActive = player == active;
            gc.setFont(Font.font("System", FontWeight.BOLD, isActive ? 17 : 14));
            String text = isActive ? "▼ " + player.getName() : player.getName();
            gc.setFill(Color.rgb(0, 0, 0, 0.55));
            gc.fillText(text, position.getX() + 1, position.getY() - lift + 1);
            gc.setFill(isActive ? Color.web("#ffe27a") : Color.WHITE);
            gc.fillText(text, position.getX(), position.getY() - lift);
        }
    }
}
