package hu.server.model;

import hu.common.model.GameMap;

import java.util.List;

public class CollisionManager {

    private final GameMap gameMap;

    private final int tileSize;

    public CollisionManager(GameMap gameMap, int tileSize) {

        this.gameMap = gameMap;

        this.tileSize = tileSize;
    }

    public boolean hasCollision(int x, int y) {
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

    public boolean checkGhostCollision(PlayerPosition player, List<GhostPosition> ghosts) {
        int playerX = player.getX();
        int playerY = player.getY();
        for (GhostPosition ghost : ghosts) {
            int ghostX = ghost.getX();
            int ghostY = ghost.getY();
            boolean collision = playerX < ghostX + tileSize && playerX + tileSize > ghostX && playerY < ghostY + tileSize && playerY + tileSize > ghostY;
            if (collision) {
                return true;
            }
        }
        return false;
    }
}