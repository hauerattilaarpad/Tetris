package tetris.render;

import static tetris.render.Layout.*;

import java.util.List;
import java.util.Locale;

import tetris.engine.BitmapFont;
import tetris.engine.SpriteBatch;
import tetris.game.Board;
import tetris.game.HighScores;
import tetris.game.Piece;
import tetris.game.TetrisGame;
import tetris.game.TetrominoType;

public final class GameRenderer {

    private static final float[] WHITE = {1f, 1f, 1f};
    private static final float[] BLACK = {0f, 0f, 0f};
    private static final float[] PANEL = {0.02f, 0.03f, 0.07f};
    private static final float[] DIM = {0.55f, 0.62f, 0.75f};
    private static final float[] GOLD = {1f, 0.85f, 0.3f};
    private static final float[] RED = {1f, 0.25f, 0.3f};
    private static final TetrominoType[] TYPES = TetrominoType.values();
    private static final TetrominoType[] TITLE_COLORS = {TetrominoType.Z, TetrominoType.L, TetrominoType.O,
        TetrominoType.S, TetrominoType.I, TetrominoType.T};
    private static final String[][] HELP = {{"← →", "MOZGÁS"}, {"↑ / Z", "FORGATÁS"}, {"↓", "GYORSÍT"},
        {"SPACE", "LEDOBÁS"}, {"C", "TARTALÉK"}, {"P", "SZÜNET"}};

    private static final float PANEL_RADIUS = 10f;
    private static final float PANEL_ALPHA = 0.85f;
    private static final float BORDER_WIDTH = 2f;
    private static final float BOARD_BORDER_WIDTH = 3f;
    private static final float BORDER_BRIGHTNESS = 1.2f;
    private static final float FLASH_BRIGHTNESS = 2f;
    private static final float GRID_LINE_WIDTH = 2f;
    private static final float GRID_ALPHA = 0.15f;

    private static final float CELL_RADIUS = 4f;
    private static final float GHOST_INSET = 2f;
    private static final float GHOST_ALPHA = 0.75f;
    private static final float PIECE_BRIGHTNESS = 1.05f;
    private static final float LOCK_BRIGHTNESS = 0.6f;
    private static final float LOCK_GLOW_ALPHA = 0.6f;
    private static final float GLOW_BRIGHTNESS = 2.2f;
    private static final float CLEAR_BAR_OVERHANG = 4f;
    private static final float CLEAR_BAR_ALPHA = 0.8f;

    private static final float SMALL_TEXT = 2f;
    private static final float MEDIUM_TEXT = 3f;
    private static final float LARGE_TEXT = 5f;
    private static final float HEADING_TEXT = 8f;
    private static final float TITLE_TEXT = 18f;
    private static final float HIGHLIGHT = 1.3f;
    private static final float TEXT_GLOW = 1.6f;
    private static final float SHADOW_OFFSET = 0.5f;
    private static final float SHADOW_ALPHA = 0.7f;
    private static final float LINE_GAP = 24f;
    private static final float BLINK_SPEED = 5f;

    private static final float PADDING = 16f;
    private static final float HEADER_Y = 18f;
    private static final float HEADER_HEIGHT = 50f;
    private static final float HOLD_PANEL_HEIGHT = 140f;
    private static final float NEXT_PANEL_HEIGHT = 420f;
    private static final float MINI_CELL = 26f;
    private static final float SMALL_MINI_CELL = 20f;
    private static final float USED_HOLD_ALPHA = 0.35f;
    private static final float NEXT_ALPHA = 0.8f;
    private static final float STAT_ROW_HEIGHT = 82f;
    private static final float STAT_VALUE_OFFSET = 28f;
    private static final float NEXT_ROW_HEIGHT = 70f;
    private static final float HELP_ROW_HEIGHT = 26f;
    private static final float HELP_TEXT_X = 88f;

