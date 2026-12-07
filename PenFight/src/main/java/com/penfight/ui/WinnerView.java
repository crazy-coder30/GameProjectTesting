package com.penfight.ui;

import com.penfight.controller.GameController;
import com.penfight.core.GameResult;
import com.penfight.model.Player;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Victory or draw screen with final scores, Rematch and Main Menu. */
public class WinnerView implements View {

    private final StackPane root = new StackPane();

    public WinnerView(GameController controller, GameResult result) {
        Label headline = UiFactory.label(result.getHeadline(), result.isDraw() ? "headline-draw" : "headline-win");

        Label winnerLine = result.getWinner()
                .map(winner -> {
                    Label label = UiFactory.label("Winner: " + winner.getName(), "winner-name");
                    label.setGraphic(UiFactory.swatch(winner.getColor(), 14));
                    label.setGraphicTextGap(10);
                    return label;
                })
                .orElseGet(() -> UiFactory.label("Nobody wins this time", "winner-name"));

        HBox scores = new HBox(24,
                scoreBox(result.getFirst(), result.getFirstScore()),
                UiFactory.label(":", "hud-score"),
                scoreBox(result.getSecond(), result.getSecondScore()));
        scores.setAlignment(Pos.CENTER);

        HBox buttons = new HBox(20,
                UiFactory.button("Rematch", controller::onRematch),
                UiFactory.button("Main Menu", controller::onMainMenu));
        buttons.setAlignment(Pos.CENTER);

        VBox panel = new VBox(20, headline, winnerLine,
                UiFactory.label("FINAL SCORE", "hud-caption"), scores, buttons);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("wood-panel");
        panel.setMaxSize(640, 520);

        root.getStyleClass().add("menu-root");
        root.getChildren().add(panel);
    }

    private VBox scoreBox(Player player, int score) {
        Label name = UiFactory.label(player.getName(), "hud-name");
        name.setGraphic(UiFactory.swatch(player.getColor(), 9));
        name.setGraphicTextGap(8);
        VBox box = new VBox(4, name, UiFactory.label(String.valueOf(score), "hud-score"));
        box.setAlignment(Pos.CENTER);
        return box;
    }

    @Override
    public Parent getRoot() { return root; }
}
