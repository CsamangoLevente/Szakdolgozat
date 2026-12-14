package hu.arcadefx.views.games.snakegame;

import javafx.scene.image.Image;

import java.net.URL;

public class GameImages {

    private static final String IMAGE_PATH = "/images/SnakeGame/";

    private final Image backgroundTile;
    private final Image fenceStraight;
    private final Image fenceCorner;
    private final Image appleImage;

    private final Image headImg;
    private final Image tailImg;
    private final Image straightImg;
    private final Image cornerImg;

    public GameImages() {

        backgroundTile = loadImage("grass.png");

        fenceStraight = loadImage("fence_straight.png");
        fenceCorner = loadImage("fence_corner.png");

        appleImage = loadImage("apple.png");

        headImg = loadImage("snake_head.png");
        tailImg = loadImage("snake_tail.png");
        straightImg = loadImage("snake_straight.png");
        cornerImg = loadImage("snake_corner.png");
    }

    private Image loadImage(String fileName) {
        URL url = GameImages.class.getResource(IMAGE_PATH + fileName);
        if (url == null) {
            throw new IllegalStateException("Hiányzó resource: " + IMAGE_PATH + fileName);
        }
        Image image = new Image(url.toExternalForm());
        if (image.isError()) {
            throw new IllegalStateException("Sikertelen képbetöltés: " + IMAGE_PATH + fileName, image.getException());
        }
        return image;
    }

    public Image getBackgroundTile() {
        return backgroundTile;
    }

    public Image getFenceStraight() {
        return fenceStraight;
    }

    public Image getFenceCorner() {
        return fenceCorner;
    }

    public Image getAppleImage() {
        return appleImage;
    }

    public Image getHeadImg() {
        return headImg;
    }

    public Image getTailImg() {
        return tailImg;
    }

    public Image getStraightImg() {
        return straightImg;
    }

    public Image getCornerImg() {
        return cornerImg;
    }
}