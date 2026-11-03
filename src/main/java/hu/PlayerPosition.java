
package hu;

public class PlayerPosition {

    private final int playerId;
    private int x;
    private int y;

    //A Pac-Man aktuális mozgásiránya
    private Direction direction = null;

    //A játékos által utoljára kért irány
    private Direction requestedDirection = null;


    public PlayerPosition(int playerId, int x, int y) {
        this.playerId = playerId;
        this.x = x;
        this.y = y;
    }


    public int getPlayerId() {
        return playerId;
    }


    public synchronized int getX() {
        return x;
    }


    public synchronized int getY() {
        return y;
    }


    public synchronized void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }


    public synchronized Direction getDirection() {
        return direction;
    }


    public synchronized void setDirection(Direction direction) {
        this.direction = direction;
    }


    public synchronized Direction getRequestedDirection() {
        return requestedDirection;
    }

    public synchronized void setRequestedDirection(Direction requestedDirection) {
        this.requestedDirection = requestedDirection;
    }
}
