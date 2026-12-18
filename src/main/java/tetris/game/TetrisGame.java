package tetris.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import tetris.game.GameListener.ClearResult;

public final class TetrisGame {

    public enum Phase { FALLING, CLEARING, GAME_OVER }

    private static final int PREVIEW_COUNT = 5;
    private static final float CLEAR_DURATION = 0.40f;
    private static final float LOCK_DELAY = 0.50f;
    private static final int MAX_LOCK_RESETS = 15;
    private static final int LINES_PER_LEVEL = 10;
    private static final int[] LINE_POINTS = {0, 100, 300, 500, 800};
    private static final int MAX_GRAVITY_LEVEL = 20;
    private static final double GRAVITY_BASE = 0.8;
    private static final double GRAVITY_STEP = 0.007;
    private static final int SPAWN_ROW = Board.HIDDEN_ROWS - 2;

    private final Board board = new Board();
    private final Random random = new Random();
    private final List<TetrominoType> bag = new ArrayList<>();
    private final ArrayDeque<TetrominoType> queue = new ArrayDeque<>();
    private GameListener listener = new GameListener() { };

    private Phase phase = Phase.GAME_OVER;
    private Piece current;
    private TetrominoType held;
    private boolean holdUsed;

    private float gravityTimer;
    private float lockTimer;
    private int lockResets;
    private int lowestRow;
    private float clearTimer;
    private int[] clearingRows = new int[0];

    private int score;
    private int lines;
    private int level;
    private int startLevel;
    private float elapsed;

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    public void reset(int startLevel) {
        board.clear();
        bag.clear();
        queue.clear();
        held = null;
        score = 0;
        lines = 0;
        this.startLevel = startLevel;
        level = startLevel;
        elapsed = 0f;
        clearingRows = new int[0];
        phase = Phase.FALLING;
        spawn(nextFromQueue());
    }

    private TetrominoType nextFromQueue() {
        while (queue.size() <= PREVIEW_COUNT) {
            if (bag.isEmpty()) {
                Collections.addAll(bag, TetrominoType.values());
                Collections.shuffle(bag, random);
            }
            queue.add(bag.remove(bag.size() - 1));
        }
        return queue.poll();
    }

    private void spawn(TetrominoType type) {
        current = new Piece(type, type.spawnColumn(), SPAWN_ROW);
        gravityTimer = 0f;
        lockTimer = 0f;
        lockResets = 0;
        lowestRow = current.y;
        if (board.collides(current, 0, 0)) {
            phase = Phase.GAME_OVER;
            listener.gameOver();
        }
    }

    public void update(float elapsedTime) {
        if (phase == Phase.GAME_OVER) {
            return;
        }
        if (phase == Phase.CLEARING) {
            clearTimer -= elapsedTime;
            if (clearTimer <= 0f) {
                board.removeFullRows();
                clearingRows = new int[0];
                phase = Phase.FALLING;
                holdUsed = false;
                spawn(nextFromQueue());
            }
            return;
        }

        elapsed += elapsedTime;
        if (board.collides(current, 0, 1)) {
            gravityTimer = 0f;
            lockTimer += elapsedTime;
            if (lockTimer >= LOCK_DELAY) {
                lockCurrent();
            }
            return;
        }

        float interval = gravityInterval();
        gravityTimer += elapsedTime;
        while (gravityTimer >= interval && !board.collides(current, 0, 1)) {
            gravityTimer -= interval;
            current.y++;
            onPieceDescended();
        }
    }

    private float gravityInterval() {
        int n = Math.min(level, MAX_GRAVITY_LEVEL) - 1;
        return (float) Math.pow(GRAVITY_BASE - n * GRAVITY_STEP, n);
    }

    private void onPieceDescended() {
        if (current.y > lowestRow) {
            lowestRow = current.y;
            lockResets = 0;
            lockTimer = 0f;
        }
    }

    private void resetLockDelay() {
        if (lockResets < MAX_LOCK_RESETS) {
            lockResets++;
            lockTimer = 0f;
        }
    }

    public void move(int dx) {
        if (phase != Phase.FALLING || board.collides(current, dx, 0)) {
            return;
        }
        current.x += dx;
        resetLockDelay();
    }

    public void rotate(boolean clockwise) {
        if (phase != Phase.FALLING) {
            return;
        }
        int target = (current.rotation + (clockwise ? 1 : 3)) % 4;
        for (int[] kick : current.type.kicks(current.rotation, clockwise)) {
            int dx = kick[0];
            int dy = -kick[1];
            if (!board.collides(current.type, target, current.x + dx, current.y + dy)) {
                current.rotation = target;
                current.x += dx;
                current.y += dy;
                resetLockDelay();
                onPieceDescended();
                return;
            }
        }
    }

    public void softDrop() {
        if (phase != Phase.FALLING || board.collides(current, 0, 1)) {
            return;
        }
        current.y++;
        score++;
        gravityTimer = 0f;
        onPieceDescended();
    }

    public void hardDrop() {
        if (phase != Phase.FALLING) {
            return;
        }
        int distance = board.dropDistance(current);
        if (distance > 0) {
            current.y += distance;
            score += 2 * distance;
        }
        listener.hardDropped(current, distance);
        lockCurrent();
    }

    public void hold() {
        if (phase != Phase.FALLING || holdUsed) {
            return;
        }
        TetrominoType previous = held;
        held = current.type;
        spawn(previous != null ? previous : nextFromQueue());
        holdUsed = true;
    }

    private void lockCurrent() {
        board.lock(current);
        listener.pieceLocked(current);

        boolean aboveVisible = true;
        for (int i = 0; i < 4; i++) {
            aboveVisible &= current.cellY(i) < Board.HIDDEN_ROWS;
        }

        int[] rows = board.fullRows();
        if (rows.length > 0) {
            score(rows);
            clearingRows = rows;
            clearTimer = CLEAR_DURATION;
            phase = Phase.CLEARING;
        } else {
            if (aboveVisible) {
                phase = Phase.GAME_OVER;
                listener.gameOver();
            } else {
                holdUsed = false;
                spawn(nextFromQueue());
            }
        }
    }

    private void score(int[] rows) {
        int count = rows.length;
        int points = LINE_POINTS[count] * level;
        score += points;
        listener.linesCleared(board, rows, new ClearResult(count, points));

        lines += count;
        int newLevel = startLevel + lines / LINES_PER_LEVEL;
        if (newLevel > level) {
            level = newLevel;
            listener.levelUp(level);
        }
    }

    public Board board() {
        return board;
    }

    public Phase phase() {
        return phase;
    }

    public Piece current() {
        return current;
    }

    public int ghostRow() {
        return current.y + board.dropDistance(current);
    }

    public TetrominoType held() {
        return held;
    }

    public boolean holdUsed() {
        return holdUsed;
    }

    public Iterable<TetrominoType> preview() {
        return queue;
    }

    public float lockProgress() {
        return Math.min(lockTimer / LOCK_DELAY, 1f);
    }

    public int[] clearingRows() {
        return clearingRows;
    }

    public float clearProgress() {
        return phase == Phase.CLEARING ? 1f - Math.max(clearTimer, 0f) / CLEAR_DURATION : 0f;
    }

    public int score() {
        return score;
    }

    public int lines() {
        return lines;
    }

    public int level() {
        return level;
    }

    public float elapsedSeconds() {
        return elapsed;
    }
}
