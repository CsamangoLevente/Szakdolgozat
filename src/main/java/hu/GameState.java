
package hu;

public class GameState {

    private int score = 0;
    private int lives1 = 3;
    private int lives2 = 3;
    private boolean gameOver = false;
    private boolean started = false;
    private boolean gameWon = false;

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getLives1() {
        return lives1;
    }

    public int getLives2() {
        return lives2;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public boolean isStarted() {
        return started;
    }

    public void addScore(int points) {
        score += points;
    }

    public void loseLife(int player) {
        if (player == 1 && lives1 > 0) {
            lives1--;
        } else if (player == 2 && lives2 > 0) {
            lives2--;
        }

        if (lives1 <= 0 && lives2 <= 0) {
            gameOver = true;
        }
    }

    public void start() {
        started = true;
    }

    public void pause() {
        started = false;
    }

    public void win() {
        gameWon = true;
        started = false;
    }

    public void lose() {
        gameOver = true;
        started = false;
    }

    public void restart() {
        score = 0;
        lives1 = 3;
        lives2 = 3;
        gameOver = false;
        started = false;
        gameWon = false;
    }


    public void setLives(int playerId, int lives) {
        if (playerId == 1) {
            lives1 = lives;
        } else if (playerId == 2) {
            lives2 = lives;
        }

        if (lives1 <= 0 && lives2 <= 0) {
            gameOver = true;
        }
    }

}
