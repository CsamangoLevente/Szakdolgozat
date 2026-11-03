package hu;

import javafx.scene.image.Image;

public class Ghost extends GameObject {

    private final GhostType type;

    public Ghost(Image image, int x, int y, int width, int height, int tileSize, GhostType type) {
        super(image, x, y, width, height, tileSize);
        this.type = type;
    }

    public GhostType getType() {
        return type;
    }
}
