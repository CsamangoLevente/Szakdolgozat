package hu;

import javafx.application.Platform;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.net.SocketTimeoutException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameClient {

    private static final String SERVER_IP = NetworkConfig.getServerIp();
    private static final int PORT = NetworkConfig.getServerPort();


    private volatile Socket socket;
    private volatile PrintWriter writer;
    private BufferedReader reader;
    private Thread receiverThread;

    private volatile int playerId = 0;
    private volatile boolean intentionalDisconnect = false;
    private PacManGame pacManGame;

    private static final int HEARTBEAT_INTERVAL = 3000;
    private static final int READ_TIMEOUT = 15000;

    private ScheduledExecutorService heartbeatExecutor;


    public int getPlayerId() {
        return playerId;
    }


    public void setPacManGame(PacManGame pacManGame) {
        this.pacManGame = pacManGame;
    }


    public void connect() throws IOException {
        socket = new Socket();
        System.out.println("Csatlakozás a szerverhez: " + SERVER_IP + ":" + PORT);
        intentionalDisconnect = false;
        try {
            socket.connect(new InetSocketAddress(SERVER_IP, PORT), 5000);
            socket.setSoTimeout(READ_TIMEOUT);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            disconnect();
            throw e;
        }
        System.out.println("Sikeres csatlakozás!");
        receiverThread = new Thread(() -> {
            boolean serverFull = false;
            try {
                String response;

                while ((response = reader.readLine()) != null) {

                    if (response.equals("PONG")) {
                        continue;
                    }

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
                    } else if (response.equals("SERVER_FULL")) {
                        serverFull = true;

                        if (pacManGame != null) {
                            Platform.runLater(() -> {
                                pacManGame.serverFull();
                            });
                        }

                        break;

                    } else if (response.startsWith("DISCONNECTED:")) {
                        int disconnectedPlayerId = Integer.parseInt(response.substring("DISCONNECTED:".length()));

                        System.out.println("A(z) " + disconnectedPlayerId + ". játékos lecsatlakozott.");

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
                        int score = Integer.parseInt(response.substring("GAME_OVER:".length()));
                        Platform.runLater(() -> {
                            pacManGame.loseGame(score);
                        });
                    }

                }
            } catch (SocketTimeoutException e) {
                if (!intentionalDisconnect) {
                    System.out.println("A szerver nem válaszolt időben.");
                }
            } catch (IOException e) {
                if (!intentionalDisconnect) {
                    System.out.println("Kapcsolat megszakadt: " + e.getMessage());
                }
            } finally {
                closeConnection();
                if (!serverFull && !intentionalDisconnect && pacManGame != null) {
                    Platform.runLater(() -> {
                        if (!intentionalDisconnect) {
                            pacManGame.serverDisconnected();
                        }
                    });
                }
            }

        });

        receiverThread.setDaemon(true);
        receiverThread.start();

        startHeartbeat();
    }


    private synchronized void startHeartbeat() {
        if (socket == null || intentionalDisconnect) {
            return;
        }

        heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "Heartbeat");
            thread.setDaemon(true);
            return thread;
        });

        heartbeatExecutor.scheduleAtFixedRate(() -> {
            PrintWriter output = writer;

            if (output != null && !intentionalDisconnect) {
                output.println("PING");

                if (output.checkError()) {
                    closeConnection();
                }
            }

        }, 0, HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);
    }


    public void sendDirection(Direction direction) {
        PrintWriter output = writer;
        if (output != null && direction != null && !intentionalDisconnect) {
            output.println("MOVE:" + direction.name());
        }
    }


    public void sendRestart() {
        PrintWriter output = writer;
        if (output != null && !intentionalDisconnect) {
            output.println("RESTART");
            System.out.println("Újraindítási kérelem elküldve a szervernek.");
        }
    }


    public void disconnect() {
        intentionalDisconnect = true;
        closeConnection();
    }


    private synchronized void closeConnection() {
        playerId = 0;
        if (heartbeatExecutor != null) {
            heartbeatExecutor.shutdownNow();
            heartbeatExecutor = null;
        }
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Kapcsolat lezárási hiba: " + e.getMessage());
        } finally {
            socket = null;
            writer = null;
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
                Platform.runLater(() -> pacManGame.updateLives(playerId, lives));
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
                Platform.runLater(() -> pacManGame.updateGhostPosition(type, x, y, direction));
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Hibás GHOST üzenet: " + message);
        }
    }
}
