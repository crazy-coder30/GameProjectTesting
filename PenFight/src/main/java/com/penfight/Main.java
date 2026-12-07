package com.penfight;

import com.penfight.core.Game;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX entry point. Run with: mvnd javafx:run */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Game game = new Game(stage);
        game.showMainMenu();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
