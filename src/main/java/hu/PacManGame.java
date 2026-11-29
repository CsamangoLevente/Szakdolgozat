package hu;


import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.Random;

public class PacManGame extends Pane {

    private static final int ROW_COUNT = 21;
    private static final int COLUMN_COUNT = 19;
    private static final int TILE_SIZE = 32;
    private static final int BOARD_WIDTH = COLUMN_COUNT * TILE_SIZE;
    private static final int BOARD_HEIGHT = ROW_COUNT * TILE_SIZE;

    private final Canvas canvas = new Canvas(BOARD_WIDTH, BOARD_HEIGHT);
    private final GameRenderer renderer = new GameRenderer(canvas.getGraphicsContext2D(), BOARD_WIDTH, BOARD_HEIGHT, TILE_SIZE);

    private final Image wallImage;
    private final Image blueGhostImage;
    private final Image orangeGhostImage;
    private final Image pinkGhostImage;
    private final Image redGhostImage;
    private final Image pacmanUpImage;
    private final Image pacmanDownImage;
    private final Image pacmanLeftImage;
    private final Image pacmanRightImage;


    private HashSet<GameObject> walls = new HashSet<>();
    private PacMan pacman;
    private PacMan pacman2;
    private final Random random = new Random();
    private ArrayList<Ghost> ghosts = new ArrayList<>();
    private final GameMap gameMap = new GameMap();
    private Food food;

    private final Direction[] directions = Direction.values();

    private final GameState gameState = new GameState();

    private volatile GameClient gameClient;

    private boolean gameStarted = false;

    private boolean playerDisconnected = false;

    private boolean restartRequested = false;


    public PacManGame() {

        // JavaFX felület beállítása
        setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMinSize(BOARD_WIDTH, BOARD_HEIGHT);
        setMaxSize(BOARD_WIDTH, BOARD_HEIGHT);
        setFocusTraversable(true);
        getChildren().add(canvas);

        // Képek betöltése
        wallImage = loadImage("wall.png");
        blueGhostImage = loadImage("blueGhost.png");
        orangeGhostImage = loadImage("orangeGhost.png");
        pinkGhostImage = loadImage("pinkGhost.png");
        redGhostImage = loadImage("redGhost.png");

        pacmanUpImage = loadImage("pacmanUp.png");
        pacmanDownImage = loadImage("pacmanDown.png");
        pacmanLeftImage = loadImage("pacmanLeft.png");
        pacmanRightImage = loadImage("pacmanRight.png");

        // Pálya és játékobjektumok inicializálása
        loadMap();
        resetPositions();

        // Billentyűzetkezelés
        setupInput();

        // Kezdőállapot kirajzolása
        renderGame();

        //A kapcsolat elindítása
        connectToServer();
    }


    public int getBoardWidth() {
        return BOARD_WIDTH;
    }

    public int getBoardHeight() {
        return BOARD_HEIGHT;
    }