    private static final float TITLE_Y = 70f;
    private static final float MENU_TOP = 270f;
    private static final float MENU_PANEL_WIDTH = 412f;
    private static final float MENU_PANEL_HEIGHT = 270f;
    private static final float MENU_GAP = 20f;
    private static final float MENU_ROW_HEIGHT = 32f;
    private static final float MENU_TEXT_X = 120f;
    private static final float SCORE_COLUMN_X = 220f;
    private static final float LINES_COLUMN_X = 300f;
    private static final float LEVEL_COLUMN_X = 388f;
    private static final float PROMPT_Y = 590f;

    private static final float DIALOG_WIDTH = 520f;
    private static final float PAUSE_HEIGHT = 240f;
    private static final float GAME_OVER_HEIGHT = 400f;
    private static final float DIM_ALPHA = 0.45f;

    private final SpriteBatch batch;
    private final BitmapFont font;
    private final float[] accent = {0.2f, 0.6f, 1f};

    public GameRenderer(SpriteBatch batch, BitmapFont font) {
        this.batch = batch;
        this.font = font;
    }

    public float[] accent() {
        return accent;
    }

    public void drawPlayfield(TetrisGame game, Effects fx, int bestScore) {
        drawBoardFrame(fx);
        drawLockedCells(game);
        if (game.phase() == TetrisGame.Phase.FALLING) {
            drawGhostAndCurrent(game);
        }
        drawSidePanels(game, bestScore);
    }

    private void panel(float x, float y, float w, float h, float[] borderColor) {
        batch.rect(x, y, w, h, PANEL_RADIUS, PANEL, PANEL_ALPHA);
        batch.outline(x, y, w, h, PANEL_RADIUS, BORDER_WIDTH, borderColor, BORDER_BRIGHTNESS, 1f);
    }

    private void drawBoardFrame(Effects fx) {
        float x = BOARD_X - FRAME, y = BOARD_Y - FRAME, w = BOARD_W + 2 * FRAME, h = BOARD_H + 2 * FRAME;
        batch.rect(x, y, w, h, PANEL_RADIUS, PANEL, PANEL_ALPHA);
        batch.outline(x, y, w, h, PANEL_RADIUS, BOARD_BORDER_WIDTH, accent,
                BORDER_BRIGHTNESS + fx.flash() * FLASH_BRIGHTNESS, 1f);
        float half = GRID_LINE_WIDTH / 2f;
        for (int col = 1; col < Board.COLS; col++) {
            batch.rect(cellX(col) - half, BOARD_Y, GRID_LINE_WIDTH, BOARD_H, 0f, accent, GRID_ALPHA);
        }
        for (int row = 1; row < Board.VISIBLE_ROWS; row++) {
            batch.rect(BOARD_X, BOARD_Y + row * CELL - half, BOARD_W, GRID_LINE_WIDTH, 0f, accent, GRID_ALPHA);
        }
    }

    private void drawLockedCells(TetrisGame game) {
        Board board = game.board();
        float progress = game.clearProgress();
        for (int row = Board.HIDDEN_ROWS; row < Board.ROWS; row++) {
            boolean clearing = false;
            for (int clearingRow : game.clearingRows()) {
                clearing |= clearingRow == row;
            }
            for (int col = 0; col < Board.COLS; col++) {
                int value = board.get(col, row);
                if (value > 0) {
                    float[] color = TYPES[value - 1].color();
                    batch.block(cellX(col), cellY(row), CELL, color, 1f, 1f, clearing ? progress : 0f);
                }
            }
        }
    }

    private void drawGhostAndCurrent(TetrisGame game) {
        Piece piece = game.current();
        float[] color = piece.type.color();
        int ghostOffset = game.ghostRow() - piece.y;
        for (int i = 0; i < 4; i++) {
            int col = piece.cellX(i);
            int row = piece.cellY(i);
            if (ghostOffset > 0 && row + ghostOffset >= Board.HIDDEN_ROWS) {
                batch.outline(cellX(col) + GHOST_INSET, cellY(row + ghostOffset) + GHOST_INSET,
                        CELL - 2 * GHOST_INSET, CELL - 2 * GHOST_INSET, CELL_RADIUS, BORDER_WIDTH,
                        color, 1f, GHOST_ALPHA);
            }
        }
        float brightness = PIECE_BRIGHTNESS + LOCK_BRIGHTNESS * game.lockProgress();
        for (int i = 0; i < 4; i++) {
            if (piece.cellY(i) >= Board.HIDDEN_ROWS) {
                batch.block(cellX(piece.cellX(i)), cellY(piece.cellY(i)), CELL, color, brightness, 1f, 0f);
            }
        }
    }

