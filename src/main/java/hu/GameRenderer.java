
package hu;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Collection;

public class GameRenderer {

    private final GraphicsContext graphics;
    private final int boardWidth;
    private final int boardHeight;
    private final int tileSize;

    public GameRenderer(GraphicsContext graphics, int boardWidth, int boardHeight, int tileSize) {
        this.graphics = graphics;
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        this.tileSize = tileSize;
    }


    public void draw(PacMan pacman, PacMan pacman2, Collection<Ghost> ghosts, Collection<GameObject> walls, Food food, GameState gameState) {
        drawBackground();
        drawGameObject(pacman);
        drawGameObject(pacman2);
        for (Ghost ghost : ghosts) {
            drawGameObject(ghost);
        }
        for (GameObject wall : walls) {
            drawGameObject(wall);
        }
        drawFood(food);
        drawHud(gameState);
    }


    private void drawBackground() {
        graphics.setFill(Color.BLACK);
        graphics.fillRect(0, 0, boardWidth, boardHeight);
    }


    private void drawGameObject(GameObject object) {
        if (object == null || object.getImage() == null) {
            return;
        }
        graphics.drawImage(object.getImage(), object.getX(), object.getY(), object.getWidth(), object.getHeight());
    }


    private void drawFood(Food food) {
        graphics.setFill(Color.WHITE);
        for (GameObject item : food.getFoods()) {
            graphics.fillRect(item.getX(), item.getY(), item.getWidth(), item.getHeight());
        }
    }


    private void drawHud(GameState gameState) {
        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 18));
        if (gameState.isGameOver()) {
            graphics.fillText("Game Over: " + gameState.getScore(), tileSize / 2.0, tileSize * 0.8);
        } else {
            graphics.fillText("P1: x" + gameState.getLives1() + " P2: x" + gameState.getLives2() + " Score: " + gameState.getScore(), tileSize / 2.0, tileSize * 0.8);
        }
    }
}
