package tetris.render;

import tetris.game.Board;

public final class Layout {

    public static final float WIDTH = 1280f;
    public static final float HEIGHT = 720f;

    public static final float CELL = 32f;
    public static final float BOARD_W = Board.COLS * CELL;
    public static final float BOARD_H = Board.VISIBLE_ROWS * CELL;
    public static final float BOARD_X = (WIDTH - BOARD_W) / 2f;
    public static final float BOARD_Y = (HEIGHT - BOARD_H) / 2f;

    public static final float PANEL_W = 200f;
    public static final float FRAME = 8f;
    private static final float PANEL_GAP = 20f;
    public static final float PANEL_TOP = BOARD_Y - FRAME;
    public static final float PANEL_BOTTOM = BOARD_Y + BOARD_H + FRAME;
    public static final float LEFT_PANEL_X = BOARD_X - FRAME - PANEL_GAP - PANEL_W;
    public static final float RIGHT_PANEL_X = BOARD_X + BOARD_W + FRAME + PANEL_GAP;

    private static final float[][] LEVEL_COLORS = {
        {0.22f, 0.63f, 1.00f}, {0.22f, 0.23f, 1.00f}, {0.61f, 0.22f, 1.00f}, {1.00f, 0.22f, 0.99f},
        {1.00f, 0.22f, 0.59f}, {1.00f, 0.24f, 0.22f}, {1.00f, 0.64f, 0.22f}, {0.96f, 1.00f, 0.22f},
        {0.56f, 1.00f, 0.22f}, {0.22f, 1.00f, 0.27f}, {0.22f, 1.00f, 0.67f}, {0.22f, 0.93f, 1.00f},
    };

    private Layout() {
    }

    public static float cellX(int col) {
        return BOARD_X + col * CELL;
    }

    public static float cellY(int row) {
        return BOARD_Y + (row - Board.HIDDEN_ROWS) * CELL;
    }

    public static float[] levelColor(int level) {
        return LEVEL_COLORS[(level - 1) % LEVEL_COLORS.length];
    }
}
