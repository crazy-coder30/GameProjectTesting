package com.penfight.ui;

import com.penfight.model.PenColor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** Small helpers so every screen builds buttons and labels the same way. */
public final class UiFactory {

    private UiFactory() { }

    public static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("arcade-button");
        button.setOnAction(event -> action.run());
        return button;
    }

    public static Label label(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        if (styleClass.equals("title") || styleClass.startsWith("headline") || styleClass.startsWith("hud-")) {
            label.setMinWidth(Region.USE_PREF_SIZE);        // big texts must never be cut with "..."
        }
        return label;
    }

    public static Color toColor(PenColor color) {
        return Color.web(color.getHex());
    }

    public static Circle swatch(PenColor color, double radius) {
        Circle circle = new Circle(radius, toColor(color));
        circle.setStroke(toColor(color).darker().darker());
        circle.setStrokeWidth(2);
        return circle;
    }
}
