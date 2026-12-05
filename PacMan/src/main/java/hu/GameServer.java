package hu;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameServer {

    private static final int PORT = NetworkConfig.getServerPort();
    private static final int TILE_SIZE = 32;
    private static final int PLAYER_SPEED = 8;
    private static final int GHOST_SPEED = 4;
    private static final int GAME_LOOP_INTERVAL = 50;

    private static final GameMap gameMap = new GameMap();

    private static final boolean[][] foods = new boolean[gameMap.getMap().length][gameMap.getMap()[0].length()];

    private static int score = 0;

    private static final int[][] startPositions = gameMap.getPacManStartPositions(TILE_SIZE);

    private static final PlayerPosition player1 = new PlayerPosition(1, startPositions[0][0], startPositions[0][1]);
    private static final PlayerPosition player2 = new PlayerPosition(2, startPositions[1][0], startPositions[1][1]);
    private static final List<GhostPosition> ghosts = new ArrayList<>();

    private static final Random random = new Random();

    private static ScheduledExecutorService gameLoop;

    private static volatile boolean gameStarted = false;


    private static boolean player1Ready = false;
    private static boolean player2Ready = false;


    static {
        gameMap.loadWalls();
        loadFoods();
        loadGhosts();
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
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("A szerver elindult a " + PORT + " porton.");

            setupGameLoop();

            while (true) {
                Socket socket = serverSocket.accept();

                int playerId = ClientHandler.getAvailablePlayerId();


                if (playerId == 0) {
                    System.out.println("A szerver megtelt.");

                    try (Socket rejectedSocket = socket; PrintWriter writer = new PrintWriter(rejectedSocket.getOutputStream(), true)) {

                        writer.println("SERVER_FULL");

                    } catch (IOException e) {
                        System.err.println(e.getMessage());
                    }

                    continue;
                }


                ClientHandler client = ClientHandler.createClient(socket, playerId);

                if (client == null) {
                    socket.close();
                    continue;
                }

                Thread clientThread = new Thread(client);
                clientThread.start();

                System.out.println("A(z) " + playerId + ". játékos csatlakozott.");

            }

        } catch (IOException e) {
            System.out.println("Szerverhiba: " + e.getMessage());
        }
    }


    public static synchronized void checkPlayers() {

        if (gameStarted) {
            return;
        }

        if (ClientHandler.areClientsReady()) {

            System.out.println("Mindkét játékos csatlakozott!");

            restartGame();
        }
    }


    //létrehozza és elindítja az 50 milliszekundumonként futó ütemezést.
    private static void setupGameLoop() {
        gameLoop = Executors.newSingleThreadScheduledExecutor();
        gameLoop.scheduleAtFixedRate(GameServer::updatePlayers, 0, GAME_LOOP_INTERVAL, TimeUnit.MILLISECONDS);
    }


    //minden ciklusban végrehajtja a játékosok frissítését.


    private static synchronized void updatePlayers() {
        if (!gameStarted) {
            return;
        }

        if (player1.getLives() <= 0 && player2.getLives() <= 0) {
            endGame();
            return;
        }

        if (player1.getLives() > 0) {
            movePlayer(player1);
            eatFood(player1);
        }

        if (player2.getLives() > 0) {
            movePlayer(player2);
            eatFood(player2);
        }

        // Győzelmi feltétel ellenőrzése
        if (!hasRemainingFood()) {
            winGame();
            return;
        }


        moveGhosts();

        handleGhostCollision(player1);
        handleGhostCollision(player2);

        if (player1.getLives() <= 0 && player2.getLives() <= 0) {
            endGame();
        }
    }


    private static void loadFoods() {
        String[] map = gameMap.getMap();

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                foods[row][col] = map[row].charAt(col) == ' ';
            }
        }
    }


    private static void movePlayer(PlayerPosition position) {
        if (position.getLives() <= 0) {
            return;
        }
        Direction direction = position.getDirection();
        Direction requestedDirection = position.getRequestedDirection();
        if (requestedDirection != null) {
            int requestedX = position.getX() + requestedDirection.getDx() * PLAYER_SPEED;
            int requestedY = position.getY() + requestedDirection.getDy() * PLAYER_SPEED;
            if (!hasCollision(requestedX, requestedY)) {
                position.setDirection(requestedDirection);
                direction = requestedDirection;
            }
        }
        if (direction == null) {
            return;
        }
        int newX = position.getX() + direction.getDx() * PLAYER_SPEED;
        int newY = position.getY() + direction.getDy() * PLAYER_SPEED;
        if (!hasCollision(newX, newY)) {
            position.setPosition(newX, newY);
            ClientHandler.broadcastPosition(position.getPlayerId(), newX, newY, direction);
        }
    }


    private static void moveGhosts() {
        for (GhostPosition ghost : ghosts) {
            int x = ghost.getX();
            int y = ghost.getY();

            Direction direction = ghost.getDirection();

            // Kereszteződésnél új irányt választhat
            if (x % TILE_SIZE == 0 && y % TILE_SIZE == 0) {
                List<Direction> possibleDirections = new ArrayList<>();

                for (Direction dir : Direction.values()) {
                    int nextX = x + dir.getDx() * GHOST_SPEED;
                    int nextY = y + dir.getDy() * GHOST_SPEED;

                    if (!hasCollision(nextX, nextY)) {
                        possibleDirections.add(dir);
                    }
                }

                if (!possibleDirections.isEmpty()) {
                    direction = possibleDirections.get(random.nextInt(possibleDirections.size()));

                    ghost.setDirection(direction);
                }
            }
            if (direction != null) {
                int nextX = x + direction.getDx() * GHOST_SPEED;
                int nextY = y + direction.getDy() * GHOST_SPEED;

                if (!hasCollision(nextX, nextY)) {
                    ghost.setPosition(nextX, nextY);
                }
            }
            if (ghost.getDirection() != null) {
                ClientHandler.broadcastGhost(ghost);
            }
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


    private static boolean checkGhostCollision(PlayerPosition player) {
        int playerX = player.getX();
        int playerY = player.getY();

        for (GhostPosition ghost : ghosts) {
            int ghostX = ghost.getX();
            int ghostY = ghost.getY();

            boolean collision = playerX < ghostX + TILE_SIZE && playerX + TILE_SIZE > ghostX && playerY < ghostY + TILE_SIZE && playerY + TILE_SIZE > ghostY;

            if (collision) {
                return true;
            }
        }

        return false;
    }


    private static void handleGhostCollision(PlayerPosition player) {

        if (player.getLives() <= 0 || player.isInvulnerable()) {
            return;
        }

        if (checkGhostCollision(player)) {
            player.loseLife();
            ClientHandler.broadcastLives(player.getPlayerId(), player.getLives());

            System.out.println(player.getPlayerId() + ". játékos életet vesztett! " + "Hátralévő életek: " + player.getLives());

            int[] start = startPositions[player.getPlayerId() - 1];

            player.setPosition(start[0], start[1]);
            player.setDirection(null);
            player.setRequestedDirection(null);

            ClientHandler.broadcastPosition(player.getPlayerId(), player.getX(), player.getY(), Direction.RIGHT);
        }
    }


    private static void loadGhosts() {
        ghosts.clear();
        String[] map = gameMap.getMap();

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {

                char tile = map[row].charAt(col);
                GhostType type = switch (tile) {
                    case 'r' -> GhostType.RED;
                    case 'p' -> GhostType.PINK;
                    case 'b' -> GhostType.BLUE;
                    case 'o' -> GhostType.ORANGE;
                    default -> null;
                };

                if (type != null) {
                    int x = col * TILE_SIZE;
                    int y = row * TILE_SIZE;

                    ghosts.add(new GhostPosition(type, x, y));
                }
            }
        }

        System.out.println("Szellemek betöltve: " + ghosts.size());
    }


    private static void endGame() {
        if (!gameStarted) {
            return;
        }

        gameStarted = false;

        ClientHandler.broadcastGameOver(score);

        System.out.println("GAME OVER!");
        System.out.println("Végső közös pontszám: " + score);
    }


    private static void winGame() {
        if (!gameStarted) {
            return;
        }

        gameStarted = false;

        ClientHandler.broadcastWin(score);

        System.out.println("A játékosok győztek!");
    }


    public static synchronized void requestRestart(int playerId) {

        if (gameStarted) {
            return;
        }

        if (playerId == 1) {
            player1Ready = true;
            System.out.println("Az 1. játékos készen áll az újraindításra.");
        } else if (playerId == 2) {
            player2Ready = true;
            System.out.println("A 2. játékos készen áll az újraindításra.");
        } else {
            return;
        }

        if (player1Ready && player2Ready) {
            System.out.println("Mindkét játékos készen áll!");
            restartGame();
        }
    }


    private static void restartGame() {

        System.out.println("Játék újraindítása...");

        score = 0;

        player1.reset(startPositions[0][0], startPositions[0][1]);
        player2.reset(startPositions[1][0], startPositions[1][1]);

        loadFoods();
        loadGhosts();

        player1Ready = false;
        player2Ready = false;

        // Mindkét kliens játékállapotának visszaállítása
        ClientHandler.broadcastReset();

        // Kezdőpozíciók szinkronizálása
        ClientHandler.broadcastPosition(1, player1.getX(), player1.getY(), Direction.RIGHT);

        ClientHandler.broadcastPosition(2, player2.getX(), player2.getY(), Direction.RIGHT);

        // Új játék indítása
        gameStarted = true;
        ClientHandler.broadcastStart();

        System.out.println("A játék sikeresen újraindult!");
    }


    public static synchronized void playerDisconnected(int playerId) {
        System.out.println("A(z) " + playerId + ". játékos kilépett.");

        gameStarted = false;

        player1Ready = false;
        player2Ready = false;

        ClientHandler.broadcastDisconnected(playerId);

        System.out.println("A játék leállt, mert egy játékos lecsatlakozott.");
    }



    private static boolean hasRemainingFood() {
        for (boolean[] row : foods) {
            for (boolean food : row) {
                if (food) {
                    return true;
                }
            }
        }
        return false;
    }



    private static void eatFood(PlayerPosition player) {
        int x = player.getX();
        int y = player.getY();

        int left = x / TILE_SIZE;
        int right = (x + TILE_SIZE - 1) / TILE_SIZE;
        int top = y / TILE_SIZE;
        int bottom = (y + TILE_SIZE - 1) / TILE_SIZE;

        for (int row = top; row <= bottom; row++) {
            for (int col = left; col <= right; col++) {

                if (row < 0 || row >= foods.length || col < 0 || col >= foods[row].length) {
                    continue;
                }

                if (foods[row][col]) {
                    int foodX = col * TILE_SIZE + 14;
                    int foodY = row * TILE_SIZE + 14;

                    boolean collision = x < foodX + 4 && x + TILE_SIZE > foodX && y < foodY + 4 && y + TILE_SIZE > foodY;

                    if (collision) {
                        foods[row][col] = false;
                        score += 10;

                        ClientHandler.broadcastFood(row, col, score);
                    }
                }
            }
        }
    }
}
