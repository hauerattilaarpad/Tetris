package tetris.game;

public final class Board {

    public static final int COLS = 10;
    public static final int HIDDEN_ROWS = 4;
    public static final int VISIBLE_ROWS = 20;
    public static final int ROWS = HIDDEN_ROWS + VISIBLE_ROWS;

    private final int[][] grid = new int[ROWS][COLS];

    public void clear() {
        for (int[] row : grid) {
            java.util.Arrays.fill(row, 0);
        }
    }

    public int get(int col, int row) {
        if (col < 0 || col >= COLS || row >= ROWS) {
            return -1;
        }
        return row < 0 ? 0 : grid[row][col];
    }

    private boolean isOccupied(int col, int row) {
        return get(col, row) != 0;
    }

    public boolean collides(TetrominoType type, int rotation, int x, int y) {
        for (int[] cell : type.cells(rotation)) {
            if (isOccupied(x + cell[0], y + cell[1])) {
                return true;
            }
        }
        return false;
    }

    public boolean collides(Piece piece, int dx, int dy) {
        return collides(piece.type, piece.rotation, piece.x + dx, piece.y + dy);
    }

    public int dropDistance(Piece piece) {
        int distance = 0;
        while (!collides(piece, 0, distance + 1)) {
            distance++;
        }
        return distance;
    }

    public void lock(Piece piece) {
        for (int i = 0; i < 4; i++) {
            int row = piece.cellY(i);
            if (row >= 0) {
                grid[row][piece.cellX(i)] = piece.type.ordinal() + 1;
            }
        }
    }

    private boolean isRowFull(int row) {
        for (int value : grid[row]) {
            if (value == 0) {
                return false;
            }
        }
        return true;
    }

    public int[] fullRows() {
        int[] rows = new int[4];
        int count = 0;
        for (int row = 0; row < ROWS && count < 4; row++) {
            if (isRowFull(row)) {
                rows[count++] = row;
            }
        }
        return java.util.Arrays.copyOf(rows, count);
    }

    public void removeFullRows() {
        int target = ROWS - 1;
        for (int row = ROWS - 1; row >= 0; row--) {
            if (!isRowFull(row)) {
                if (target != row) {
                    System.arraycopy(grid[row], 0, grid[target], 0, COLS);
                }
                target--;
            }
        }
        for (int row = target; row >= 0; row--) {
            java.util.Arrays.fill(grid[row], 0);
        }
    }
}
