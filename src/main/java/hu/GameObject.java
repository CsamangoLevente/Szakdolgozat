package hu;

import javafx.scene.image.Image;

public class GameObject {

    private int x;
    private int y;
    private int width;
    private int height;

    private Image image;

    public int startX;
    public int startY;

    private Direction direction = Direction.UP;

    private int velocityX = 0;
    private int velocityY = 0;

    private final int tileSize;

    public GameObject(Image image, int x, int y, int width, int height, int tileSize) {
        this.setImage(image);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.startX = x;
        this.startY = y;
        this.tileSize = tileSize;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public int getVelocityX() {
        return velocityX;
    }

    public void setVelocity(int velocityX, int velocityY) {
        this.velocityX = velocityX;
        this.velocityY = velocityY;
    }

    public int getVelocityY() {
        return velocityY;
    }

    public void updateDirection(Direction direction) {
        this.direction = direction;
        updateVelocity();
    }

    void updateVelocity() {
        int speed = tileSize / 4;
        velocityX = direction.getDx() * speed;
        velocityY = direction.getDy() * speed;
    }

    void reset() {
        this.x = startX;
        this.y = startY;
    }
}
