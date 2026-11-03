package hu;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameServer {

    private static final int PORT = 5000;
    private static final int MAX_PLAYERS = 2;

    private static final GameMap gameMap = new GameMap();

    private static final int[][] startPositions = gameMap.getPacManStartPositions(32);

    private static final PlayerPosition player1 = new PlayerPosition(1, startPositions[0][0], startPositions[0][1]);
    private static final PlayerPosition player2 = new PlayerPosition(2, startPositions[1][0], startPositions[1][1]);

    private static ScheduledExecutorService gameLoop;

    static {
        gameMap.loadWalls();
    }


    public static GameMap getGameMap() {
        return gameMap;
    }


    public static PlayerPosition getPlayerPosition(int playerId) {
        if (playerId == 1) {
            return player1;
        }
        if (playerId == 2) {
            return player2;
        }
        return null;
    }


    public static void main(String[] args) {
        System.out.println("Pac-Man szerver indítása...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Szerver elindult a " + PORT + "-es porton.");
            System.out.println("Várakozás a játékosokra...");
            setupGameLoop();
            for (int playerId = 1; playerId <= MAX_PLAYERS; playerId++) {
                Socket socket = serverSocket.accept();
                System.out.println(playerId + ". játékos csatlakozott!");
                ClientHandler handler = new ClientHandler(socket, playerId);
                Thread thread = new Thread(handler);
                thread.start();
            }
            System.out.println("Mindkét játékos csatlakozott!");
            System.out.println("A szerver fogadta a két játékost.");
        } catch (IOException e) {
            System.err.println("Szerverhiba: " + e.getMessage());
        }
    }


    //létrehozza és elindítja az 50 milliszekundumonként futó ütemezést.
    private static void setupGameLoop() {
        gameLoop = Executors.newSingleThreadScheduledExecutor();
        gameLoop.scheduleAtFixedRate(() -> updatePlayers(), 0, 50, TimeUnit.MILLISECONDS);
    }


    //minden ciklusban végrehajtja a játékosok frissítését.
    private static void updatePlayers() {
        movePlayer(player1);
        movePlayer(player2);
    }


    private static void movePlayer(PlayerPosition position) {
        Direction direction = position.getDirection();
        Direction requestedDirection = position.getRequestedDirection();
        int speed = 8;
        if (requestedDirection != null) {
            int requestedX = position.getX() + requestedDirection.getDx() * speed;
            int requestedY = position.getY() + requestedDirection.getDy() * speed;
            if (!hasCollision(requestedX, requestedY)) {
                position.setDirection(requestedDirection);
                direction = requestedDirection;
            }
        }
        if (direction == null) {
            return;
        }
        int newX = position.getX() + direction.getDx() * speed;
        int newY = position.getY() + direction.getDy() * speed;
        if (!hasCollision(newX, newY)) {
            position.setPosition(newX, newY);
            ClientHandler.broadcastPosition(position.getPlayerId(), newX, newY, direction);
        }
    }


    private static boolean hasCollision(int x, int y) {
        int tileSize = 32;
        int left = x / tileSize;
        int right = (x + tileSize - 1) / tileSize;
        int top = y / tileSize;
        int bottom = (y + tileSize - 1) / tileSize;
        if (x < 0 || y < 0 || right >= gameMap.getMap()[0].length() || bottom >= gameMap.getMap().length) {
            return true;
        }
        for (int row = top; row <= bottom; row++) {
            for (int col = left; col <= right; col++) {
                if (gameMap.isWall(row, col)) {
                    return true;
                }
            }
        }
        return false;
    }
}
