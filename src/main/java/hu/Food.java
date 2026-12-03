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
        GameObject food = new GameObject(null, x, y, 4, 4);
        foods.add(food);
        foodGrid[row][col] = food;
    }


    public void removeFood(int row, int col) {
        if (row < 0 || row >= foodGrid.length || col < 0 || col >= foodGrid[row].length) {
            return;
        }

        GameObject food = foodGrid[row][col];

        if (food != null) {
            foods.remove(food);
            foodGrid[row][col] = null;
        }
    }

    public HashSet<GameObject> getFoods() {
        return foods;
    }
}
