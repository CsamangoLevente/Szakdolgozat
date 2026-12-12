package hu.client;

import hu.client.view.PacManGame;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;


public class App extends Application {

    @Override
    public void start(Stage stage) {
        PacManGame pacmanGame = new PacManGame();
        Scene scene = new Scene(pacmanGame, pacmanGame.getBoardWidth(), pacmanGame.getBoardHeight());
        stage.setTitle("Pac Man");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.show();
        Platform.runLater(pacmanGame::requestFocus);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
