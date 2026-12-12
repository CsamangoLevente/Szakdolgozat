package hu.client.view;

import hu.client.model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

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

    public void draw(GameModel gameModel) {
        GameState gameState = gameModel.getGameState();
        drawBackground();
        if (gameState.getLives1() > 0) {
            drawGameObject(gameModel.getPacman());
        }
        if (gameState.getLives2() > 0) {
            drawGameObject(gameModel.getPacman2());
        }
        for (Ghost ghost : gameModel.getGhosts()) {
            drawGameObject(ghost);
        }
        for (GameObject wall : gameModel.getWalls()) {
            drawGameObject(wall);
        }
        drawFood(gameModel.getFood());
        drawHud(gameState);
    }

    public void drawScreen(ScreenState screenState, int score, boolean restartRequested) {
        switch (screenState) {
            case SERVER_FULL -> drawConnectionErrorScreen("A szerver megtelt!");
            case CONNECTION_FAILED -> drawConnectionErrorScreen("Nem sikerült csatlakozni a szerverhez!");
            case SERVER_DISCONNECTED -> drawServerDisconnectedScreen();
            case PLAYER_DISCONNECTED -> drawDisconnectedScreen();
            case GAME_WON -> drawWinScreen(score);
            case GAME_OVER -> drawLoseScreen(score);
            case WAITING -> drawWaitingScreen();
            case PLAYING -> {
                // Nincs szükség külön állapotképernyőre.
            }
        }
        if (screenState == ScreenState.GAME_WON || screenState == ScreenState.GAME_OVER) {
            drawRestartMessage(restartRequested);
        }
    }


    private void drawOverlay() {
        graphics.setFill(Color.rgb(0, 0, 0, 0.75));
        graphics.fillRect(0, 0, boardWidth, boardHeight);
    }

    private void drawCenteredText(String message, Color color, int fontSize, double y) {
        graphics.setFill(color);
        graphics.setFont(Font.font("Arial", fontSize));
        Text text = new Text(message);
        text.setFont(graphics.getFont());
        double textWidth = text.getLayoutBounds().getWidth();
        graphics.fillText(message, (boardWidth - textWidth) / 2, y);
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
        String message;
        if (gameState.isGameOver()) {
            message = "Game Over: " + gameState.getScore();
        } else {
            message = "P1: x" + gameState.getLives1() + " P2: x" + gameState.getLives2() + " Score: " + gameState.getScore();
        }
        graphics.fillText(message, tileSize / 2.0, tileSize * 0.8);
    }

    private void drawResultScreen(String message, Color color, int score) {
        drawOverlay();
        drawCenteredText(message, color, 32, boardHeight / 2);
        drawCenteredText("Végső pontszám: " + score, Color.WHITE, 22, boardHeight / 2 + 40);
    }

    private void drawWaitingScreen() {
        drawOverlay();
        drawCenteredText("Varakozas a masodik jatekosra...", Color.WHITE, 22, boardHeight / 2);
    }

    private void drawDisconnectedScreen() {
        drawOverlay();
        drawCenteredText("A masik jatekos lecsatlakozott!", Color.WHITE, 22, boardHeight / 2);
    }

    private void drawServerDisconnectedScreen() {
        drawConnectionErrorScreen("A szerverkapcsolat megszakadt!");
    }

    private void drawWinScreen(int score) {
        drawResultScreen("Győztetek!", Color.YELLOW, score);
    }

    private void drawLoseScreen(int score) {
        drawResultScreen("Vesztettetek!", Color.RED, score);
    }

    private void drawRestartMessage(boolean restartRequested) {
        String message = restartRequested ? "Várakozás a másik játékosra..." : "Mindkét játékos nyomja meg az R billentyűt!";
        drawCenteredText(message, Color.WHITE, 18, boardHeight / 2 + 80);
    }

    private void drawConnectionErrorScreen(String message) {
        drawOverlay();
        drawCenteredText(message, Color.RED, 24, boardHeight / 2);
    }

}
