package tetris.game;

public enum TetrominoType {

    I(4, new int[][] {{0, 1}, {1, 1}, {2, 1}, {3, 1}}, 0.10f, 0.85f, 1.00f),
    O(2, new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}}, 1.00f, 0.82f, 0.10f),
    T(3, new int[][] {{1, 0}, {0, 1}, {1, 1}, {2, 1}}, 0.72f, 0.28f, 1.00f),
    S(3, new int[][] {{1, 0}, {2, 0}, {0, 1}, {1, 1}}, 0.20f, 0.92f, 0.30f),
    Z(3, new int[][] {{0, 0}, {1, 0}, {1, 1}, {2, 1}}, 1.00f, 0.18f, 0.24f),
    J(3, new int[][] {{0, 0}, {0, 1}, {1, 1}, {2, 1}}, 0.18f, 0.38f, 1.00f),
    L(3, new int[][] {{2, 0}, {0, 1}, {1, 1}, {2, 1}}, 1.00f, 0.52f, 0.08f);

    private static final int[][][] KICKS_JLSTZ = {
        {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}},
        {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
        {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
        {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},
        {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},
        {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}},
        {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
        {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},
    };

    private static final int[][][] KICKS_I = {
        {{0, 0}, {-2, 0}, {1, 0}, {-2, -1}, {1, 2}},
        {{0, 0}, {-1, 0}, {2, 0}, {-1, 2}, {2, -1}},
        {{0, 0}, {-1, 0}, {2, 0}, {-1, 2}, {2, -1}},
        {{0, 0}, {2, 0}, {-1, 0}, {2, 1}, {-1, -2}},
        {{0, 0}, {2, 0}, {-1, 0}, {2, 1}, {-1, -2}},
        {{0, 0}, {1, 0}, {-2, 0}, {1, -2}, {-2, 1}},
        {{0, 0}, {1, 0}, {-2, 0}, {1, -2}, {-2, 1}},
        {{0, 0}, {-2, 0}, {1, 0}, {-2, -1}, {1, 2}},
    };

    private static final int[][] NO_KICK = {{0, 0}};

    private final int size;
    private final int[][][] cells = new int[4][4][2];
    private final float[] color;

    TetrominoType(int size, int[][] base, float r, float g, float b) {
        this.size = size;
        this.color = new float[] {r, g, b};
        cells[0] = base;
        for (int rotation = 1; rotation < 4; rotation++) {
            for (int i = 0; i < 4; i++) {
                cells[rotation][i][0] = size - 1 - cells[rotation - 1][i][1];
                cells[rotation][i][1] = cells[rotation - 1][i][0];
            }
        }
    }

    public int[][] cells(int rotation) {
        return cells[rotation];
    }

    public int[][] kicks(int fromRotation, boolean clockwise) {
        if (this == O) {
            return NO_KICK;
        }
        int index = fromRotation * 2 + (clockwise ? 0 : 1);
        return this == I ? KICKS_I[index] : KICKS_JLSTZ[index];
    }

    public float[] color() {
        return color;
    }

    public int spawnColumn() {
        return (Board.COLS - size) / 2;
    }
}