    private void drawMiniPiece(TetrominoType type, float centerX, float centerY, float cell, float alpha) {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        for (int[] c : type.cells(0)) {
            minX = Math.min(minX, c[0]);
            maxX = Math.max(maxX, c[0]);
            minY = Math.min(minY, c[1]);
            maxY = Math.max(maxY, c[1]);
        }
        float originX = centerX - (minX + maxX + 1) * cell / 2f;
        float originY = centerY - (minY + maxY + 1) * cell / 2f;
        for (int[] c : type.cells(0)) {
            batch.block(originX + c[0] * cell, originY + c[1] * cell, cell, type.color(), 1f, alpha, 0f);
        }
    }

    private void drawSidePanels(TetrisGame game, int bestScore) {
        float left = LEFT_PANEL_X, right = RIGHT_PANEL_X;

        panel(left, PANEL_TOP, PANEL_W, HOLD_PANEL_HEIGHT, accent);
        label("TARTALÉK", left, PANEL_TOP);
        if (game.held() != null) {
            drawMiniPiece(game.held(), left + PANEL_W / 2f, PANEL_TOP + (HEADER_HEIGHT + HOLD_PANEL_HEIGHT) / 2f,
                    MINI_CELL, game.holdUsed() ? USED_HOLD_ALPHA : 1f);
        }

        float statsTop = PANEL_TOP + HOLD_PANEL_HEIGHT + PADDING;
        panel(left, statsTop, PANEL_W, PANEL_BOTTOM - statsTop, accent);
        int seconds = (int) game.elapsedSeconds();
        String[][] stats = {
            {"PONTSZÁM", formatNumber(game.score())},
            {"REKORD", formatNumber(Math.max(bestScore, game.score()))},
            {"SZINT", String.valueOf(game.level())},
            {"SOROK", String.valueOf(game.lines())},
            {"IDŐ", String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)},
        };
        for (int i = 0; i < stats.length; i++) {
            float y = statsTop + i * STAT_ROW_HEIGHT;
            label(stats[i][0], left, y);
            font.draw(batch, stats[i][1], left + PADDING, y + HEADER_Y + STAT_VALUE_OFFSET, MEDIUM_TEXT,
                    i == 0 ? WHITE : accent, HIGHLIGHT, 1f);
        }

        panel(right, PANEL_TOP, PANEL_W, NEXT_PANEL_HEIGHT, accent);
        label("KÖVETKEZŐ", right, PANEL_TOP);
        int index = 0;
        for (TetrominoType type : game.preview()) {
            float centerY = PANEL_TOP + HEADER_HEIGHT + (index + 0.5f) * NEXT_ROW_HEIGHT;
            drawMiniPiece(type, right + PANEL_W / 2f, centerY, index == 0 ? MINI_CELL : SMALL_MINI_CELL,
                    index == 0 ? 1f : NEXT_ALPHA);
            index++;
        }

