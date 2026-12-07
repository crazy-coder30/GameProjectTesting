package com.penfight.effect;

import com.penfight.model.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Text such as "-1" that floats upward and fades out. */
public class FloatingTextEffect extends Effect {

    private final Vector2D position;
    private final String text;
    private final Color color;

    public FloatingTextEffect(Vector2D position, String text, Color color) {
        super(1.1);
        this.position = position;
        this.text = text;
        this.color = color;
    }

    @Override
    public void render(GraphicsContext gc) {
        double p = getProgress();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 34));
        double y = position.getY() - 60 * p;
        gc.setFill(Color.rgb(0, 0, 0, 0.5 * (1 - p)));
        gc.fillText(text, position.getX() + 2, y + 2);
        gc.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), 1 - p));
        gc.fillText(text, position.getX(), y);
    }
}
