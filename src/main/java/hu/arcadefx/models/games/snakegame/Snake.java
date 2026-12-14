package hu.arcadefx.models.games.snakegame;

import java.util.ArrayList;
import java.util.List;

public class Snake {

    private final List<Tile> body = new ArrayList<>();
    private Direction direction;

    public Snake() {
        reset();
    }

    public void reset() {
        body.clear();
        body.add(new Tile(5, 5));
        body.add(new Tile(4, 5));
        body.add(new Tile(3, 5));
        direction = Direction.RIGHT;
    }

    public List<Tile> getBody() {
        return List.copyOf(body);
    }

    public Tile getHead() {
        return body.getFirst();
    }

    public Tile getTail() {
        return body.getLast();
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLength() {
        return body.size();
    }

    public void changeDirection(Direction newDirection) {
        if (newDirection != null && newDirection != direction.opposite()) {
            direction = newDirection;
        }
    }

    public Tile getNextHead() {
        Tile head = getHead();
        return new Tile(head.getX() + direction.getDx(), head.getY() + direction.getDy());
    }

    public void move(boolean grow) {
        body.addFirst(getNextHead());
        if (!grow) {
            body.removeLast();
        }
    }

    public boolean contains(Tile tile) {
        return body.contains(tile);
    }
}