package com.penfight.render;

import com.penfight.core.GameEngine;
import com.penfight.model.Pen;
import com.penfight.model.Player;
import com.penfight.model.Table;
import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.util.Random;

/** Draws the wooden classroom tabletop with ruler marks and start markers. */
public class TableRenderer extends Renderer {

    private static final int GRAIN_LINES = 70;

    private final double[][] grain = new double[GRAIN_LINES][4];   // x, y, length, wobble

    public TableRenderer() {
        Random random = new Random(7);                              // fixed seed: same grain every time
        for (double[] line : grain) {
            line[0] = random.nextDouble();
            line[1] = random.nextDouble();
            line[2] = 0.1 + random.nextDouble() * 0.25;
            line[3] = (random.nextDouble() - 0.5) * 8;
        }
    }

    @Override
    public void render(GraphicsContext gc, GameEngine engine) {
        Table table = engine.getTable();
        double w = table.getWidth();
        double h = table.getHeight();

        // shadow on the floor
        gc.setFill(Color.rgb(0, 0, 0, 0.35));
        gc.fillRoundRect(8, 12, w + 12, h + 12, 28, 28);

        // wooden frame
        gc.setStroke(Color.web("#5e3a1c"));
        gc.setLineWidth(14);
        gc.strokeRoundRect(-7, -7, w + 14, h + 14, 26, 26);

        // wood surface
        gc.setFill(new LinearGradient(0, 0, 0, h, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#dcae6e")), new Stop(1, Color.web("#c08a4a"))));
        gc.fillRect(0, 0, w, h);

        // planks
        gc.setStroke(Color.rgb(90, 55, 20, 0.35));
        gc.setLineWidth(2);
        for (double y = 70; y < h; y += 70) {
            gc.strokeLine(0, y, w, y);
        }
        // grain
        gc.setStroke(Color.rgb(120, 75, 30, 0.22));
        gc.setLineWidth(1.3);
        for (double[] line : grain) {
            double x = line[0] * w;
            double y = line[1] * h;
            gc.strokeLine(x, y, x + line[2] * w, y + line[3]);
        }

        drawEngravings(gc, w, h);
        drawRuler(gc, w);
        drawMarkings(gc, w, h);
        drawStartMarkers(gc, engine);

        // table edge line (danger line)
        gc.setStroke(Color.rgb(255, 255, 255, 0.55));
        gc.setLineWidth(3);
        gc.setLineDashes(14, 10);
        gc.strokeRect(1.5, 1.5, w - 3, h - 3);
        gc.setLineDashes(null);
    }

    /** Scratches and carved letters, like an old school desk. */
    private void drawEngravings(GraphicsContext gc, double w, double h) {
        gc.setStroke(Color.rgb(90, 55, 20, 0.28));
        gc.setLineWidth(1.2);
        gc.strokeLine(w * 0.08, h * 0.78, w * 0.16, h * 0.70);
        gc.strokeLine(w * 0.55, h * 0.18, w * 0.62, h * 0.24);
        gc.strokeLine(w * 0.86, h * 0.60, w * 0.93, h * 0.52);
        gc.strokeOval(w * 0.47, h * 0.80, 34, 34);
        gc.setFill(Color.rgb(90, 55, 20, 0.30));
        gc.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 26));
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
        gc.fillText("AJ", w * 0.9, h * 0.9);
        gc.fillText("#", w * 0.07, h * 0.3);
    }

    /** Small ruler along the top edge for the classroom look. */
    private void drawRuler(GraphicsContext gc, double w) {
        gc.setFill(Color.rgb(250, 235, 160, 0.55));
        gc.fillRect(40, 10, w - 80, 22);
        gc.setStroke(Color.rgb(70, 50, 20, 0.7));
        gc.setLineWidth(1);
        for (int x = 40; x <= w - 40; x += 10) {
            double tick = (x - 40) % 50 == 0 ? 14 : 7;
            gc.strokeLine(x, 10, x, 10 + tick);
        }
    }

    private void drawMarkings(GraphicsContext gc, double w, double h) {
        gc.setStroke(Color.rgb(255, 255, 255, 0.35));
        gc.setLineWidth(3);
        gc.strokeLine(w / 2, 36, w / 2, h - 10);
        gc.strokeOval(w / 2 - 70, h / 2 - 70, 140, 140);
    }

    /** Dashed pen outline where each pen starts (and respawns). */
    private void drawStartMarkers(GraphicsContext gc, GameEngine engine) {
        for (Player player : engine.getPlayers()) {
            Pen pen = player.getPen();
            Vector2D spawn = pen.getSpawnPoint();
            Color color = Color.web(player.getColor().getHex());
            double half = pen.getHalfLength() + pen.getRadius();
            gc.save();
            gc.translate(spawn.getX(), spawn.getY());
            gc.rotate(Math.toDegrees(pen.getSpawnAngleValue()));
            gc.setStroke(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0.5));
            gc.setLineWidth(3);
            gc.setLineDashes(8, 7);
            gc.strokeRoundRect(-half - 8, -pen.getRadius() - 8, 2 * half + 16, 2 * pen.getRadius() + 16, 40, 40);
            gc.setLineDashes(null);
            gc.restore();
        }
    }
}
