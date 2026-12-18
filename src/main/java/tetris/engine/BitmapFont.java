package tetris.engine;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_CLAMP_TO_EDGE;
import static org.lwjgl.opengl.GL30.GL_R8;
import static org.lwjgl.opengl.GL45.*;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public final class BitmapFont {

    private static final int GLYPH_W = 5;
    private static final int ACCENT_ROWS = 2;
    private static final int LETTER_ROWS = 7;
    public static final int GLYPH_H = ACCENT_ROWS + LETTER_ROWS;
    private static final int LETTER_SPACING = 1;
    public static final int CELL_W = GLYPH_W + LETTER_SPACING;
    private static final int CELL_H = GLYPH_H + LETTER_SPACING;
    private static final int COLUMNS = 16;
    private static final String EMPTY_ROW = ".....";
    private static final byte FILLED = (byte) 0xFF;

    private static final String[] GLYPHS = {
        "A .###. #...# #...# ##### #...# #...# #...#", "B ####. #...# #...# ####. #...# #...# ####.",
        "C .###. #...# #.... #.... #.... #...# .###.", "D ####. #...# #...# #...# #...# #...# ####.",
        "E ##### #.... #.... ####. #.... #.... #####", "F ##### #.... #.... ####. #.... #.... #....",
        "G .###. #...# #.... #.### #...# #...# .###.", "H #...# #...# #...# ##### #...# #...# #...#",
        "I .###. ..#.. ..#.. ..#.. ..#.. ..#.. .###.", "J ..### ...#. ...#. ...#. ...#. #..#. .##..",
        "K #...# #..#. #.#.. ##... #.#.. #..#. #...#", "L #.... #.... #.... #.... #.... #.... #####",
        "M #...# ##.## #.#.# #.#.# #...# #...# #...#", "N #...# ##..# #.#.# #..## #...# #...# #...#",
        "O .###. #...# #...# #...# #...# #...# .###.", "P ####. #...# #...# ####. #.... #.... #....",
        "Q .###. #...# #...# #...# #.#.# #..#. .##.#", "R ####. #...# #...# ####. #.#.. #..#. #...#",
        "S .#### #.... #.... .###. ....# ....# ####.", "T ##### ..#.. ..#.. ..#.. ..#.. ..#.. ..#..",
        "U #...# #...# #...# #...# #...# #...# .###.", "V #...# #...# #...# #...# #...# .#.#. ..#..",
        "W #...# #...# #...# #.#.# #.#.# ##.## #...#", "X #...# #...# .#.#. ..#.. .#.#. #...# #...#",
        "Y #...# #...# .#.#. ..#.. ..#.. ..#.. ..#..", "Z ##### ....# ...#. ..#.. .#... #.... #####",
        "0 .###. #...# #..## #.#.# ##..# #...# .###.", "1 ..#.. .##.. ..#.. ..#.. ..#.. ..#.. .###.",
        "2 .###. #...# ....# ...#. ..#.. .#... #####", "3 ####. ....# ....# .###. ....# ....# ####.",
        "4 ...#. ..##. .#.#. #..#. ##### ...#. ...#.", "5 ##### #.... ####. ....# ....# #...# .###.",
        "6 .###. #.... #.... ####. #...# #...# .###.", "7 ##### ....# ...#. ..#.. .#... .#... .#...",
        "8 .###. #...# #...# .###. #...# #...# .###.", "9 .###. #...# #...# .#### ....# ....# .###.",
        ". ..... ..... ..... ..... ..... .##.. .##..", ": ..... .##.. .##.. ..... .##.. .##.. .....",
        "! ..#.. ..#.. ..#.. ..#.. ..#.. ..... ..#..", "- ..... ..... ..... ##### ..... ..... .....",
        "+ ..... ..#.. ..#.. ##### ..#.. ..#.. .....", "/ ....# ....# ...#. ..#.. .#... #.... #....",
        "← ..... ..#.. .#... ##### .#... ..#.. .....", "→ ..... ..#.. ...#. ##### ...#. ..#.. .....",
        "↑ ..#.. .###. #.#.# ..#.. ..#.. ..#.. ..#..", "↓ ..#.. ..#.. ..#.. ..#.. #.#.# .###. ..#..",
    };

    private static final String[] ACCENTED = {
        "Á A ...#. ..#..", "É E ...#. ..#..", "Í I ...#. ..#..", "Ó O ...#. ..#..", "Ú U ...#. ..#..",
        "Ö O .#.#. .....", "Ü U .#.#. .....", "Ő O ..#.# .#.#.", "Ű U ..#.# .#.#.",
    };

    private final Map<Character, Integer> glyphIndex = new HashMap<>();
    private final int texture;
    private final int atlasWidth;
    private final int atlasHeight;

    public BitmapFont() {
        int total = GLYPHS.length + ACCENTED.length;
        atlasWidth = COLUMNS * CELL_W;
        atlasHeight = ((total + COLUMNS - 1) / COLUMNS) * CELL_H;
        ByteBuffer pixels = ByteBuffer.allocateDirect(atlasWidth * atlasHeight);

        Map<Character, String[]> rowsByChar = new HashMap<>();
        int index = 0;
        for (String definition : GLYPHS) {
            String[] parts = definition.split(" ");
            String[] rows = new String[GLYPH_H];
            Arrays.fill(rows, 0, ACCENT_ROWS, EMPTY_ROW);
            System.arraycopy(parts, 1, rows, ACCENT_ROWS, LETTER_ROWS);
            rowsByChar.put(parts[0].charAt(0), rows);
            addGlyph(pixels, index++, parts[0].charAt(0), rows);
        }
        for (String definition : ACCENTED) {
            String[] parts = definition.split(" ");
            String[] rows = rowsByChar.get(parts[1].charAt(0)).clone();
            System.arraycopy(parts, 2, rows, 0, ACCENT_ROWS);
            addGlyph(pixels, index++, parts[0].charAt(0), rows);
        }

        texture = glCreateTextures(GL_TEXTURE_2D);
        glTextureStorage2D(texture, 1, GL_R8, atlasWidth, atlasHeight);
        glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
        glTextureSubImage2D(texture, 0, 0, 0, atlasWidth, atlasHeight, GL_RED, GL_UNSIGNED_BYTE, pixels);
        glTextureParameteri(texture, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTextureParameteri(texture, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTextureParameteri(texture, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTextureParameteri(texture, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
    }

    private void addGlyph(ByteBuffer pixels, int index, char character, String[] rows) {
        glyphIndex.put(character, index);
        int originX = (index % COLUMNS) * CELL_W;
        int originY = (index / COLUMNS) * CELL_H;
        for (int y = 0; y < GLYPH_H; y++) {
            for (int x = 0; x < GLYPH_W; x++) {
                if (rows[y].charAt(x) == '#') {
                    pixels.put((originY + y) * atlasWidth + originX + x, FILLED);
                }
            }
        }
    }

    public void bind() {
        glBindTextureUnit(0, texture);
    }

    public float width(String text, float scale) {
        return (text.length() * CELL_W - LETTER_SPACING) * scale;
    }

    public void draw(SpriteBatch batch, String text, float x, float y, float scale, float[] rgb,
                     float brightness, float alpha) {
        String upper = text.toUpperCase();
        for (int i = 0; i < upper.length(); i++) {
            Integer index = glyphIndex.get(upper.charAt(i));
            if (index != null) {
                float u0 = (index % COLUMNS) * CELL_W / (float) atlasWidth;
                float v0 = (index / COLUMNS) * CELL_H / (float) atlasHeight;
                float u1 = u0 + GLYPH_W / (float) atlasWidth;
                float v1 = v0 + GLYPH_H / (float) atlasHeight;
                batch.draw(SpriteBatch.GLYPH, x + i * CELL_W * scale, y - ACCENT_ROWS * scale, GLYPH_W * scale,
                        GLYPH_H * scale, rgb, brightness, alpha, u0, v0, u1, v1, 0, 0);
            }
        }
    }

    public void drawRight(SpriteBatch batch, String text, float rightX, float y, float scale, float[] rgb,
                          float brightness, float alpha) {
        draw(batch, text, rightX - width(text, scale), y, scale, rgb, brightness, alpha);
    }

    public void delete() {
        glDeleteTextures(texture);
    }
}
