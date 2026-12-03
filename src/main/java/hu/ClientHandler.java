package hu;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {

    private static final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();

    private final Socket socket;
    private final int playerId;
    private volatile PrintWriter writer;

    private static final int READ_TIMEOUT = 15000;


    public ClientHandler(Socket socket, int playerId) {
        this.socket = socket;
        this.playerId = playerId;
    }


    @Override
    public void run() {
        try (Socket client = socket; BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8)); PrintWriter output = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {
            writer = output;
            client.setSoTimeout(READ_TIMEOUT);
            writer.println("PLAYER:" + playerId);
            System.out.println(playerId + ". játékos kapcsolatának kezelése elindult.");

            GameServer.checkPlayers();

            String message;
            while ((message = reader.readLine()) != null) {
                if (message.equals("PING")) {
                    output.println("PONG");

                } else if (message.equals("RESTART")) {
                    GameServer.requestRestart(playerId);

                } else if (message.startsWith("MOVE:")) {
                    handleMovement(message);
                }
            }
        } catch (SocketTimeoutException e) {
            System.out.println(playerId + ". játékos nem válaszolt időben.");

        } catch (IOException e) {
            System.out.println(playerId + ". játékos kapcsolata megszakadt: " + e.getMessage());

        } finally {
            writer = null;
            removeClient(this);
            System.out.println("A(z) " + playerId + ". játékos lecsatlakozott.");
            System.out.println("Csatlakoztatott játékosok száma: " + clients.size());
        }
    }


    /*private static void broadcastMessage(String message) {
        for (ClientHandler client : clients) {
            if (client.writer != null) {
                client.writer.println(message);
            }
        }
    }*/


    private static void broadcastMessage(String message) {
        for (ClientHandler client : clients) {
            PrintWriter output = client.writer;

            if (output != null) {
                output.println(message);
            }
        }
    }


    private void handleMovement(String message) {
        if (!message.startsWith("MOVE:")) {
            return;
        }
        String directionName = message.substring(5);
        Direction direction;
        try {
            direction = Direction.valueOf(directionName);
        } catch (IllegalArgumentException e) {
            System.out.println("Érvénytelen irány: " + directionName);
            return;
        }
        PlayerPosition position = GameServer.getPlayerPosition(playerId);
        if (position == null) {
            return;
        }
        position.setRequestedDirection(direction);
    }


    public static void broadcastPosition(int playerId, int x, int y, Direction direction) {
        String message = "POSITION:" + playerId + ":" + x + ":" + y + ":" + direction.name();
        broadcastMessage(message);
    }


    public static void broadcastGhost(GhostPosition ghost) {
        String message = "GHOST:" + ghost.getType().name() + ":" + ghost.getX() + ":" + ghost.getY() + ":" + ghost.getDirection().name();

        broadcastMessage(message);
    }


    public static void broadcastLives(int playerId, int lives) {
        broadcastMessage("LIVES:" + playerId + ":" + lives);
    }


    public static void broadcastGameOver(int score) {
        broadcastMessage("GAME_OVER:" + score);
    }


    public static void broadcastWin(int score) {
        broadcastMessage("WIN:" + score);
    }


    public static void broadcastDisconnected(int playerId) {
        broadcastMessage("DISCONNECTED:" + playerId);
    }


    public static void broadcastFood(int row, int col, int score) {
        broadcastMessage("FOOD:" + row + ":" + col + ":" + score);
    }

    public static void broadcastStart() {
        broadcastMessage("START");
    }


    public static void broadcastReset() {
        broadcastMessage("RESET");
    }


    public static synchronized int getAvailablePlayerId() {
        boolean player1Connected = false;
        boolean player2Connected = false;

        for (ClientHandler client : clients) {
            if (client.playerId == 1) {
                player1Connected = true;
            } else if (client.playerId == 2) {
                player2Connected = true;
            }
        }

        if (!player1Connected) {
            return 1;
        }

        if (!player2Connected) {
            return 2;
        }

        return 0;
    }


    public static synchronized ClientHandler createClient(Socket socket, int playerId) {

        if (playerId != 1 && playerId != 2) {
            return null;
        }

        for (ClientHandler client : clients) {
            if (client.playerId == playerId) {
                return null;
            }
        }

        ClientHandler client = new ClientHandler(socket, playerId);
        clients.add(client);

        return client;
    }


    public static boolean areClientsReady() {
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


    private static void removeClient(ClientHandler client) {
        synchronized (GameServer.class) {
            if (clients.remove(client)) {
                GameServer.playerDisconnected(client.playerId);
            }
        }
    }
}
