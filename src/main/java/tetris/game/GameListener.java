package tetris.game;

public interface GameListener {

    record ClearResult(int lines, int points) {
    }

    default void pieceLocked(Piece piece) {
    }

    default void hardDropped(Piece piece, int distance) {
    }

    default void linesCleared(Board board, int[] rows, ClearResult result) {
    }

    default void levelUp(int level) {
    }

    default void gameOver() {
    }
}
