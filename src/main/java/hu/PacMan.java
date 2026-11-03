
package hu;

import javafx.scene.image.Image;

public class PacMan extends GameObject {

    private final Image upImage;
    private final Image downImage;
    private final Image leftImage;
    private final Image rightImage;

    public PacMan(int x, int y, int width, int height, int tileSize, Image upImage, Image downImage, Image leftImage, Image rightImage) {

        super(rightImage, x, y, width, height, tileSize);

        this.upImage = upImage;
        this.downImage = downImage;
        this.leftImage = leftImage;
        this.rightImage = rightImage;
    }

    public void updateSprite() {
        Image image = switch (getDirection()) {
            case UP -> upImage;
            case DOWN -> downImage;
            case LEFT -> leftImage;
            case RIGHT -> rightImage;
        };
        setImage(image);
    }
}
