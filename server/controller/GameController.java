package hu.server.controller;

import hu.common.model.Direction;
import hu.server.model.*;
import hu.server.network.ClientHandler;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameController {

    private final GameModel gameModel;

    private final CollisionManager collisionManager;

    private final GhostAI ghostAI;

    private final PlayerPosition player1;
    private final PlayerPosition player2;

    private final int tileSize;
    private final int playerSpeed;
    private final int ghostSpeed;
    private final int gameLoopInterval;

    private final Object gameLock;
    private ScheduledExecutorService gameLoop;

    public GameController(GameModel gameModel, CollisionManager collisionManager, GhostAI ghostAI, int tileSize, int playerSpeed, int ghostSpeed, int gameLoopInterval, Object gameLock) {
        this.gameModel = gameModel;
        this.collisionManager = collisionManager;
        this.ghostAI = ghostAI;
        this.tileSize = tileSize;
        this.playerSpeed = playerSpeed;
        this.ghostSpeed = ghostSpeed;
        this.gameLoopInterval = gameLoopInterval;
        this.gameLock = gameLock;
        this.player1 = gameModel.getPlayerPosition(1);
        this.player2 = gameModel.getPlayerPosition(2);
    }

    private void movePlayer(PlayerPosition position) {
        if (position.getLives() <= 0) {
            return;
        }
        Direction direction = position.getDirection();
        Direction requestedDirection = position.getRequestedDirection();
        if (requestedDirection != null) {
            int requestedX = position.getX() + requestedDirection.getDx() * playerSpeed;
            int requestedY = position.getY() + requestedDirection.getDy() * playerSpeed;
            if (!collisionManager.hasCollision(requestedX, requestedY)) {
                position.setDirection(requestedDirection);
                direction = requestedDirection;
            }
        }
        if (direction == null) {
            return;
        }
        int newX = position.getX() + direction.getDx() * playerSpeed;
        int newY = position.getY() + direction.getDy() * playerSpeed;
        if (!collisionManager.hasCollision(newX, newY)) {
            position.setPosition(newX, newY);
            ClientHandler.broadcastPosition(position.getPlayerId(), newX, newY, direction);
        }
    }

    private void moveGhosts() {
        for (GhostPosition ghost : gameModel.getGhosts()) {
            int x = ghost.getX();
            int y = ghost.getY();
            Direction direction = ghost.getDirection();
            if (x % tileSize == 0 && y % tileSize == 0) {
                direction = ghostAI.chooseGhostDirection(ghost, player1, player2);
                ghost.setDirection(direction);
            }
            if (direction != null) {
                int nextX = x + direction.getDx() * ghostSpeed;
                int nextY = y + direction.getDy() * ghostSpeed;
                if (!collisionManager.hasCollision(nextX, nextY)) {
                    ghost.setPosition(nextX, nextY);
                }
                ClientHandler.broadcastGhost(ghost);
            }
        }
    }

    private void eatFood(PlayerPosition player) {
        List<GameModel.FoodResult> results = gameModel.eatFood(player);
        for (GameModel.FoodResult result : results) {
            ClientHandler.broadcastFood(result.row(), result.col(), result.score());
        }
    }

    private void handleGhostCollision(PlayerPosition player) {
        if (player.getLives() <= 0 || player.isInvulnerable()) {
            return;
        }
        if (collisionManager.checkGhostCollision(player, gameModel.getGhosts())) {
            player.loseLife();
            ClientHandler.broadcastLives(player.getPlayerId(), player.getLives());
            System.out.println(player.getPlayerId() + ". játékos életet vesztett! " + "Hátralévő életek: " + player.getLives());
            gameModel.resetPlayerPosition(player);
            ClientHandler.broadcastPosition(player.getPlayerId(), player.getX(), player.getY(), Direction.RIGHT);
        }
    }

    private void endGame() {
        if (!gameModel.isGameStarted()) {
            return;
        }
        gameModel.stopGame();
        ClientHandler.broadcastGameOver(gameModel.getScore());
        System.out.println("GAME OVER!");
        System.out.println("Végső közös pontszám: " + gameModel.getScore());
    }

    private void winGame() {
        if (!gameModel.isGameStarted()) {
            return;
        }
        gameModel.stopGame();
        ClientHandler.broadcastWin(gameModel.getScore());
        System.out.println("A játékosok győztek!");
    }

    public void requestMovement(int playerId, Direction direction) {
        PlayerPosition position = gameModel.getPlayerPosition(playerId);
        if (position == null) {
            return;
        }
        position.setRequestedDirection(direction);
    }

    public void requestRestart(int playerId) {
        if (!gameModel.setPlayerReady(playerId)) {
            return;
        }
        System.out.println("Az " + playerId + ". játékos készen áll az újraindításra.");
        if (gameModel.arePlayersReady()) {
            System.out.println("Mindkét játékos készen áll!");
            restartGame();
        }
    }

    private void restartGame() {
        System.out.println("Játék újraindítása...");
        gameModel.resetGame();
        System.out.println("Szellemek betöltve: " + gameModel.getGhosts().size());
        // Mindkét kliens játékállapotának visszaállítása
        ClientHandler.broadcastReset();
        // Kezdőpozíciók szinkronizálása
        ClientHandler.broadcastPosition(1, player1.getX(), player1.getY(), Direction.RIGHT);
        ClientHandler.broadcastPosition(2, player2.getX(), player2.getY(), Direction.RIGHT);
        // Új játék indítása
        gameModel.startGame();
        ClientHandler.broadcastStart();
        System.out.println("A játék sikeresen újraindult!");
    }

    public void checkPlayers() {
        if (gameModel.isGameStarted()) {
            return;
        }
        if (ClientHandler.areClientsReady()) {
            System.out.println("Mindkét játékos csatlakozott!");
            restartGame();
        }
    }

    public void playerDisconnected(int playerId) {
        System.out.println("A(z) " + playerId + ". játékos kilépett.");
        gameModel.playerDisconnected();
        ClientHandler.broadcastDisconnected(playerId);
        System.out.println("A játék leállt, mert egy játékos lecsatlakozott.");
    }

    //létrehozza és elindítja az 50 milliszekundumonként futó ütemezést.
    public void setupGameLoop() {
        synchronized (gameLock) {
            if (gameLoop != null) {
                return;
            }
            gameLoop = Executors.newSingleThreadScheduledExecutor();
            gameLoop.scheduleAtFixedRate(this::updatePlayers, 0, gameLoopInterval, TimeUnit.MILLISECONDS);
        }
    }

    //minden ciklusban végrehajtja a játékosok frissítését.
    private void updatePlayers() {
        synchronized (gameLock) {
            if (!gameModel.isGameStarted()) {
                return;
            }
            if (gameModel.isGameOver()) {
                endGame();
                return;
            }
            updatePlayer(player1);
            updatePlayer(player2);
            if (gameModel.isGameWon()) {
                winGame();
                return;
            }
            moveGhosts();
            handleGhostCollision(player1);
            handleGhostCollision(player2);
            if (gameModel.isGameOver()) {
                endGame();
            }
        }
    }

    private void updatePlayer(PlayerPosition player) {
        if (player.getLives() > 0) {
            movePlayer(player);
            eatFood(player);
        }
    }
}