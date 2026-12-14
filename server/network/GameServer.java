package hu.server.network;

import hu.common.config.NetworkConfig;
import hu.server.controller.GameController;
import hu.server.model.CollisionManager;
import hu.server.model.GameModel;
import hu.server.model.GhostAI;
import hu.common.model.Direction;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    private static final int PORT = NetworkConfig.getServerPort();
    private static final int TILE_SIZE = 32;
    private static final int PLAYER_SPEED = 8;
    private static final int GHOST_SPEED = 4;
    private static final int GAME_LOOP_INTERVAL = 50;

    private static final double GHOST_AGGRESSION = 0.55;

    private static final GameModel gameModel = new GameModel(TILE_SIZE);

    private static final CollisionManager collisionManager = new CollisionManager(gameModel.getGameMap(), TILE_SIZE);

    private static final GhostAI ghostAI = new GhostAI(gameModel.getGameMap(), collisionManager, TILE_SIZE, GHOST_SPEED, GHOST_AGGRESSION);

    private static final GameController gameController = new GameController(gameModel, collisionManager, ghostAI, TILE_SIZE, PLAYER_SPEED, GHOST_SPEED, GAME_LOOP_INTERVAL, GameServer.class);

    static {
        System.out.println("Szellemek betöltve: " + gameModel.getGhosts().size());
    }

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("A szerver elindult a " + PORT + " porton.");
            gameController.setupGameLoop();
            while (true) {
                Socket socket = serverSocket.accept();
                handleConnection(socket);
            }
        } catch (IOException e) {
            System.out.println("Szerverhiba: " + e.getMessage());
        }
    }

    private static void rejectConnection(Socket socket) {
        System.out.println("A szerver megtelt.");
        try (Socket rejectedSocket = socket; PrintWriter writer = new PrintWriter(rejectedSocket.getOutputStream(), true)) {
            writer.println("SERVER_FULL");
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void handleConnection(Socket socket) throws IOException {
        int playerId;
        ClientHandler client = null;
        synchronized (GameServer.class) {
            playerId = ClientHandler.getAvailablePlayerId();

            if (playerId != 0) {
                client = ClientHandler.createClient(socket, playerId);
            }
        }
        if (playerId == 0) {
            rejectConnection(socket);
            return;
        }
        if (client == null) {
            socket.close();
            return;
        }
        Thread clientThread = new Thread(client);
        clientThread.start();
        System.out.println("A(z) " + playerId + ". játékos csatlakozott.");
    }

    public static synchronized void checkPlayers() {
        gameController.checkPlayers();
    }

    public static synchronized void requestRestart(int playerId) {
        gameController.requestRestart(playerId);
    }

    public static synchronized void playerDisconnected(int playerId) {
        gameController.playerDisconnected(playerId);
    }

    public static synchronized void requestMovement(int playerId, Direction direction) {

        gameController.requestMovement(playerId, direction);
    }
}