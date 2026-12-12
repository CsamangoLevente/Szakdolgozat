package hu.server.network;

import hu.common.model.Direction;
import hu.server.model.GhostPosition;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {

    private static final int READ_TIMEOUT = 15000;

    private static final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();

    private final Socket socket;
    private final int playerId;

    private volatile PrintWriter writer;


    private ClientHandler(Socket socket, int playerId) {
        this.socket = socket;
        this.playerId = playerId;
    }


    @Override
    public void run() {
        try (Socket client = socket; BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8)); PrintWriter output = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {
            client.setSoTimeout(READ_TIMEOUT);
            synchronized (GameServer.class) {
                output.println("PLAYER:" + playerId);
                writer = output;
            }
            System.out.println(playerId + ". játékos kapcsolatának kezelése elindult.");
            GameServer.checkPlayers();
            String message;
            while ((message = reader.readLine()) != null) {
                handleMessage(message, output);
            }
        } catch (SocketTimeoutException e) {
            System.out.println(playerId + ". játékos nem válaszolt időben.");

        } catch (IOException e) {
            System.out.println(playerId + ". játékos kapcsolata megszakadt: " + e.getMessage());

        } finally {
            removeClient(this);
            System.out.println("A(z) " + playerId + ". játékos lecsatlakozott.");
            System.out.println("Csatlakoztatott játékosok száma: " + clients.size());
        }
    }

    private void handleMessage(String message, PrintWriter output) {
        if (message.equals("PING")) {
            output.println("PONG");

        } else if (message.equals("RESTART")) {
            GameServer.requestRestart(playerId);

        } else if (message.startsWith("MOVE:")) {
            handleMovement(message);
        }
    }

    private void handleMovement(String message) {
        String directionName = message.substring(5);
        Direction direction;
        try {
            direction = Direction.valueOf(directionName);
        } catch (IllegalArgumentException e) {
            System.out.println("Érvénytelen irány: " + directionName);
            return;
        }
        GameServer.requestMovement(playerId, direction);
    }

    private static void broadcastMessage(String message) {
        for (ClientHandler client : clients) {
            PrintWriter output = client.writer;
            if (output != null) {
                output.println(message);
            }
        }
    }

    public static void broadcastPosition(int playerId, int x, int y, Direction direction) {
        broadcastMessage("POSITION:" + playerId + ":" + x + ":" + y + ":" + direction.name());
    }

    public static void broadcastGhost(GhostPosition ghost) {

        broadcastMessage("GHOST:" + ghost.getType().name() + ":" + ghost.getX() + ":" + ghost.getY() + ":" + ghost.getDirection().name());
    }

    public static void broadcastFood(int row, int col, int score) {
        broadcastMessage("FOOD:" + row + ":" + col + ":" + score);
    }

    public static void broadcastLives(int playerId, int lives) {
        broadcastMessage("LIVES:" + playerId + ":" + lives);
    }

    public static void broadcastStart() {
        broadcastMessage("START");
    }

    public static void broadcastReset() {
        broadcastMessage("RESET");
    }

    public static void broadcastWin(int score) {
        broadcastMessage("WIN:" + score);
    }

    public static void broadcastGameOver(int score) {
        broadcastMessage("GAME_OVER:" + score);
    }

    public static void broadcastDisconnected(int playerId) {
        broadcastMessage("DISCONNECTED:" + playerId);
    }


    private static boolean isPlayerConnected(int playerId) {
        for (ClientHandler client : clients) {
            if (client.playerId == playerId) {
                return true;
            }
        }

        return false;
    }

    public static int getAvailablePlayerId() {
        synchronized (GameServer.class) {
            if (!isPlayerConnected(1)) {
                return 1;
            }

            if (!isPlayerConnected(2)) {
                return 2;
            }

            return 0;
        }
    }

    public static ClientHandler createClient(Socket socket, int playerId) {
        synchronized (GameServer.class) {
            if (playerId != 1 && playerId != 2) {
                return null;
            }
            if (isPlayerConnected(playerId)) {
                return null;
            }
            ClientHandler client = new ClientHandler(socket, playerId);
            clients.add(client);
            return client;
        }
    }

    public static boolean areClientsReady() {
        synchronized (GameServer.class) {
            if (clients.size() != 2) {
                return false;
            }
            for (ClientHandler client : clients) {
                if (client.writer == null) {
                    return false;
                }
            }
            return true;
        }
    }

    private static void removeClient(ClientHandler client) {
        synchronized (GameServer.class) {
            client.writer = null;
            if (clients.remove(client)) {
                GameServer.playerDisconnected(client.playerId);
            }
        }
    }

}
