package hu.arcadefx.models.games.snakegame;

import java.util.Objects;

public class Food {

    private Tile position;

    public Food(Tile position) {
        this.position = Objects.requireNonNull(position);
    }

    public Tile getPosition() {
        return position;
    }

    public int getX() {
        return position.getX();
    }

    public int getY() {
        return position.getY();
    }

    public void setPosition(Tile position) {
        this.position = Objects.requireNonNull(position);
    }

    public boolean isAt(Tile tile) {
        return position.equals(tile);
    }
}