        float helpTop = PANEL_TOP + NEXT_PANEL_HEIGHT + PADDING;
        panel(right, helpTop, PANEL_W, PANEL_BOTTOM - helpTop, accent);
        label("IRÁNYÍTÁS", right, helpTop);
        for (int i = 0; i < HELP.length; i++) {
            float y = helpTop + HEADER_HEIGHT + i * HELP_ROW_HEIGHT;
            font.draw(batch, HELP[i][0], right + PADDING, y, SMALL_TEXT, accent, HIGHLIGHT, 1f);
            font.draw(batch, HELP[i][1], right + HELP_TEXT_X, y, SMALL_TEXT, WHITE, 1f, 1f);
        }
    }

    private void label(String text, float panelX, float panelY) {
        font.draw(batch, text, panelX + PADDING, panelY + HEADER_Y, SMALL_TEXT, DIM, 1f, 1f);
    }

    public void drawGlow(TetrisGame game, Effects fx) {
        for (int row = Board.HIDDEN_ROWS; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                float glow = fx.lockGlow(col, row);
                if (glow > 0f) {
                    batch.rect(cellX(col), cellY(row), CELL, CELL, CELL_RADIUS, WHITE, glow * glow * LOCK_GLOW_ALPHA);
                }
            }
        }

        float fade = 1f - game.clearProgress();
        for (int row : game.clearingRows()) {
            batch.draw(SpriteBatch.SOLID, BOARD_X - CLEAR_BAR_OVERHANG, cellY(row), BOARD_W + 2 * CLEAR_BAR_OVERHANG,
                    CELL, WHITE, GLOW_BRIGHTNESS, fade * fade * CLEAR_BAR_ALPHA, 0, 0, 1, 1, CELL_RADIUS, 0);
        }
        fx.particles().draw(batch);
    }

    public void drawPopups(List<Effects.Popup> popups) {
        for (Effects.Popup popup : popups) {
            float t = popup.age / Effects.POPUP_LIFE;
            text(popup.text, popup.x, popup.y, popup.scale, popup.color, TEXT_GLOW, 1f - t);
        }
    }

    public void drawMenu(HighScores scores, int startLevel, float time) {
        float centerX = WIDTH / 2f;

        String title = "TETRIS";
        float x = centerX - font.width(title, TITLE_TEXT) / 2f;
        for (int i = 0; i < title.length(); i++) {
            shadowed(title.substring(i, i + 1), x + i * BitmapFont.CELL_W * TITLE_TEXT, TITLE_Y, TITLE_TEXT,
                    TITLE_COLORS[i].color(), TEXT_GLOW, 1f);
        }

        float left = centerX - MENU_GAP - MENU_PANEL_WIDTH;
        panel(left, MENU_TOP, MENU_PANEL_WIDTH, MENU_PANEL_HEIGHT, accent);
        label("FŐMENÜ", left, MENU_TOP);
        String[][] items = {{"ENTER", "JÁTÉK INDÍTÁSA"}, {"← →", "KEZDŐ SZINT: " + startLevel},
            {"F11", "TELJES KÉPERNYŐ"}, {"ESC", "KILÉPÉS"}};
        for (int i = 0; i < items.length; i++) {
            float y = MENU_TOP + HEADER_HEIGHT + i * MENU_ROW_HEIGHT;
            font.draw(batch, items[i][0], left + PADDING, y, SMALL_TEXT, accent, HIGHLIGHT, 1f);
            font.draw(batch, items[i][1], left + MENU_TEXT_X, y, SMALL_TEXT, WHITE, 1f, 1f);
        }

        float right = centerX + MENU_GAP;
        panel(right, MENU_TOP, MENU_PANEL_WIDTH, MENU_PANEL_HEIGHT, accent);
        font.draw(batch, "LEGJOBB EREDMÉNYEK", right + PADDING, MENU_TOP + HEADER_Y, SMALL_TEXT, GOLD, HIGHLIGHT, 1f);
        float headerY = MENU_TOP + HEADER_HEIGHT;
        font.drawRight(batch, "PONT", right + SCORE_COLUMN_X, headerY, SMALL_TEXT, DIM, 1f, 1f);
        font.drawRight(batch, "SOR", right + LINES_COLUMN_X, headerY, SMALL_TEXT, DIM, 1f, 1f);
        font.drawRight(batch, "SZINT", right + LEVEL_COLUMN_X, headerY, SMALL_TEXT, DIM, 1f, 1f);
        List<HighScores.Entry> entries = scores.entries();
        if (entries.isEmpty()) {
            font.draw(batch, "MÉG NINCS EREDMÉNY", right + PADDING, headerY + MENU_ROW_HEIGHT, SMALL_TEXT, DIM, 1f, 1f);
        }
        for (int i = 0; i < entries.size(); i++) {
            HighScores.Entry entry = entries.get(i);
            float y = headerY + (i + 1) * MENU_ROW_HEIGHT;
            float[] color = i == 0 ? WHITE : DIM;
            font.draw(batch, (i + 1) + ".", right + PADDING, y, SMALL_TEXT, color, 1f, 1f);
            font.drawRight(batch, formatNumber(entry.score()), right + SCORE_COLUMN_X, y, SMALL_TEXT, color, 1f, 1f);
            font.drawRight(batch, String.valueOf(entry.lines()), right + LINES_COLUMN_X, y, SMALL_TEXT, color, 1f, 1f);
            font.drawRight(batch, String.valueOf(entry.level()), right + LEVEL_COLUMN_X, y, SMALL_TEXT, color, 1f, 1f);
        }

        text("NYOMJ ENTERT A KEZDÉSHEZ", centerX, PROMPT_Y, MEDIUM_TEXT, WHITE, HIGHLIGHT, blink(time));
    }

    public void drawPause() {
        float y = dialog(PAUSE_HEIGHT, accent);
        y = line("SZÜNET", y, HEADING_TEXT, WHITE, TEXT_GLOW, 1f);
        y = line("P / ESC - FOLYTATÁS", y, MEDIUM_TEXT, WHITE, HIGHLIGHT, 1f);
        line("R - ÚJRAKEZDÉS      M - FŐMENÜ", y, SMALL_TEXT, DIM, 1f, 1f);
    }

    public void drawGameOver(TetrisGame game, int rank, float time) {
        float y = dialog(GAME_OVER_HEIGHT, RED);
        y = line("JÁTÉK VÉGE", y, HEADING_TEXT, RED, TEXT_GLOW, 1f);
        y = line("PONTSZÁM", y, SMALL_TEXT, DIM, 1f, 1f);
        y = line(formatNumber(game.score()), y, LARGE_TEXT, WHITE, TEXT_GLOW, 1f);
        y = line("SOROK: " + game.lines() + "     SZINT: " + game.level(), y, SMALL_TEXT, DIM, 1f, 1f);
        if (rank >= 0) {
            y = line("ÚJ REKORD! " + (rank + 1) + ". HELY", y, MEDIUM_TEXT, GOLD, TEXT_GLOW, blink(time));
        }
        line("ENTER - ÚJ JÁTÉK      ESC - FŐMENÜ", y, SMALL_TEXT, WHITE, 1f, 1f);
    }

    private float dialog(float height, float[] borderColor) {
        dim(DIM_ALPHA);
        float top = (HEIGHT - height) / 2f;
        panel((WIDTH - DIALOG_WIDTH) / 2f, top, DIALOG_WIDTH, height, borderColor);
        return top + LINE_GAP;
    }

    private float line(String text, float y, float scale, float[] color, float brightness, float alpha) {
        text(text, WIDTH / 2f, y, scale, color, brightness, alpha);
        return y + BitmapFont.GLYPH_H * scale + LINE_GAP;
    }

    private void text(String text, float centerX, float y, float scale, float[] color, float brightness,
                      float alpha) {
        shadowed(text, centerX - font.width(text, scale) / 2f, y, scale, color, brightness, alpha);
    }

    private void shadowed(String text, float x, float y, float scale, float[] color, float brightness, float alpha) {
        float offset = scale * SHADOW_OFFSET;
        font.draw(batch, text, x + offset, y + offset, scale, BLACK, 1f, alpha * SHADOW_ALPHA);
        font.draw(batch, text, x, y, scale, color, brightness, alpha);
    }

    private static float blink(float time) {
        return 0.5f + 0.5f * (float) Math.sin(time * BLINK_SPEED);
    }

    public void dim(float alpha) {
        batch.rect(-WIDTH, -HEIGHT, 3 * WIDTH, 3 * HEIGHT, 0f, BLACK, alpha);
    }

    private static String formatNumber(int value) {
        return String.format(Locale.ROOT, "%,d", value).replace(',', ' ');
    }
}
