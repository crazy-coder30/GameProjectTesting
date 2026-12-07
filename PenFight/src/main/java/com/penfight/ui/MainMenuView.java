package com.penfight.ui;

import com.penfight.controller.GameController;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Main menu: title and four buttons on a wooden tabletop background. */
public class MainMenuView implements View {

    private final StackPane root = new StackPane();

    public MainMenuView(GameController controller) {
        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("wood-panel");
        panel.setMaxSize(480, 560);

        panel.getChildren().addAll(
                UiFactory.label("PENFIGHT", "title"),
                UiFactory.label("push your rival's pen off the table!", "subtitle"),
                UiFactory.button("Play Game", controller::onPlay),
                UiFactory.button("How to Play", controller::onHowToPlay),
                UiFactory.button("Settings", controller::onSettings),
                UiFactory.button("Exit Game", controller::onExit));

        root.getStyleClass().add("menu-root");
        root.getChildren().add(panel);
    }

    @Override
    public Parent getRoot() { return root; }
}
