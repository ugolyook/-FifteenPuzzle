package com.sveta.game;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Application extends javafx.application.Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                Application.class.getResource("/com.sveta.game/game.fxml"));

        Scene scene = new Scene(loader.load(), 600,  400);

        stage.setTitle("Start the game!");
        stage.setScene(scene);
        stage.show();
    }
}
