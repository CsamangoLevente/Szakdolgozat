package hu.client.model;

import hu.common.model.GhostType;
import javafx.scene.image.Image;

public class Ghost extends GameObject {

    private final GhostType type;

    public Ghost(Image image, int x, int y, int width, int height, GhostType type) {
        super(image, x, y, width, height);
        this.type = type;
    }

    public GhostType getType() {
        return type;
    }
}
