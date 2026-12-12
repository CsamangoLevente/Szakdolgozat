package hu.server.model;

import hu.common.model.GameMap;
import hu.common.model.Direction;
import hu.common.model.GhostType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GhostAI {

    private final GameMap gameMap;

    private final CollisionManager collisionManager;

    private final int tileSize;

    private final int ghostSpeed;

    private final double ghostAggression;

    private final Random random = new Random();

    public GhostAI(GameMap gameMap, CollisionManager collisionManager, int tileSize, int ghostSpeed, double ghostAggression) {
        this.gameMap = gameMap;
        this.collisionManager = collisionManager;
        this.tileSize = tileSize;
        this.ghostSpeed = ghostSpeed;
        this.ghostAggression = ghostAggression;
    }

    private int manhattanDistance(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private PlayerPosition getNearestPlayer(GhostPosition ghost, PlayerPosition player1, PlayerPosition player2) {
        if (player1.getLives() <= 0 && player2.getLives() <= 0) {
            return null;
        }
        if (player1.getLives() <= 0) {
            return player2;
        }
        if (player2.getLives() <= 0) {
            return player1;
        }
        int distance1 = manhattanDistance(ghost.getX(), ghost.getY(), player1.getX(), player1.getY());
        int distance2 = manhattanDistance(ghost.getX(), ghost.getY(), player2.getX(), player2.getY());
        if (distance1 <= distance2) {
            return player1;
        }
        return player2;
    }

    private int[] ghostTarget(GhostPosition ghost, PlayerPosition target) {
        int tx = target.getX();
        int ty = target.getY();
        Direction direction = target.getDirection();
        if (direction == null) {
            direction = Direction.RIGHT;
        }
        switch (ghost.getType()) {
            case RED -> {
                // A Pac-Man aktuális pozíciója.
            }
            case PINK -> {
                tx += direction.getDx() * tileSize * 4;
                ty += direction.getDy() * tileSize * 4;
            }
            case BLUE -> {
                tx += direction.getDx() * tileSize * 2;
                ty += direction.getDy() * tileSize * 2;
                int noiseTiles = (int) Math.round((1.0 - ghostAggression) * 2.0);
                int dx = random.nextInt(noiseTiles * 2 + 1) - noiseTiles;
                int dy = random.nextInt(noiseTiles * 2 + 1) - noiseTiles;
                tx += dx * tileSize;
                ty += dy * tileSize;
            }
            case ORANGE -> {
                int distance = manhattanDistance(ghost.getX(), ghost.getY(), target.getX(), target.getY());
                int fleeTiles = (int) Math.round(2 + (1.0 - ghostAggression) * 6.0);
                if (distance < tileSize * fleeTiles) {
                    tx = 0;
                    ty = (gameMap.getMap().length - 1) * tileSize;
                }
            }
        }
        int maxX = (gameMap.getMap()[0].length() - 1) * tileSize;
        int maxY = (gameMap.getMap().length - 1) * tileSize;
        tx = Math.max(0, Math.min(tx, maxX));
        ty = Math.max(0, Math.min(ty, maxY));
        return new int[]{tx, ty};
    }

    public Direction chooseGhostDirection(GhostPosition ghost, PlayerPosition player1, PlayerPosition player2) {
        List<Direction> possibleDirections = new ArrayList<>();
        int x = ghost.getX();
        int y = ghost.getY();
        Direction currentDirection = ghost.getDirection();
        for (Direction direction : Direction.values()) {
            int nextX = x + direction.getDx() * ghostSpeed;
            int nextY = y + direction.getDy() * ghostSpeed;
            if (!collisionManager.hasCollision(nextX, nextY)) {
                possibleDirections.add(direction);
            }
        }
        if (possibleDirections.isEmpty()) {
            return null;
        }
        if (currentDirection != null && possibleDirections.size() > 1) {
            possibleDirections.remove(currentDirection.opposite());
        }
        double baseRandomness = (ghost.getType() == GhostType.BLUE) ? 0.25 : 0.12;
        double randomness = baseRandomness + (1.0 - ghostAggression) * 0.45;
        randomness = Math.min(0.90, Math.max(0.0, randomness));
        if (random.nextDouble() < randomness) {
            return possibleDirections.get(random.nextInt(possibleDirections.size()));
        }
        PlayerPosition target = getNearestPlayer(ghost, player1, player2);
        if (target == null) {
            return possibleDirections.get(random.nextInt(possibleDirections.size()));
        }
        int[] targetPosition = ghostTarget(ghost, target);
        Direction bestDirection = possibleDirections.getFirst();
        int bestDistance = Integer.MAX_VALUE;
        for (Direction direction : possibleDirections) {
            int nextX = x + direction.getDx() * ghostSpeed;
            int nextY = y + direction.getDy() * ghostSpeed;
            int distance = manhattanDistance(nextX, nextY, targetPosition[0], targetPosition[1]);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestDirection = direction;
            }
        }
        return bestDirection;
    }
}