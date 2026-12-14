package hu.arcadefx.views.games.snakegame;

import hu.arcadefx.controllers.games.snakegame.SnakeGameController;
import hu.arcadefx.models.games.snakegame.SnakeGameModel;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

public class SnakeGame extends Pane {

    private final SnakeGameController controller;

    public SnakeGame(int width, int height) {
        SnakeGameModel model = new SnakeGameModel(width, height);
        Canvas canvas = new Canvas(model.getWidth(), model.getHeight());
        GameImages images = new GameImages();
        SnakeGameRenderer renderer = new SnakeGameRenderer(canvas.getGraphicsContext2D(), model, images);
        controller = new SnakeGameController(model, renderer);
        setPrefSize(model.getWidth(), model.getHeight());
        setFocusTraversable(true);
        getChildren().add(canvas);
        controller.startGameLoop();
    }

    public void handleKeyPress(KeyCode keyCode) {
        controller.handleKeyPress(keyCode);
    }

    public void closeGame() {
        controller.stopGameLoop();
    }
}