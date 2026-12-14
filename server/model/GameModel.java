package hu.server.model;

import hu.common.model.GameMap;
import hu.common.model.GhostType;

import java.util.ArrayList;
import java.util.List;


public class GameModel {

    private final GameMap gameMap;

    private final int[][] startPositions;

    private final PlayerPosition player1;
    private final PlayerPosition player2;

    private final int tileSize;

    private final boolean[][] foods;

    private int score = 0;

    private final List<GhostPosition> ghosts = new ArrayList<>();

    private volatile boolean gameStarted = false;

    private boolean player1Ready = false;
    private boolean player2Ready = false;

    public record FoodResult(int row, int col, int score) {
    }

    public GameModel(int tileSize) {

        this.tileSize = tileSize;

        gameMap = new GameMap();
        gameMap.loadWalls();

        startPositions = gameMap.getPacManStartPositions(tileSize);

        player1 = new PlayerPosition(1, startPositions[0][0], startPositions[0][1]);

        player2 = new PlayerPosition(2, startPositions[1][0], startPositions[1][1]);

        foods = new boolean[gameMap.getMap().length][gameMap.getMap()[0].length()];

        loadFoods();
        loadGhosts();
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    public List<GhostPosition> getGhosts() {
        return List.copyOf(ghosts);
    }

    public PlayerPosition getPlayerPosition(int playerId) {

        if (playerId == 1) {
            return player1;
        }

        if (playerId == 2) {
            return player2;
        }

        return null;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void startGame() {
        gameStarted = true;
    }

    public void stopGame() {
        gameStarted = false;
    }

    public boolean isGameWon() {
        return !hasRemainingFood();
    }

    public boolean isGameOver() {
        return player1.getLives() <= 0 &&
                player2.getLives() <= 0;
    }

    public void resetPlayerPosition(PlayerPosition player) {

        int[] start = startPositions[player.getPlayerId() - 1];

        player.setPosition(start[0], start[1]);
        player.setDirection(null);
        player.setRequestedDirection(null);
    }

    public void resetPlayers() {

        player1.reset(startPositions[0][0], startPositions[0][1]);

        player2.reset(startPositions[1][0], startPositions[1][1]);
    }

    private void loadFoods() {

        String[] map = gameMap.getMap();

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {

                foods[row][col] = map[row].charAt(col) == ' ';
            }
        }
    }


    public boolean hasRemainingFood() {

        for (boolean[] row : foods) {
            for (boolean food : row) {

                if (food) {
                    return true;
                }
            }
        }

        return false;
    }

    public int getScore() {
        return score;
    }

    public void resetFoods() {
        score = 0;
        loadFoods();
    }

    public List<FoodResult> eatFood(PlayerPosition player) {

        List<FoodResult> results = new ArrayList<>();

        int x = player.getX();
        int y = player.getY();

        int left = x / tileSize;
        int right = (x + tileSize - 1) / tileSize;
        int top = y / tileSize;
        int bottom = (y + tileSize - 1) / tileSize;

        for (int row = top; row <= bottom; row++) {
            for (int col = left; col <= right; col++) {

                if (row < 0 || row >= foods.length || col < 0 || col >= foods[row].length) {
                    continue;
                }

                if (foods[row][col]) {

                    int foodX = col * tileSize + 14;
                    int foodY = row * tileSize + 14;

                    boolean collision = x < foodX + 4 && x + tileSize > foodX && y < foodY + 4 && y + tileSize > foodY;

                    if (collision) {

                        foods[row][col] = false;
                        score += 10;

                        results.add(new FoodResult(row, col, score));
                    }
                }
            }
        }

        return results;
    }

    private void loadGhosts() {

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

                    int x = col * tileSize;
                    int y = row * tileSize;

                    ghosts.add(
                            new GhostPosition(type, x, y)
                    );
                }
            }
        }
    }

    public void resetGhosts() {
        loadGhosts();
    }

    public boolean setPlayerReady(int playerId) {

        if (gameStarted) {
            return false;
        }

        if (playerId == 1) {
            player1Ready = true;
        } else if (playerId == 2) {
            player2Ready = true;
        } else {
            return false;
        }

        return true;
    }

    public boolean arePlayersReady() {
        return player1Ready && player2Ready;
    }

    public void resetReadyPlayers() {
        player1Ready = false;
        player2Ready = false;
    }

    public void resetGame() {
        stopGame();
        resetPlayers();
        resetFoods();
        resetGhosts();
        resetReadyPlayers();
    }

    public void playerDisconnected() {
        stopGame();
        resetReadyPlayers();
    }


}