package com.penfight.ui;

import com.penfight.model.PenColor;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;

import java.util.EnumMap;
import java.util.Map;

/** Row of six colour buttons. One colour is always selected; one can be blocked. */
public class ColorSelector extends FlowPane {

    private final ToggleGroup group = new ToggleGroup();
    private final Map<PenColor, ToggleButton> buttons = new EnumMap<>(PenColor.class);
    private PenColor selected;
    private Runnable onChange = () -> { };

    public ColorSelector(PenColor initial) {
        setHgap(10);
        setVgap(10);
        for (PenColor color : PenColor.values()) {
            ToggleButton button = new ToggleButton();
            button.setGraphic(UiFactory.swatch(color, 15));
            button.getStyleClass().add("swatch");
            button.setUserData(color);
            button.setToggleGroup(group);
            button.setFocusTraversable(false);
            buttons.put(color, button);
            getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((observable, old, now) -> {
            if (now == null) {                       // clicking the selected colour again: keep it
                old.setSelected(true);
                return;
            }
            selected = (PenColor) now.getUserData();
            onChange.run();
        });
        buttons.get(initial).setSelected(true);
    }

    public PenColor getSelected() { return selected; }

    public void setOnChange(Runnable onChange) { this.onChange = onChange; }

    /** The colour already taken by the other player cannot be chosen here. */
    public void setBlockedColor(PenColor blocked) {
        buttons.forEach((color, button) -> button.setDisable(color == blocked));
    }
}
