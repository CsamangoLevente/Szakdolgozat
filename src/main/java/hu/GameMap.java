
package hu;

public class GameMap {

    // X = wall, O = skip, P = pac man, ' ' = food
    // Ghosts: b = blue, o = orange, p = pink, r = red
    private final String[] map = {
            "XXXXXXXXXXXXXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "O       bpo       O",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X    P P    X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
    };

    private boolean[][] wall;

    public String[] getMap() {
        return map;
    }


    public void loadWalls() {
        wall = new boolean[map.length][map[0].length()];
        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length(); c++) {

                wall[r][c] = map[r].charAt(c) == 'X';
            }
        }
    }


    public boolean isWall(int row, int col) {
        return wall[row][col];
    }



    public int[][] getPacManStartPositions(int tileSize) {
        int[][] positions = new int[2][2];
        int playerCount = 0;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                if (map[row].charAt(col) == 'P') {
                    if (playerCount >= 2) {
                        throw new IllegalStateException(
                                "A térképen kettőnél több Pac-Man található!"
                        );
                    }
                    positions[playerCount][0] = col * tileSize;
                    positions[playerCount][1] = row * tileSize;

                    playerCount++;
                }
            }
        }
        if (playerCount != 2) {
            throw new IllegalStateException(
                    "A térképen pontosan két Pac-Man kezdőpozíció szükséges!"
            );
        }
        return positions;
    }
}
