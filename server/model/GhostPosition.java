
package hu.server.model;

import hu.common.model.Direction;
import hu.common.model.GhostType;

public class GhostPosition {

    private final GhostType type;
    private int x;
    private int y;
    private Direction direction;

    public GhostPosition(GhostType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public GhostType getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}
