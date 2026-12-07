package com.penfight.ui;

import com.penfight.controller.GameController;
import com.penfight.core.GameSettings;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Choose the match length (3 to 15 minutes) and start. */
public class GameSetupView implements View {

    private final StackPane root = new StackPane();

    public GameSetupView(GameController controller) {
        GameSettings settings = controller.getSettings();

        ComboBox<Integer> duration = new ComboBox<>();
        for (int minutes = GameSettings.MIN_MINUTES; minutes <= GameSettings.MAX_MINUTES; minutes++) {
            duration.getItems().add(minutes);
        }
        duration.setConverter(new StringConverter<>() {
            @Override public String toString(Integer minutes) {
                return minutes == null ? "" : minutes + (minutes == 1 ? " minute" : " minutes");
            }
            @Override public Integer fromString(String text) { return null; }
        });
        duration.setValue(settings.getDurationMinutes());

        HBox versus = new HBox(16,
                UiFactory.swatch(settings.getPlayer1().color(), 14),
                UiFactory.label(settings.getPlayer1().name(), "subheading"),
                UiFactory.label("VS", "info-label"),
                UiFactory.label(settings.getPlayer2().name(), "subheading"),
                UiFactory.swatch(settings.getPlayer2().color(), 14));
        versus.setAlignment(Pos.CENTER);

        HBox buttons = new HBox(20,
                UiFactory.button("Back", controller::onBackToPlayerSetup),
                UiFactory.button("Start Match", () -> controller.onStartMatch(duration.getValue())));
        buttons.setAlignment(Pos.CENTER);

        VBox panel = new VBox(22,
                UiFactory.label("MATCH SETUP", "heading"),
                versus,
                UiFactory.label("Match duration", "info-label"),
                duration,
                buttons);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("wood-panel");
        panel.setMaxSize(560, 480);

        root.getStyleClass().add("menu-root");
        root.getChildren().add(panel);
    }

    @Override
    public Parent getRoot() { return root; }
}
