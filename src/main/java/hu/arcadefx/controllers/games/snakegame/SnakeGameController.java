package hu.arcadefx.controllers.games.snakegame;

import hu.arcadefx.models.games.snakegame.Direction;
import hu.arcadefx.models.games.snakegame.SnakeGameModel;
import hu.arcadefx.views.games.snakegame.SnakeGameRenderer;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

public class SnakeGameController {

    private static final long UPDATE_INTERVAL = 150_000_000L;

    private final SnakeGameModel model;
    private final SnakeGameRenderer renderer;

    private final AnimationTimer timer;

    private long lastUpdate = 0;

    public SnakeGameController(SnakeGameModel model, SnakeGameRenderer renderer) {
        this.model = model;
        this.renderer = renderer;
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastUpdate == 0) {
                    lastUpdate = now;
                    return;
                }
                if (now - lastUpdate >= UPDATE_INTERVAL) {
                    updateGame();
                    lastUpdate = now;
                }
            }
        };
    }

    public void startGameLoop() {
        lastUpdate = 0;
        renderer.render();
        timer.start();
    }

    public void stopGameLoop() {
        timer.stop();
    }

    private void updateGame() {
        model.update();
        renderer.render();
        if (model.isGameOver()) {
            stopGameLoop();
        }
    }

    public void handleKeyPress(KeyCode keyCode) {
        if (model.isGameOver()) {
            restartGame();
            return;
        }
        switch (keyCode) {
            case UP -> model.changeDirection(Direction.UP);
            case DOWN -> model.changeDirection(Direction.DOWN);
            case LEFT -> model.changeDirection(Direction.LEFT);
            case RIGHT -> model.changeDirection(Direction.RIGHT);
            default -> {
            }
        }
    }

    private void restartGame() {
        model.resetGame();
        startGameLoop();
    }
}