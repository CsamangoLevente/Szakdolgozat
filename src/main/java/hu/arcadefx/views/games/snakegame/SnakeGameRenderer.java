package hu.arcadefx.views.games.snakegame;

import hu.arcadefx.models.games.snakegame.SnakeGameModel;
import hu.arcadefx.models.games.snakegame.Food;
import hu.arcadefx.models.games.snakegame.Tile;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.List;

public class SnakeGameRenderer {

    private final GraphicsContext gc;
    private final SnakeGameModel model;
    private final GameImages images;

    private final int tileSize;
    private final int width;
    private final int height;

    public SnakeGameRenderer(GraphicsContext gc, SnakeGameModel model, GameImages images) {

        this.gc = gc;
        this.model = model;
        this.images = images;

        tileSize = model.getTileSize();
        width = model.getWidth();
        height = model.getHeight();
    }

    public void render() {
        drawTiledBackground();
        drawFence();
        drawFood();
        drawSnake();
        if (model.isGameOver()) {
            drawGameOver();
        }
    }

    private void drawRotatedImage(Image image, double angle, double x, double y) {
        gc.save();
        gc.translate(x + tileSize / 2.0, y + tileSize / 2.0);
        gc.rotate(angle);
        gc.translate(-tileSize / 2.0, -tileSize / 2.0);
        gc.drawImage(image, 0, 0, tileSize, tileSize);
        gc.restore();
    }

    private void drawTiledBackground() {
        Image background = images.getBackgroundTile();
        int tileW = (int) background.getWidth();
        int tileH = (int) background.getHeight();
        for (int y = 0; y < height; y += tileH) {
            for (int x = 0; x < width; x += tileW) {
                gc.drawImage(background, x, y);
            }
        }
    }

    private void drawFence() {
        int tilesX = model.getTilesX();
        int tilesY = model.getTilesY();
        Image corner = images.getFenceCorner();
        Image straight = images.getFenceStraight();

        // Kerítéssarkok
        drawRotatedImage(corner, 0, 0, 0);
        drawRotatedImage(corner, 90, (tilesX - 1) * tileSize, 0);
        drawRotatedImage(corner, 180, (tilesX - 1) * tileSize, (tilesY - 1) * tileSize);
        drawRotatedImage(corner, 270, 0, (tilesY - 1) * tileSize);

        // Felső és alsó kerítés
        for (int x = 1; x < tilesX - 1; x++) {
            drawRotatedImage(straight, 90, x * tileSize, 0);
            drawRotatedImage(straight, 270, x * tileSize, (tilesY - 1) * tileSize);
        }

        // Bal és jobb oldali kerítés
        for (int y = 1; y < tilesY - 1; y++) {
            drawRotatedImage(straight, 0, 0, y * tileSize);
            drawRotatedImage(straight, 180, (tilesX - 1) * tileSize, y * tileSize);
        }
    }

    private void drawFood() {
        Food food = model.getFood();
        gc.drawImage(images.getAppleImage(), food.getX() * tileSize, food.getY() * tileSize, tileSize, tileSize);
    }

    private void drawSnake() {
        List<Tile> body = model.getSnake().getBody();
        drawHead(body);
        drawBody(body);
        drawTail(body);
    }

    private void drawHead(List<Tile> body) {
        Tile head = body.get(0);
        Tile neck = body.get(1);
        double angle = getEndAngle(head, neck);
        drawRotatedImage(images.getHeadImg(), angle, head.getX() * tileSize, head.getY() * tileSize);
    }

    private void drawBody(List<Tile> body) {
        for (int i = 1; i < body.size() - 1; i++) {
            Tile prev = body.get(i - 1);
            Tile curr = body.get(i);
            Tile next = body.get(i + 1);
            int dx1 = curr.getX() - prev.getX();
            int dy1 = curr.getY() - prev.getY();
            int dx2 = next.getX() - curr.getX();
            int dy2 = next.getY() - curr.getY();
            double x = curr.getX() * tileSize;
            double y = curr.getY() * tileSize;
            if (dx1 != dx2 || dy1 != dy2) {
                double angle = getCornerAngle(dx1, dy1, dx2, dy2);
                drawRotatedImage(images.getCornerImg(), angle, x, y);
            } else {
                double angle = dx1 != 0 ? 0 : 90;
                drawRotatedImage(images.getStraightImg(), angle, x, y);
            }
        }
    }

    private void drawTail(List<Tile> body) {
        Tile tail = body.get(body.size() - 1);
        Tile beforeTail = body.get(body.size() - 2);
        double angle = getEndAngle(tail, beforeTail);
        drawRotatedImage(images.getTailImg(), angle, tail.getX() * tileSize, tail.getY() * tileSize);
    }

    private double getEndAngle(Tile end, Tile neighbour) {
        if (end.getX() > neighbour.getX()) {
            return 270;
        }
        if (end.getX() < neighbour.getX()) {
            return 90;
        }
        if (end.getY() > neighbour.getY()) {
            return 0;
        }
        if (end.getY() < neighbour.getY()) {
            return 180;
        }
        return 0;
    }

    private double getCornerAngle(int dx1, int dy1, int dx2, int dy2) {
        if (dx1 == -1 && dy1 == 0 && dx2 == 0 && dy2 == 1) {
            return 0;
        }
        if (dx1 == 0 && dy1 == -1 && dx2 == -1 && dy2 == 0) {
            return 90;
        }
        if (dx1 == 1 && dy1 == 0 && dx2 == 0 && dy2 == -1) {
            return 180;
        }
        if (dx1 == 0 && dy1 == 1 && dx2 == 1 && dy2 == 0) {
            return 270;
        }
        return 0;
    }

    private void drawGameOver() {
        gc.setFill(Color.WHITE);
        gc.fillText("GAME OVER - nyomj egy gombot!", width / 2.0 - 80, height / 2.0);
    }
}