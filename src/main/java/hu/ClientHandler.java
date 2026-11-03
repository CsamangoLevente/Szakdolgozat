package hu;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {

    private static final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();

    private final Socket socket;
    private final int playerId;
    private PrintWriter writer;


    public ClientHandler(Socket socket, int playerId) {
        this.socket = socket;
        this.playerId = playerId;
    }


    @Override
    public void run() {
        try (
                Socket client = socket;
                BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter output = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            writer = output;
            clients.add(this);
            writer.println("PLAYER:" + playerId);
            System.out.println(playerId + ". játékos kapcsolatának kezelése elindult.");
            String message;
            while ((message = reader.readLine()) != null) {
                System.out.println(playerId + ". játékos üzenete: " + message);
                handleMovement(message);
            }

        } catch (IOException e) {
            System.out.println(playerId + ". játékos kapcsolata megszakadt: " + e.getMessage());
        } finally {
            clients.remove(this);
            System.out.println(playerId + ". játékos lecsatlakozott.");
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
        System.out.println(playerId + ". játékos kért iránya: " + direction);
    }


    private void broadcast(String message) {
        for (ClientHandler client : clients) {
            if (client != this) {
                client.writer.println("PLAYER:" + playerId + ":" + message);
            }
        }
    }


    public static void broadcastPosition(int playerId, int x, int y, Direction direction) {
        String message = "POSITION:" + playerId + ":" + x + ":" + y + ":" + direction.name();
        for (ClientHandler client : clients) {
            if (client.writer != null) {
                client.writer.println(message);
            }
        }
        System.out.println("Pozíció elküldve: " + message);
    }

}
