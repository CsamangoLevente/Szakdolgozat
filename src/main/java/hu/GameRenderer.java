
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
        if (gameState.getLives1() > 0) {
            drawGameObject(pacman);
        }
        if (gameState.getLives2() > 0) {
            drawGameObject(pacman2);
        }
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


    public void drawWaitingScreen() {
        graphics.setFill(Color.rgb(0, 0, 0, 0.75));
        graphics.fillRect(0, 0, boardWidth, boardHeight);

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 22));

        String message = "Varakozas a masodik jatekosra...";

        javafx.scene.text.Text text =
                new javafx.scene.text.Text(message);

        text.setFont(graphics.getFont());

        double textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                message,
                (boardWidth - textWidth) / 2,
                boardHeight / 2
        );
    }


    public void drawDisconnectedScreen() {
        graphics.setFill(Color.rgb(0, 0, 0, 0.75));
        graphics.fillRect(0, 0, boardWidth, boardHeight);

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 22));

        String message = "A masik jatekos lecsatlakozott!";

        javafx.scene.text.Text text =
                new javafx.scene.text.Text(message);

        text.setFont(graphics.getFont());

        double textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                message,
                (boardWidth - textWidth) / 2,
                boardHeight / 2
        );
    }



    public void drawWinScreen(int score) {
        graphics.setFill(Color.rgb(0, 0, 0, 0.75));
        graphics.fillRect(0, 0, boardWidth, boardHeight);

        graphics.setFill(Color.YELLOW);
        graphics.setFont(Font.font("Arial", 32));

        String message = "Győztetek!";

        javafx.scene.text.Text text =
                new javafx.scene.text.Text(message);

        text.setFont(graphics.getFont());

        double textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                message,
                (boardWidth - textWidth) / 2,
                boardHeight / 2
        );

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 22));

        String scoreMessage = "Végső pontszám: " + score;

        text.setText(scoreMessage);
        text.setFont(graphics.getFont());

        textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                scoreMessage,
                (boardWidth - textWidth) / 2,
                boardHeight / 2 + 40
        );
    }



    public void drawLoseScreen(int score) {
        graphics.setFill(Color.rgb(0, 0, 0, 0.75));
        graphics.fillRect(0, 0, boardWidth, boardHeight);

        graphics.setFill(Color.RED);
        graphics.setFont(Font.font("Arial", 32));

        String message = "Vesztettetek!";

        javafx.scene.text.Text text =
                new javafx.scene.text.Text(message);

        text.setFont(graphics.getFont());

        double textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                message,
                (boardWidth - textWidth) / 2,
                boardHeight / 2
        );

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 22));

        String scoreMessage = "Végső pontszám: " + score;

        text.setText(scoreMessage);
        text.setFont(graphics.getFont());

        textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                scoreMessage,
                (boardWidth - textWidth) / 2,
                boardHeight / 2 + 40
        );
    }



    public void drawRestartMessage(boolean restartRequested) {
        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Arial", 18));

        String message;

        if (restartRequested) {
            message = "Várakozás a másik játékosra...";
        } else {
            message = "Mindkét játékos nyomja meg az R billentyűt!";
        }

        javafx.scene.text.Text text =
                new javafx.scene.text.Text(message);

        text.setFont(graphics.getFont());

        double textWidth = text.getLayoutBounds().getWidth();

        graphics.fillText(
                message,
                (boardWidth - textWidth) / 2,
                boardHeight / 2 + 80
        );
    }



}
