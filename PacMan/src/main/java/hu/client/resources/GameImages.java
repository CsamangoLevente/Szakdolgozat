
package hu.client.resources;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.Objects;

public class GameImages {

    private final Image wallImage;

    private final Image blueGhostImage;
    private final Image orangeGhostImage;
    private final Image pinkGhostImage;
    private final Image redGhostImage;

    private final Image pacmanUpImage;
    private final Image pacmanDownImage;
    private final Image pacmanLeftImage;
    private final Image pacmanRightImage;

    public GameImages() {

        wallImage = loadImage("wall.png");

        blueGhostImage = loadImage("blueGhost.png");
        orangeGhostImage = loadImage("orangeGhost.png");
        pinkGhostImage = loadImage("pinkGhost.png");
        redGhostImage = loadImage("redGhost.png");

        pacmanUpImage = loadImage("pacmanUp.png");
        pacmanDownImage = loadImage("pacmanDown.png");
        pacmanLeftImage = loadImage("pacmanLeft.png");
        pacmanRightImage = loadImage("pacmanRight.png");
    }

    private Image loadImage(String name) {

        URL url = GameImages.class.getResource(
                "/hu/client/view/" + name
        );

        if (url == null) {
            url = GameImages.class.getResource("/images/" + name);
        }

        return new Image(
                Objects.requireNonNull(
                        url, "Hiányzó resource: " + name
                ).toExternalForm()
        );
    }

    public Image getWallImage() {
        return wallImage;
    }

    public Image getBlueGhostImage() {
        return blueGhostImage;
    }

    public Image getOrangeGhostImage() {
        return orangeGhostImage;
    }

    public Image getPinkGhostImage() {
        return pinkGhostImage;
    }

    public Image getRedGhostImage() {
        return redGhostImage;
    }

    public Image getPacmanUpImage() {
        return pacmanUpImage;
    }

    public Image getPacmanDownImage() {
        return pacmanDownImage;
    }

    public Image getPacmanLeftImage() {
        return pacmanLeftImage;
    }

    public Image getPacmanRightImage() {
        return pacmanRightImage;
    }
}
