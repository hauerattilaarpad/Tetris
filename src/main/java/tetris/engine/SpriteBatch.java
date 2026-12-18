package tetris.engine;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.glDeleteBuffers;
import static org.lwjgl.opengl.GL30.glBindVertexArray;
import static org.lwjgl.opengl.GL30.glDeleteVertexArrays;
import static org.lwjgl.opengl.GL31.glDrawArraysInstanced;
import static org.lwjgl.opengl.GL44.GL_DYNAMIC_STORAGE_BIT;
import static org.lwjgl.opengl.GL45.*;

import java.nio.FloatBuffer;

import org.lwjgl.system.MemoryUtil;

public final class SpriteBatch {

    public static final int SOLID = 0;
    public static final int BLOCK = 1;
    public static final int GLYPH = 2;
    public static final int PARTICLE = 3;
    public static final int OUTLINE = 4;

    private static final int FLOATS_PER_INSTANCE = 16;
    private static final int MAX_INSTANCES = 8192;

    private final Shader shader = new Shader("sprite.vert", "sprite.frag");
    private final int vao;
    private final int vbo;
    private final FloatBuffer buffer = MemoryUtil.memAllocFloat(MAX_INSTANCES * FLOATS_PER_INSTANCE);
    private int count;

    public SpriteBatch() {
        vbo = glCreateBuffers();
        glNamedBufferStorage(vbo, (long) buffer.capacity() * Float.BYTES, GL_DYNAMIC_STORAGE_BIT);

        vao = glCreateVertexArrays();
        glVertexArrayVertexBuffer(vao, 0, vbo, 0, FLOATS_PER_INSTANCE * Float.BYTES);
        glVertexArrayBindingDivisor(vao, 0, 1);
        for (int attribute = 0; attribute < 4; attribute++) {
            glEnableVertexArrayAttrib(vao, attribute);
            glVertexArrayAttribFormat(vao, attribute, 4, GL_FLOAT, false, attribute * 4 * Float.BYTES);
            glVertexArrayAttribBinding(vao, attribute, 0);
        }
    }

    public void setView(float virtualWidth, float virtualHeight, int screenWidth, int screenHeight,
                        float shakeX, float shakeY) {
        float scale = Math.min(screenWidth / virtualWidth, screenHeight / virtualHeight);
        float visibleWidth = screenWidth / scale;
        float visibleHeight = screenHeight / scale;
        float left = (virtualWidth - visibleWidth) / 2f - shakeX;
        float top = (virtualHeight - visibleHeight) / 2f - shakeY;
        shader.set("uView", 2f / visibleWidth, -2f / visibleHeight,
                -1f - left * 2f / visibleWidth, 1f + top * 2f / visibleHeight);
    }

    public void begin(boolean additive) {
        glEnable(GL_BLEND);
        if (additive) {
            glBlendFunc(GL_SRC_ALPHA, GL_ONE);
        } else {
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        }
    }

    public void draw(int style, float x, float y, float w, float h, float[] rgb, float brightness, float alpha,
                     float u0, float v0, float u1, float v1, float p0, float p1) {
        if (count == MAX_INSTANCES) {
            flush();
        }
        buffer.put(x).put(y).put(w).put(h);
        buffer.put(rgb[0] * brightness).put(rgb[1] * brightness).put(rgb[2] * brightness).put(alpha);
        buffer.put(u0).put(v0).put(u1).put(v1);
        buffer.put(style).put(p0).put(p1).put(0f);
        count++;
    }

    public void rect(float x, float y, float w, float h, float radius, float[] rgb, float alpha) {
        draw(SOLID, x, y, w, h, rgb, 1f, alpha, 0, 0, 1, 1, radius, 0);
    }

    public void outline(float x, float y, float w, float h, float radius, float thickness, float[] rgb,
                        float brightness, float alpha) {
        draw(OUTLINE, x, y, w, h, rgb, brightness, alpha, 0, 0, 1, 1, radius, thickness);
    }

    public void block(float x, float y, float size, float[] rgb, float brightness, float alpha, float dissolve) {
        draw(BLOCK, x, y, size, size, rgb, brightness, alpha, 0, 0, 1, 1, 0, dissolve);
    }

    public void particle(float centerX, float centerY, float size, float[] rgb, float brightness, float alpha) {
        draw(PARTICLE, centerX - size / 2f, centerY - size / 2f, size, size, rgb, brightness, alpha,
                0, 0, 1, 1, 0, 0);
    }

    private void flush() {
        if (count == 0) {
            return;
        }
        buffer.flip();
        glNamedBufferSubData(vbo, 0, buffer);
        shader.use();
        glBindVertexArray(vao);
        glDrawArraysInstanced(GL_TRIANGLE_STRIP, 0, 4, count);
        buffer.clear();
        count = 0;
    }

    public void end() {
        flush();
    }

    public void delete() {
        shader.delete();
        glDeleteVertexArrays(vao);
        glDeleteBuffers(vbo);
        MemoryUtil.memFree(buffer);
    }
}
