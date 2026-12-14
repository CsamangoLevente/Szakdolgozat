package hu.arcadefx.views.games.pacman;

import hu.arcadefx.controllers.games.pacman.GameController;
import hu.arcadefx.models.games.pacman.GameModel;
import hu.arcadefx.models.games.pacman.GameState;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;

public class PacManGame extends Pane {

    private final GameModel gameModel = new GameModel();
    private final GameController gameController;

    private final int TILE_SIZE = gameModel.getTileSize();
    private final int BOARD_WIDTH = gameModel.getBoardWidth();
    private final int BOARD_HEIGHT = gameModel.getBoardHeight();

    private final Canvas canvas = new Canvas(BOARD_WIDTH, BOARD_HEIGHT);

    private final GameRenderer renderer = new GameRenderer(canvas.getGraphicsContext2D(), BOARD_WIDTH, BOARD_HEIGHT, TILE_SIZE);

    private final GameState gameState = gameModel.getGameState();

    public PacManGame() {

        // JavaFX felület beállítása
        setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMinSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMaxSize(BOARD_WIDTH, BOARD_HEIGHT);
        setFocusTraversable(true);
        getChildren().add(canvas);

        // Képek betöltése
        GameImages gameImages = new GameImages();

        // Controller létrehozása
        gameController = new GameController(gameModel, this, gameImages);

        // Pálya és játékobjektumok inicializálása
        gameController.initializeGame();

        // Billentyűzetkezelés
        gameController.setupInput();

        // Kezdőállapot kirajzolása
        renderGame();

        // A kapcsolat elindítása
        gameController.connectToServer();
    }

    public int getBoardWidth() {
        return BOARD_WIDTH;
    }

    public int getBoardHeight() {
        return BOARD_HEIGHT;
    }

    public void renderGame() {
        renderer.draw(gameModel);
        renderer.drawScreen(gameController.getScreenState(), gameState.getScore(), gameController.isRestartRequested());
    }

    public void closeGame() {
        gameController.disconnectFromServer();
    }
}
