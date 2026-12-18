package tetris.game;

public final class Piece {

    public final TetrominoType type;
    public int rotation;
    public int x;
    public int y;

    public Piece(TetrominoType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public int cellX(int i) {
        return x + type.cells(rotation)[i][0];
    }

    public int cellY(int i) {
        return y + type.cells(rotation)[i][1];
    }
}