    private void setupInput() {

        setOnKeyPressed(e -> {

            GameClient client = gameClient;


            if (e.getCode() == KeyCode.R) {
                if ((gameState.isGameOver() || gameState.isGameWon())
                        && !restartRequested
                        && !playerDisconnected
                        && client != null
                        && client.getPlayerId() != 0) {
                    restartRequested = true;
                    client.sendRestart();
                    renderGame();
                }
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

            if (gameStarted
                    && !gameState.isGameOver()
                    && client != null
                    && client.getPlayerId() != 0) {

                sendPlayerDirection(newDirection);
            }
        });
    }



    private Image loadImage(String name) {
        URL url = getClass().getResource(name);
        if (url == null) {
            url = getClass().getResource("/images/" + name);
        }
        return new Image(Objects.requireNonNull(url, "Hiányzó resource: " + name).toExternalForm());
    }

    public void loadMap() {
        int playerCount = 0;
        walls.clear();
        ghosts.clear();
        food = new Food(ROW_COUNT, COLUMN_COUNT, TILE_SIZE);
        gameMap.loadWalls();
        for (int r = 0; r < ROW_COUNT; r++) {
            String row = gameMap.getMap()[r];
            for (int c = 0; c < COLUMN_COUNT; c++) {
                char tileMapChar = row.charAt(c);

                int x = c * TILE_SIZE;
                int y = r * TILE_SIZE;

                if (tileMapChar == 'X') { // wall
                    GameObject wall = new GameObject(wallImage, x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    walls.add(wall);
                } else if (tileMapChar == 'b') { // blue ghost
                    Ghost ghost = new Ghost(blueGhostImage, x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE, GhostType.BLUE);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'o') { // orange ghost
                    Ghost ghost = new Ghost(orangeGhostImage, x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE, GhostType.ORANGE);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'p') { // pink ghost
                    Ghost ghost = new Ghost(pinkGhostImage, x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE, GhostType.PINK);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'r') { // red ghost
                    Ghost ghost = new Ghost(redGhostImage, x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE, GhostType.RED);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'P') {
                    PacMan player = new PacMan(x, y, TILE_SIZE, TILE_SIZE, TILE_SIZE, pacmanUpImage, pacmanDownImage, pacmanLeftImage, pacmanRightImage);
                    if (playerCount == 0) {
                        pacman = player;
                    } else if (playerCount == 1) {
                        pacman2 = player;
                    }
                    playerCount++;
                } else if (tileMapChar == ' ') {
                    food.addFood(r, c);
                }
            }
        }
    }


    public void resetPositions() {
        pacman.reset();
        pacman.setVelocity(0, 0);
        pacman.setDirection(Direction.RIGHT);
        gameState.pause();
        pacman.updateSprite();
        for (Ghost ghost : ghosts) {
            ghost.reset();
        }
        initializeGhosts();
    }


    private void initializeGhosts() {
        for (Ghost ghost : ghosts) {
            ghost.updateDirection(directions[random.nextInt(directions.length)]);
        }
    }


    private void connectToServer() {
        Thread connectionThread = new Thread(() -> {
            try {
                GameClient client = new GameClient();
                client.setPacManGame(this);
                client.connect();
                gameClient = client;
                System.out.println("Pac-Man sikeresen csatlakozott a szerverhez!");

            } catch (IOException e) {
                System.err.println("Nem sikerült csatlakozni: " + e.getMessage());
            }
        });
        connectionThread.setDaemon(true);
        connectionThread.start();
    }


    private void sendPlayerDirection(Direction direction) {
        System.out.println("Billentyűzet iránya: " + direction);
        GameClient client = gameClient;
        if (client == null) {
            System.out.println("HIBA: GameClient még nincs csatlakoztatva!");
            return;
        }
        int playerId = client.getPlayerId();
        System.out.println("Játékos azonosítója: " + playerId);
        if (playerId == 0) {
            System.out.println("HIBA: A szerver még nem adott játékosazonosítót!");
            return;
        }
        if (direction != null) {
            client.sendDirection(direction);
            System.out.println("Irány elküldve a szervernek: " + direction);
        }
    }


    public void updatePlayerPosition(int playerId, int x, int y, Direction direction) {
        if (playerId == 1) {
            pacman.setX(x);
            pacman.setY(y);
            pacman.setDirection(direction);
            pacman.updateSprite();
        } else if (playerId == 2) {
            pacman2.setX(x);
            pacman2.setY(y);
            pacman2.setDirection(direction);
            pacman2.updateSprite();
        }
        renderGame();
    }


    public void updateFood(int row, int col, int score) {
        food.removeFood(row, col);

        gameState.setScore(score);

        renderGame();
    }


    public void updateLives(int playerId, int lives) {
        gameState.setLives(playerId, lives);

        renderGame();
    }



    public void updateGhostPosition(
            GhostType type,
            int x,
            int y,
            Direction direction
    ) {
        for (Ghost ghost : ghosts) {
            if (ghost.getType() == type) {
                ghost.setX(x);
                ghost.setY(y);
                ghost.updateDirection(direction);
                break;
            }
        }

        renderGame();
    }




    public void startGame() {
        playerDisconnected = false;

        gameStarted = true;
        gameState.start();

        System.out.println("Mindkét játékos csatlakozott. A játék elindult!");

        renderGame();
    }



    public void winGame(int score) {
        gameStarted = false;
        gameState.win();
        gameState.setScore(score);

        System.out.println("Győztetek!");
        System.out.println("Végső pontszám: " + score);

        renderGame();
    }



    public void loseGame(int score) {
        gameStarted = false;
        gameState.lose();
        gameState.setScore(score);

        System.out.println("Vesztettetek!");
        System.out.println("Végső pontszám: " + score);

        renderGame();
    }



    public void resetGame() {
        System.out.println("Kliens játékállapotának visszaállítása...");

        playerDisconnected = false;
        restartRequested = false;

        gameStarted = false;
        gameState.restart();

        loadMap();
        resetPositions();

        renderGame();

        System.out.println("A kliens játékállapota visszaállítva!");
    }




    public void playerDisconnected(int playerId) {
        gameStarted = false;
        playerDisconnected = true;

        System.out.println(
                "A(z) " + playerId + ". játékos lecsatlakozott."
        );

        renderGame();
    }









    private void renderGame() {
        renderer.draw(pacman, pacman2, ghosts, walls, food, gameState);

        if (playerDisconnected) {
            renderer.drawDisconnectedScreen();

        } else if (gameState.isGameWon()) {
            renderer.drawWinScreen(gameState.getScore());
            renderer.drawRestartMessage(restartRequested);

        } else if (gameState.isGameOver()) {
            renderer.drawLoseScreen(gameState.getScore());
            renderer.drawRestartMessage(restartRequested);

        } else if (!gameStarted) {
            renderer.drawWaitingScreen();
        }
    }






}
