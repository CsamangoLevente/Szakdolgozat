package hu.arcadefx.models.games.pacman;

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
}
