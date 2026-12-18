package tetris.engine;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_LAST;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;

import java.util.Arrays;

public final class Input {

    private final boolean[] down = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] pressed = new boolean[GLFW_KEY_LAST + 1];

    void onKey(int key, int action) {
        if (key < 0 || key > GLFW_KEY_LAST) {
            return;
        }
        if (action == GLFW_PRESS) {
            down[key] = true;
            pressed[key] = true;
        } else if (action == GLFW_RELEASE) {
            down[key] = false;
        }
    }

    void beginFrame() {
        Arrays.fill(pressed, false);
    }

    public boolean isDown(int key) {
        return down[key];
    }

    public boolean wasPressed(int... keys) {
        for (int key : keys) {
            if (pressed[key]) {
                return true;
            }
        }
        return false;
    }
}
