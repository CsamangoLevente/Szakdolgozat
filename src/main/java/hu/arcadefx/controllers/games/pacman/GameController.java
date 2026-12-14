package hu.arcadefx.controllers.games.pacman;

import hu.arcadefx.models.games.pacman.Direction;
import hu.arcadefx.models.games.pacman.GameModel;
import hu.arcadefx.models.games.pacman.GameState;
import hu.arcadefx.models.games.pacman.GhostType;
import hu.arcadefx.network.pacman.GameClient;
import hu.arcadefx.views.games.pacman.GameImages;
import hu.arcadefx.views.games.pacman.PacManGame;
import hu.arcadefx.views.games.pacman.ScreenState;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;

import java.io.IOException;

public class GameController {

    private final GameModel gameModel;
    private final PacManGame pacManGame;

    private final GameImages gameImages;

    private volatile GameClient gameClient;

    private volatile boolean closed = false;

    private boolean playerDisconnected = false;
    private boolean serverDisconnected = false;
    private boolean connectionFailed = false;
    private boolean serverFull = false;

    private boolean restartRequested = false;

    public GameController(GameModel gameModel, PacManGame pacManGame, GameImages gameImages) {
        this.gameModel = gameModel;
        this.pacManGame = pacManGame;
        this.gameImages = gameImages;
    }

    public void initializeGame() {
        gameModel.loadMap(gameImages);
        gameModel.resetPositions();
    }

    public void connectToServer() {
        Thread connectionThread = new Thread(() -> {
            try {
                if (closed) {
                    return;
                }
                GameClient client = new GameClient();
                client.setGameController(this);
                client.connect();
                gameClient = client;
                if (closed) {
                    client.disconnect();
                    gameClient = null;
                    return;
                }
                System.out.println("Pac-Man sikeresen csatlakozott a szerverhez!");
            } catch (IOException e) {
                System.err.println("Nem sikerült csatlakozni: " + e.getMessage());
                Platform.runLater(() -> {
                    if (!closed) {
                        connectionFailed();
                    }
                });
            }
        });
        connectionThread.setDaemon(true);
        connectionThread.start();
    }

    public void setupInput() {
        pacManGame.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.R) {
                requestRestart();
                return;
            }
            Direction newDirection = switch (e.getCode()) {
                case UP, W -> Direction.UP;
                case DOWN, S -> Direction.DOWN;
                case LEFT, A -> Direction.LEFT;
                case RIGHT, D -> Direction.RIGHT;
                default -> null;
            };
            if (newDirection == null) {
                return;
            }
            GameState gameState = gameModel.getGameState();
            if (gameModel.isGameStarted() && !gameState.isGameOver()) {
                sendPlayerDirection(newDirection);
            }
        });
    }

    private void sendPlayerDirection(Direction direction) {
        GameClient client = gameClient;
        if (client != null && client.getPlayerId() != 0 && direction != null) {
            client.sendDirection(direction);
        }
    }

    private void requestRestart() {
        GameClient client = gameClient;
        GameState gameState = gameModel.getGameState();
        if ((gameState.isGameOver() || gameState.isGameWon()) && !restartRequested && !playerDisconnected && client != null && client.getPlayerId() != 0) {
            restartRequested = true;
            client.sendRestart();
            pacManGame.renderGame();
        }
    }

    public void updatePlayerPosition(int playerId, int x, int y, Direction direction) {
        gameModel.updatePlayerPosition(playerId, x, y, direction);
        pacManGame.renderGame();
    }

    public void updateGhostPosition(GhostType type, int x, int y, Direction direction) {
        gameModel.updateGhostPosition(type, x, y, direction);
        pacManGame.renderGame();
    }

    public void updateFood(int row, int col, int score) {
        gameModel.updateFood(row, col, score);
        pacManGame.renderGame();
    }

    public void updateLives(int playerId, int lives) {
        gameModel.updateLives(playerId, lives);
        pacManGame.renderGame();
    }

    public void startGame() {
        playerDisconnected = false;
        gameModel.startGame();
        System.out.println("Mindkét játékos csatlakozott. A játék elindult!");
        pacManGame.renderGame();
    }

    public void winGame(int score) {
        gameModel.winGame(score);
        System.out.println("Győztetek!");
        System.out.println("Végső pontszám: " + score);
        pacManGame.renderGame();
    }

    public void loseGame(int score) {
        gameModel.loseGame(score);
        System.out.println("Vesztettetek!");
        System.out.println("Végső pontszám: " + score);
        pacManGame.renderGame();
    }

    public void resetGame() {
        System.out.println("Kliens játékállapotának visszaállítása...");
        playerDisconnected = false;
        restartRequested = false;
        gameModel.resetGame(gameImages);
        pacManGame.renderGame();
        System.out.println("A kliens játékállapota visszaállítva!");
    }


    public void playerDisconnected(int playerId) {
        gameModel.pauseGame();
        playerDisconnected = true;
        System.out.println("A(z) " + playerId + ". játékos lecsatlakozott.");
        pacManGame.renderGame();
    }

    public void serverDisconnected() {
        gameModel.pauseGame();
        serverDisconnected = true;
        restartRequested = false;
        System.out.println("A szerverkapcsolat megszakadt!");
        pacManGame.renderGame();
    }

    public void connectionFailed() {
        gameModel.pauseGame();
        connectionFailed = true;
        pacManGame.renderGame();
    }

    public void serverFull() {
        gameModel.pauseGame();
        serverFull = true;
        pacManGame.renderGame();
    }

    public void disconnectFromServer() {
        closed = true;
        GameClient client = gameClient;
        if (client != null) {
            client.disconnect();
            gameClient = null;
        }
    }

    public ScreenState getScreenState() {
        GameState gameState = gameModel.getGameState();
        if (serverFull) {
            return ScreenState.SERVER_FULL;
        }
        if (connectionFailed) {
            return ScreenState.CONNECTION_FAILED;
        }
        if (serverDisconnected) {
            return ScreenState.SERVER_DISCONNECTED;
        }
        if (playerDisconnected) {
            return ScreenState.PLAYER_DISCONNECTED;
        }
        if (gameState.isGameWon()) {
            return ScreenState.GAME_WON;
        }
        if (gameState.isGameOver()) {
            return ScreenState.GAME_OVER;
        }
        if (!gameModel.isGameStarted()) {
            return ScreenState.WAITING;
        }
        return ScreenState.PLAYING;
    }

    public boolean isRestartRequested() {
        return restartRequested;
    }
}