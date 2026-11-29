package hu;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import javafx.application.Platform;

public class GameClient {

    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 5000;

    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private Thread receiverThread;

    private volatile int playerId = 0;
    private PacManGame pacManGame;


    public int getPlayerId() {
        return playerId;
    }


    public void setPacManGame(PacManGame pacManGame) {
        this.pacManGame = pacManGame;
    }



    public void connect() throws IOException {
        socket = new Socket(SERVER_IP, PORT);

        reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );

        writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                true
        );

        System.out.println("Sikeres csatlakozás!");

        receiverThread = new Thread(() -> {
            try {
                String response;

                while ((response = reader.readLine()) != null) {
                    System.out.println("Szerver: " + response);

                    if (response.equals("PLAYER:1")) {
                        playerId = 1;
                        System.out.println("Játékosazonosító: " + playerId);

                    } else if (response.equals("PLAYER:2")) {
                        playerId = 2;
                        System.out.println("Játékosazonosító: " + playerId);

                    } else if (response.equals("START")) {
                        if (pacManGame != null) {
                            Platform.runLater(() -> {
                                pacManGame.startGame();
                            });
                        }
                    } else if (response.equals("RESET")) {
                            if (pacManGame != null) {
                                Platform.runLater(() -> {
                                    pacManGame.resetGame();
                                });
                            }
                    } else if (response.startsWith("DISCONNECTED:")) {
                        int disconnectedPlayerId = Integer.parseInt(
                                response.substring("DISCONNECTED:".length())
                        );

                        System.out.println(
                                "A(z) " + disconnectedPlayerId + ". játékos lecsatlakozott."
                        );

                        if (pacManGame != null) {
                            Platform.runLater(() -> {
                                pacManGame.playerDisconnected(disconnectedPlayerId);
                            });
                        }
                    } else if (response.startsWith("POSITION:")) {
                        handlePosition(response);

                    } else if (response.startsWith("FOOD:")) {
                        handleFood(response);
                    } else if (response.startsWith("GHOST:")) {
                        handleGhost(response);
                    } else if (response.startsWith("LIVES:")) {
                        handleLives(response);
                    } else if (response.startsWith("WIN:")) {
                    int score = Integer.parseInt(response.substring(4));
                    Platform.runLater(() -> {
                        pacManGame.winGame(score);
                    });
                    } else if (response.startsWith("GAME_OVER:")) {
                    int score = Integer.parseInt(
                            response.substring("GAME_OVER:".length())
                    );
                    Platform.runLater(() -> {
                        pacManGame.loseGame(score);
                    });
                }

            }

            } catch (IOException e) {
                if (socket != null && !socket.isClosed()) {
                    System.out.println(
                            "Kapcsolat megszakadt: " + e.getMessage()
                    );
                }
            }
        });

        receiverThread.setDaemon(true);
        receiverThread.start();
    }



    public void sendDirection(Direction direction) {
        if (writer != null && direction != null) {
            writer.println("MOVE:" + direction.name());
            System.out.println("Elküldött irány: " + direction);
        }
    }



    public void sendRestart() {
        if (writer != null) {
            writer.println("RESTART");
            System.out.println("Újraindítási kérelem elküldve a szervernek.");
        }
    }



    public void disconnect() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Kapcsolat lezárási hiba: " + e.getMessage());
        }
    }


    private void handlePosition(String message) {
        String[] parts = message.split(":");
        if (parts.length != 5) {
            return;
        }
        try {
            int id = Integer.parseInt(parts[1]);
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            Direction direction = Direction.valueOf(parts[4]);
            if (pacManGame != null) {
                Platform.runLater(() -> {
                    pacManGame.updatePlayerPosition(id, x, y, direction);
                });
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Hibás pozícióüzenet: " + message);
        }
    }



    private void handleLives(String message) {
        String[] parts = message.split(":");

        if (parts.length != 3) {
            return;
        }

        try {
            int playerId = Integer.parseInt(parts[1]);
            int lives = Integer.parseInt(parts[2]);

            if (pacManGame != null) {
                Platform.runLater(() ->
                        pacManGame.updateLives(playerId, lives)
                );
            }

        } catch (NumberFormatException e) {
            System.out.println("Hibás LIVES üzenet: " + message);
        }
    }



    private void handleFood(String message) {
        String[] parts = message.split(":");

        if (parts.length != 4) {
            return;
        }

        try {
            int row = Integer.parseInt(parts[1]);
            int col = Integer.parseInt(parts[2]);
            int score = Integer.parseInt(parts[3]);

            if (pacManGame != null) {
                Platform.runLater(() -> {
                    pacManGame.updateFood(row, col, score);
                });
            }

        } catch (NumberFormatException e) {
            System.out.println("Hibás FOOD üzenet: " + message);
        }
    }



    private void handleGhost(String message) {
        String[] parts = message.split(":");

        if (parts.length != 5) {
            return;
        }

        try {
            GhostType type = GhostType.valueOf(parts[1]);
            int x = Integer.parseInt(parts[2]);
            int y = Integer.parseInt(parts[3]);
            Direction direction = Direction.valueOf(parts[4]);

            if (pacManGame != null) {
                Platform.runLater(() ->
                        pacManGame.updateGhostPosition(type, x, y, direction)
                );
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Hibás GHOST üzenet: " + message);
        }
    }



    public static void main(String[] args) {
        GameClient client = new GameClient();
        try {
            client.connect();
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("Irányítás: W, A, S, D | Kilépés: exit");
            String message;
            while ((message = console.readLine()) != null) {
                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
                Direction direction = switch (message.trim().toUpperCase()) {
                    case "W" -> Direction.UP;
                    case "S" -> Direction.DOWN;
                    case "A" -> Direction.LEFT;
                    case "D" -> Direction.RIGHT;
                    default -> null;
                };
                if (direction != null) {
                    client.sendDirection(direction);
                } else {
                    System.out.println("Ismeretlen parancs!");
                }
            }
        } catch (IOException e) {
            System.err.println(
                    "Csatlakozási hiba: " + e.getMessage()
            );
        } finally {
            client.disconnect();
        }
    }
}
