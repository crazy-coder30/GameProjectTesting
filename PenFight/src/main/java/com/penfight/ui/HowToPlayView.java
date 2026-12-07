package com.penfight.ui;

import com.penfight.controller.GameController;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Rules and mouse controls. */
public class HowToPlayView implements View {

    private final StackPane root = new StackPane();

    public HowToPlayView(GameController controller) {
        VBox panel = new VBox(9);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.getStyleClass().add("wood-panel");
        panel.setMaxSize(820, 660);

        panel.getChildren().addAll(
                UiFactory.label("HOW TO PLAY", "heading"),
                UiFactory.label("Goal: push the other pen completely off the table and keep yours on it.", "info-label"),
                UiFactory.label("Players take turns, one shot each. Only the player whose turn it is can touch their pen.", "info-label"),
                UiFactory.label("SHOOT: press the mouse on ANY part of your pen, drag BACKWARD (away from where you want to go) "
                        + "and release. The pen flies the opposite way. A longer drag = more power (max 140 px).", "controls-label"),
                UiFactory.label("An arrow, a dotted line and a power meter show direction and strength while you drag. "
                        + "Right click cancels the aim.", "info-label"),
                UiFactory.label("TIMER: you have 10 seconds per turn. If you do not shoot in time your turn is skipped.", "controls-label"),
                UiFactory.label("The next turn starts only when every pen has stopped moving.", "info-label"),
                UiFactory.label("Every player starts with 5 points. Each time your pen leaves the table you lose 1 point "
                        + "(never below 0) and it respawns at its start with a short protection.", "info-label"),
                UiFactory.label("When the match time runs out, the player with the most points wins. Equal points = draw.", "info-label"),
                UiFactory.label("P or ESC = pause / resume during a match", "controls-label"),
                UiFactory.button("Back", controller::onBackToMenu));
        panel.getChildren().forEach(node -> {
            if (node instanceof Label label) {
                label.setWrapText(true);
            }
        });

        root.getStyleClass().add("menu-root");
        root.getChildren().add(panel);
    }

    @Override
    public Parent getRoot() { return root; }
}
