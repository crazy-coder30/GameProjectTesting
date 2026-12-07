package com.penfight.render;

import com.penfight.core.AimState;
import com.penfight.core.GameEngine;
import com.penfight.model.Pen;
import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Draws the aiming indicator while the active player drags:
 * the rubber-band drag line, an arrow showing the shot direction, a dotted
 * line showing where the pen will slide, and a power meter in %.
 */
public class AimRenderer extends Renderer {

    @Override
    public void render(GraphicsContext gc, GameEngine engine) {
        AimState aim = engine.getAim();
        if (!aim.isActive()) {
            return;
        }
        Pen pen = engine.getTurns().getActivePlayer().getPen();
        Shot shot = aim.getShot();
        double maxDrag = engine.getShooting().getMaxDrag();

        drawDragLine(gc, aim, maxDrag);
        if (shot.valid()) {
            drawTrajectory(gc, engine, pen, shot);
            drawArrow(gc, pen, shot);
            drawPowerMeter(gc, pen, shot);
        } else {
            drawHint(gc, aim.getCurrent(), "drag further");
        }
    }

    /** From where the mouse was pressed to where it is now (the "rubber band"). */
    private void drawDragLine(GraphicsContext gc, AimState aim, double maxDrag) {
        Vector2D anchor = aim.getAnchor();
        Vector2D drag = aim.getCurrent().subtract(anchor);
        Vector2D end = drag.length() > maxDrag ? anchor.add(drag.normalize().scale(maxDrag)) : aim.getCurrent();

        gc.setStroke(Color.rgb(0, 0, 0, 0.35));
        gc.setLineWidth(6);
        gc.strokeLine(anchor.getX(), anchor.getY(), end.getX(), end.getY());
        gc.setStroke(Color.rgb(255, 255, 255, 0.9));
        gc.setLineWidth(3);
        gc.setLineDashes(8, 6);
        gc.strokeLine(anchor.getX(), anchor.getY(), end.getX(), end.getY());
        gc.setLineDashes(null);

        gc.setFill(Color.WHITE);
        gc.fillOval(anchor.getX() - 5, anchor.getY() - 5, 10, 10);
        gc.setFill(Color.web("#ff6a3d"));
        gc.fillOval(end.getX() - 8, end.getY() - 8, 16, 16);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeOval(end.getX() - 8, end.getY() - 8, 16, 16);
    }

    /** Dotted line where the pen will slide (uses the same friction as the real movement). */
    private void drawTrajectory(GraphicsContext gc, GameEngine engine, Pen pen, Shot shot) {
        double distance = engine.getPhysics().estimateTravelDistance(shot.speed());
        Vector2D start = pen.getPosition();
        Vector2D direction = shot.direction();
        gc.setFill(Color.rgb(255, 255, 255, 0.85));
        for (double d = pen.getHalfLength() + 24; d < distance + pen.getHalfLength(); d += 20) {
            Vector2D point = start.add(direction.scale(d));
            double fade = 1.0 - Math.min(1.0, d / (distance + pen.getHalfLength() + 1));
            gc.setGlobalAlpha(0.35 + 0.65 * fade);
            gc.fillOval(point.getX() - 3, point.getY() - 3, 6, 6);
        }
        gc.setGlobalAlpha(1.0);
        Vector2D landing = start.add(direction.scale(distance));
        gc.setStroke(Color.rgb(255, 255, 255, 0.8));
        gc.setLineWidth(2.5);
        gc.strokeOval(landing.getX() - 9, landing.getY() - 9, 18, 18);
    }

    /** Arrow from the pen in the shooting direction; longer and redder with more power. */
    private void drawArrow(GraphicsContext gc, Pen pen, Shot shot) {
        Vector2D start = pen.getPosition();
        Vector2D direction = shot.direction();
        double length = 50 + 140 * shot.power();
        Vector2D end = start.add(direction.scale(length + pen.getHalfLength()));
        Vector2D from = start.add(direction.scale(pen.getHalfLength() * 0.2));
        Color color = powerColor(shot.power());
        Vector2D side = direction.perpendicular();

        gc.setStroke(Color.rgb(0, 0, 0, 0.4));
        gc.setLineWidth(11);
        gc.strokeLine(from.getX(), from.getY(), end.getX(), end.getY());
        gc.setStroke(color);
        gc.setLineWidth(7);
        gc.strokeLine(from.getX(), from.getY(), end.getX(), end.getY());

        Vector2D tip = end.add(direction.scale(22));
        Vector2D left = end.add(side.scale(15));
        Vector2D right = end.subtract(side.scale(15));
        gc.setFill(color);
        gc.fillPolygon(new double[]{tip.getX(), left.getX(), right.getX()},
                new double[]{tip.getY(), left.getY(), right.getY()}, 3);
        gc.setStroke(Color.rgb(0, 0, 0, 0.5));
        gc.setLineWidth(1.5);
        gc.strokePolygon(new double[]{tip.getX(), left.getX(), right.getX()},
                new double[]{tip.getY(), left.getY(), right.getY()}, 3);
    }

    /** Power in % next to the mouse. */
    private void drawPowerMeter(GraphicsContext gc, Pen pen, Shot shot) {
        Vector2D position = pen.getPosition();
        double width = 120;
        double x = position.getX() - width / 2;
        double y = position.getY() + 52;

        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillRoundRect(x - 6, y - 6, width + 12, 36, 14, 14);
        gc.setFill(Color.rgb(255, 255, 255, 0.2));
        gc.fillRoundRect(x, y, width, 10, 6, 6);
        gc.setFill(powerColor(shot.power()));
        gc.fillRoundRect(x, y, width * shot.power(), 10, 6, 6);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.setFill(Color.WHITE);
        gc.fillText("POWER " + shot.powerPercent() + "%", position.getX(), y + 26);
    }

    private void drawHint(GraphicsContext gc, Vector2D at, String text) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.BOLD, 15));
        gc.setFill(Color.rgb(0, 0, 0, 0.6));
        gc.fillText(text, at.getX() + 1, at.getY() - 18 + 1);
        gc.setFill(Color.web("#ffd9a0"));
        gc.fillText(text, at.getX(), at.getY() - 18);
    }

    /** Green (weak) through yellow to red (full power). */
    public static Color powerColor(double power) {
        double hue = 120 * (1.0 - Math.max(0, Math.min(1, power)));
        return Color.hsb(hue, 0.85, 1.0);
    }
}
