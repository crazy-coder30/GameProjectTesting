package com.penfight.ui;

import com.penfight.controller.GameController;
import com.penfight.core.GameSettings;
import com.penfight.model.PenColor;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Both players choose a name and a pen colour. The same colour cannot be taken twice. */
public class PlayerSetupView implements View {

    private static final int MAX_NAME_LENGTH = 12;

    private final StackPane root = new StackPane();
    private final TextField name1 = nameField();
    private final TextField name2 = nameField();
    private final ColorSelector colors1;
    private final ColorSelector colors2;

    public PlayerSetupView(GameController controller) {
        GameSettings settings = controller.getSettings();
        name1.setText(settings.getPlayer1().name());
        name2.setText(settings.getPlayer2().name());
        colors1 = new ColorSelector(settings.getPlayer1().color());
        colors2 = new ColorSelector(settings.getPlayer2().color());

        // each selector blocks the colour chosen by the other player
        colors1.setOnChange(() -> colors2.setBlockedColor(colors1.getSelected()));
        colors2.setOnChange(() -> colors1.setBlockedColor(colors2.getSelected()));
        colors2.setBlockedColor(colors1.getSelected());
        colors1.setBlockedColor(colors2.getSelected());

        HBox panels = new HBox(30,
                playerPanel("PLAYER 1", name1, colors1, "Plays first"),
                playerPanel("PLAYER 2", name2, colors2, "Plays second"));
        panels.setAlignment(Pos.CENTER);

        HBox buttons = new HBox(20,
                UiFactory.button("Back", controller::onBackToMenu),
                UiFactory.button("Next", () -> controller.onPlayersConfirmed(
                        name1.getText(), colors1.getSelected(), name2.getText(), colors2.getSelected())));
        buttons.setAlignment(Pos.CENTER);

        VBox content = new VBox(24, UiFactory.label("PLAYER SETUP", "heading"), panels, buttons);
        content.setAlignment(Pos.CENTER);
        content.getStyleClass().add("wood-panel");
        content.setMaxSize(900, 560);

        root.getStyleClass().add("menu-root");
        root.getChildren().add(content);
    }

    private static TextField nameField() {
        TextField field = new TextField();
        field.setMaxWidth(260);
        field.setPromptText("Name");
        field.textProperty().addListener((obs, old, now) -> {
            if (now != null && now.length() > MAX_NAME_LENGTH) {
                field.setText(old);
            }
        });
        return field;
    }

    private VBox playerPanel(String title, TextField name, ColorSelector colors, String turnText) {
        colors.setPrefWrapLength(310);
        VBox box = new VBox(12,
                UiFactory.label(title, "subheading"),
                UiFactory.label("Name", "info-label"), name,
                UiFactory.label("Pen colour", "info-label"), colors,
                UiFactory.label(turnText + "  |  Controls: mouse drag & release", "controls-label"));
        box.setAlignment(Pos.TOP_LEFT);
        box.getStyleClass().add("inner-panel");
        box.setPrefWidth(340);
        return box;
    }

    @Override
    public Parent getRoot() { return root; }

    @Override
    public void onShow() { name1.requestFocus(); }
}
