
package hu;

import java.util.HashSet;

public class Food {

    private final HashSet<GameObject> foods = new HashSet<>();
    private final GameObject[][] foodGrid;

    private final int tileSize;

    public Food(int rowCount, int columnCount, int tileSize) {
        this.tileSize = tileSize;
        foodGrid = new GameObject[rowCount][columnCount];
    }

    public void addFood(int row, int col) {
        int x = col * tileSize + 14;
        int y = row * tileSize + 14;
        GameObject food = new GameObject(null, x, y, 4, 4, tileSize);
        foods.add(food);
        foodGrid[row][col] = food;
    }

    public int eatFood(PacMan pacman) {
        int left = Math.max(0, pacman.getX() / tileSize);
        int right = Math.min(foodGrid[0].length - 1, (pacman.getX() + pacman.getWidth() - 1) / tileSize);
        int top = Math.max(0, pacman.getY() / tileSize);
        int bottom = Math.min(foodGrid.length - 1, (pacman.getY() + pacman.getHeight() - 1) / tileSize);
        for (int row = top; row <= bottom; row++) {
            for (int col = left; col <= right; col++) {
                GameObject food = foodGrid[row][col];
                if (food != null && collision(pacman, food)) {
                    foods.remove(food);
                    foodGrid[row][col] = null;
                    return 10;
                }
            }
        }
        return 0;
    }

    private boolean collision(GameObject a, GameObject b) {
        return a.getX() < b.getX() + b.getWidth() && a.getX() + a.getWidth() > b.getX() && a.getY() < b.getY() + b.getHeight() && a.getY() + a.getHeight() > b.getY();
    }

    public HashSet<GameObject> getFoods() {
        return foods;
    }

    public boolean isEmpty() {
        return foods.isEmpty();
    }
}
