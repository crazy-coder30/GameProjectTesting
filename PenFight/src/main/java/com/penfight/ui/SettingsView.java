package com.penfight.ui;

import com.penfight.controller.GameController;
import com.penfight.core.GameSettings;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Slider;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Sound effects, music and volume. */
public class SettingsView implements View {

    private final StackPane root = new StackPane();

    public SettingsView(GameController controller) {
        GameSettings settings = controller.getSettings();

        CheckBox sound = new CheckBox("Sound effects");
        sound.setSelected(settings.isSoundOn());
        CheckBox music = new CheckBox("Background music");
        music.setSelected(settings.isMusicOn());
        Slider volume = new Slider(0, 1, settings.getVolume());
        volume.setMaxWidth(320);

        sound.setOnAction(e -> { settings.setSoundOn(sound.isSelected()); controller.onSettingsChanged(); });
        music.setOnAction(e -> { settings.setMusicOn(music.isSelected()); controller.onSettingsChanged(); });
        volume.valueProperty().addListener((obs, old, now) -> {
            settings.setVolume(now.doubleValue());
            controller.onSettingsChanged();
        });

        VBox panel = new VBox(18);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("wood-panel");
        panel.setMaxSize(520, 460);
        panel.getChildren().addAll(
                UiFactory.label("SETTINGS", "heading"),
                sound, music,
                UiFactory.label("Volume", "info-label"), volume,
                UiFactory.button("Back", controller::onBackToMenu));

        root.getStyleClass().add("menu-root");
        root.getChildren().add(panel);
    }

    @Override
    public Parent getRoot() { return root; }
}
