package tetris.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import tetris.game.Board;
import tetris.game.GameListener;
import tetris.game.Piece;
import tetris.game.TetrominoType;

public final class Effects implements GameListener {

    public static final class Popup {
        public final String text;
        public final float x;
        public float y;
        public final float scale;
        public final float[] color;
        public float age;

        Popup(String text, float x, float y, float scale, float[] color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.scale = scale;
            this.color = color;
        }
    }

    public static final float POPUP_LIFE = 1.4f;
    private static final float POPUP_RISE_SPEED = 40f;
    private static final float POPUP_LINE_HEIGHT = 38f;
    private static final float POPUP_MIN_Y = 110f;
    private static final float LEVEL_POPUP_Y = 60f;
    private static final float POPUP_TEXT = 3f;
    private static final float BIG_POPUP_TEXT = 4f;
    private static final float[] WHITE = {1f, 1f, 1f};
    private static final float[] GOLD = {1f, 0.85f, 0.3f};
    private static final String[] LINE_NAMES = {"", "SZIMPLA", "DUPLA", "TRIPLA", "TETRIS!"};

    private static final float SHAKE_DECAY = 9f;
    private static final float FLASH_DECAY = 4f;
    private static final float LOCK_GLOW_DECAY = 4f;
    private static final float SHAKE_SPEED_X = 83f;
    private static final float SHAKE_SPEED_Y = 67f;

    private static final int DROP_SPARKS = 3;
    private static final float DROP_SPREAD = 260f;
    private static final float DROP_LIFT = 160f;
    private static final float DROP_LIFE = 0.4f;
    private static final float DROP_SIZE = 10f;
    private static final float DROP_SHAKE = 0.35f;
    private static final int MAX_DROP_SHAKE_ROWS = 12;

    private static final int CLEAR_SPARKS = 7;
    private static final float CLEAR_SPREAD = 700f;
    private static final float CLEAR_LIFT = 520f;
    private static final float CLEAR_LIFE = 0.9f;
    private static final float CLEAR_SIZE = 14f;
    private static final float CLEAR_SHAKE = 0.8f;

    private static final int LEVEL_SPARKS = 160;
    private static final float LEVEL_SPREAD = 300f;
    private static final float LEVEL_LIFT = 1400f;
    private static final float LEVEL_LIFE = 1.2f;
    private static final float LEVEL_SIZE = 13f;

    private static final float GAME_OVER_SHAKE = 14f;

    private final ParticleSystem particles = new ParticleSystem();
    private final List<Popup> popups = new ArrayList<>();
    private final float[][] lockGlow = new float[Board.ROWS][Board.COLS];
    private final Random random = new Random();

    private float time;
    private float shake;
    private float flash;

    public void reset() {
        particles.clear();
        popups.clear();
        for (float[] row : lockGlow) {
            Arrays.fill(row, 0f);
        }
        shake = 0f;
        flash = 0f;
    }

    public void update(float elapsedTime) {
        time += elapsedTime;
        shake *= (float) Math.exp(-SHAKE_DECAY * elapsedTime);
        flash *= (float) Math.exp(-FLASH_DECAY * elapsedTime);
        for (float[] row : lockGlow) {
            for (int col = 0; col < row.length; col++) {
                row[col] = Math.max(0f, row[col] - elapsedTime * LOCK_GLOW_DECAY);
            }
        }
        particles.update(elapsedTime);
        Iterator<Popup> iterator = popups.iterator();
        while (iterator.hasNext()) {
            Popup popup = iterator.next();
            popup.age += elapsedTime;
            if (popup.age > POPUP_LIFE) {
                iterator.remove();
                continue;
            }
            popup.y -= POPUP_RISE_SPEED * elapsedTime;
        }
    }

    private void spark(float x, float y, float spread, float lift, float life, float size, float[] color) {
        particles.spawn(x, y,
                (random.nextFloat() - 0.5f) * spread,
                -random.nextFloat() * lift,
                life * (0.5f + random.nextFloat()),
                size * (0.5f + random.nextFloat()),
                color);
    }

    @Override
    public void pieceLocked(Piece piece) {
        for (int i = 0; i < 4; i++) {
            if (piece.cellY(i) >= 0) {
                lockGlow[piece.cellY(i)][piece.cellX(i)] = 1f;
            }
        }
    }

    @Override
    public void hardDropped(Piece piece, int distance) {
        if (distance == 0) {
            return;
        }
        float[] color = piece.type.color();
        for (int i = 0; i < 4; i++) {
            float x = Layout.cellX(piece.cellX(i));
            float bottom = Layout.cellY(piece.cellY(i)) + Layout.CELL;
            for (int n = 0; n < DROP_SPARKS; n++) {
                spark(x + random.nextFloat() * Layout.CELL, bottom, DROP_SPREAD, DROP_LIFT, DROP_LIFE, DROP_SIZE, color);
            }
        }
        shake += Math.min(distance, MAX_DROP_SHAKE_ROWS) * DROP_SHAKE;
    }

    @Override
    public void linesCleared(Board board, int[] rows, ClearResult result) {
        for (int row : rows) {
            for (int col = 0; col < Board.COLS; col++) {
                float[] color = TetrominoType.values()[board.get(col, row) - 1].color();
                for (int n = 0; n < CLEAR_SPARKS; n++) {
                    spark(Layout.cellX(col) + random.nextFloat() * Layout.CELL,
                            Layout.cellY(row) + random.nextFloat() * Layout.CELL,
                            CLEAR_SPREAD, CLEAR_LIFT, CLEAR_LIFE, CLEAR_SIZE, color);
                }
            }
        }
        int lines = result.lines();
        shake += lines * lines * CLEAR_SHAKE;
        flash = Math.max(flash, lines / 4f);

        popups.clear();
        float centerX = Layout.BOARD_X + Layout.BOARD_W / 2f;
        float y = Math.max(Layout.cellY(rows[0]), Layout.BOARD_Y + POPUP_MIN_Y);
        boolean tetris = lines == 4;
        popups.add(new Popup(LINE_NAMES[lines], centerX, y, tetris ? BIG_POPUP_TEXT : POPUP_TEXT, tetris ? GOLD : WHITE));
        popups.add(new Popup("+" + result.points(), centerX, y + POPUP_LINE_HEIGHT, POPUP_TEXT, WHITE));
    }

    @Override
    public void levelUp(int level) {
        flash = 1f;
        float bottom = Layout.BOARD_Y + Layout.BOARD_H;
        for (int n = 0; n < LEVEL_SPARKS; n++) {
            spark(Layout.BOARD_X + random.nextFloat() * Layout.BOARD_W, bottom,
                    LEVEL_SPREAD, LEVEL_LIFT, LEVEL_LIFE, LEVEL_SIZE, GOLD);
        }
        popups.add(new Popup("SZINT " + level, Layout.BOARD_X + Layout.BOARD_W / 2f,
                Layout.BOARD_Y + LEVEL_POPUP_Y, BIG_POPUP_TEXT, GOLD));
    }

    @Override
    public void gameOver() {
        shake += GAME_OVER_SHAKE;
    }

    public ParticleSystem particles() {
        return particles;
    }

    public List<Popup> popups() {
        return popups;
    }

    public float lockGlow(int col, int row) {
        return lockGlow[row][col];
    }

    public float flash() {
        return flash;
    }

    public float shakeX() {
        return (float) Math.sin(time * SHAKE_SPEED_X) * shake;
    }

    public float shakeY() {
        return (float) Math.cos(time * SHAKE_SPEED_Y) * shake;
    }
}
