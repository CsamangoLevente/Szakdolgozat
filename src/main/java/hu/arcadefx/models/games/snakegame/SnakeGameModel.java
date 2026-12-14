package hu.arcadefx.models.games.snakegame;

import java.util.Random;

public class SnakeGameModel {

    private final int tileSize = 25;

    private final int width;
    private final int height;

    private final Snake snake;
    private final Food food;

    private final Random rnd = new Random();

    private boolean gameOver;

    public SnakeGameModel(int width, int height) {
        if (width % tileSize != 0 || height % tileSize != 0 || width / tileSize < 7 || height / tileSize < 7) {
            throw new IllegalArgumentException("Érvénytelen pályaméret!");
        }
        this.width = width;
        this.height = height;
        snake = new Snake();
        food = new Food(new Tile(1, 1));
        resetGame();
    }

    public void resetGame() {
        snake.reset();
        placeFood();
        gameOver = false;
    }

    private void placeFood() {
        int foodX = rnd.nextInt(getTilesX() - 2) + 1;
        int foodY = rnd.nextInt(getTilesY() - 2) + 1;
        food.setPosition(new Tile(foodX, foodY));
    }

    public void changeDirection(Direction direction) {
        if (!gameOver) {
            snake.changeDirection(direction);
        }
    }

    public void update() {
        if (gameOver) {
            return;
        }
        Tile nextHead = snake.getNextHead();
        if (hitsWall(nextHead) || hitsSnake(nextHead)) {
            gameOver = true;
            return;
        }
        boolean grow = food.isAt(nextHead);
        snake.move(grow);
        if (grow) {
            placeFood();
        }
    }

    private boolean hitsWall(Tile tile) {
        return tile.getX() <= 0 || tile.getX() >= getTilesX() - 1 || tile.getY() <= 0 || tile.getY() >= getTilesY() - 1;
    }

    private boolean hitsSnake(Tile tile) {
        return snake.contains(tile);
    }

    public int getTileSize() {
        return tileSize;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getTilesX() {
        return width / tileSize;
    }

    public int getTilesY() {
        return height / tileSize;
    }

    public Snake getSnake() {
        return snake;
    }

    public Food getFood() {
        return food;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}