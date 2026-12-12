package hu.client.model;

import hu.client.resources.GameImages;
import hu.common.model.Direction;
import hu.common.model.GameMap;
import hu.common.model.GhostType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameModel {

    private static final int ROW_COUNT = 21;
    private static final int COLUMN_COUNT = 19;
    private static final int TILE_SIZE = 32;

    private final GameMap gameMap = new GameMap();
    private final GameState gameState = new GameState();

    private final Set<GameObject> walls = new HashSet<>();
    private final List<Ghost> ghosts = new ArrayList<>();

    private PacMan pacman;
    private PacMan pacman2;
    private Food food;



    public void loadMap(GameImages gameImages) {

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

                if (tileMapChar == 'X') {
                    GameObject wall = new GameObject(
                            gameImages.getWallImage(),
                            x, y, TILE_SIZE, TILE_SIZE
                    );

                    walls.add(wall);

                } else if (tileMapChar == 'b') {
                    Ghost ghost = new Ghost(
                            gameImages.getBlueGhostImage(),
                            x, y, TILE_SIZE, TILE_SIZE,
                            GhostType.BLUE
                    );

                    ghosts.add(ghost);

                } else if (tileMapChar == 'o') {
                    Ghost ghost = new Ghost(
                            gameImages.getOrangeGhostImage(),
                            x, y, TILE_SIZE, TILE_SIZE,
                            GhostType.ORANGE
                    );

                    ghosts.add(ghost);

                } else if (tileMapChar == 'p') {
                    Ghost ghost = new Ghost(
                            gameImages.getPinkGhostImage(),
                            x, y, TILE_SIZE, TILE_SIZE,
                            GhostType.PINK
                    );

                    ghosts.add(ghost);

                } else if (tileMapChar == 'r') {
                    Ghost ghost = new Ghost(
                            gameImages.getRedGhostImage(),
                            x, y, TILE_SIZE, TILE_SIZE,
                            GhostType.RED
                    );

                    ghosts.add(ghost);

                } else if (tileMapChar == 'P') {
                    PacMan player = new PacMan(
                            x, y, TILE_SIZE, TILE_SIZE,
                            gameImages.getPacmanUpImage(),
                            gameImages.getPacmanDownImage(),
                            gameImages.getPacmanLeftImage(),
                            gameImages.getPacmanRightImage()
                    );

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


    private PacMan getPlayer(int playerId) {
        if (playerId == 1) {
            return pacman;
        } else if (playerId == 2) {
            return pacman2;
        }

        return null;
    }

    public void updatePlayerPosition(int playerId, int x, int y, Direction direction) {
        PacMan player = getPlayer(playerId);

        if (player == null) {
            return;
        }

        player.setX(x);
        player.setY(y);
        player.setDirection(direction);
        player.updateSprite();
    }

    public void updateGhostPosition(GhostType type, int x, int y, Direction direction) {
        for (Ghost ghost : ghosts) {
            if (ghost.getType() == type) {
                ghost.setX(x);
                ghost.setY(y);
                ghost.setDirection(direction);
                break;
            }
        }
    }

    public void updateFood(int row, int col, int score) {
        food.removeFood(row, col);
        gameState.setScore(score);
    }

    public void updateLives(int playerId, int lives) {
        gameState.setLives(playerId, lives);
    }

    public void startGame() {
        gameState.start();
    }

    public void pauseGame() {
        gameState.pause();
    }

    public void winGame(int score) {
        gameState.win();
        gameState.setScore(score);
    }

    public void loseGame(int score) {
        gameState.lose();
        gameState.setScore(score);
    }

    private void resetPlayerDirection(PacMan player) {
        player.setDirection(Direction.RIGHT);
        player.updateSprite();
    }

    public void resetPositions() {
        resetPlayerDirection(pacman);
        resetPlayerDirection(pacman2);
        gameState.pause();
    }

    public void resetGame(GameImages gameImages) {
        gameState.restart();
        loadMap(gameImages);
        resetPositions();
    }

    public boolean isGameStarted() {
        return gameState.isStarted();
    }

    public int getTileSize() {
        return TILE_SIZE;
    }

    public int getBoardWidth() {
        return COLUMN_COUNT * TILE_SIZE;
    }

    public int getBoardHeight() {
        return ROW_COUNT * TILE_SIZE;
    }


    public GameState getGameState() {
        return gameState;
    }

    public Set<GameObject> getWalls() {
        return walls;
    }

    public List<Ghost> getGhosts() {
        return ghosts;
    }

    public PacMan getPacman() {
        return pacman;
    }


    public Food getFood() {
        return food;
    }

    public PacMan getPacman2() {
        return pacman2;
    }
}
