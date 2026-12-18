package tetris.game;

import static org.lwjgl.glfw.GLFW.*;

import tetris.engine.Input;

public final class PlayerController {

    private static final float DAS = 0.16f;
    private static final float ARR = 0.035f;
    private static final float SOFT_DROP_DELAY = 0.15f;
    private static final float SOFT_DROP_REPEAT = 0.06f;

    private int direction;
    private float repeatTimer;
    private float softDropTimer;

    public void reset() {
        direction = 0;
        repeatTimer = 0f;
        softDropTimer = 0f;
    }

    public void update(Input input, TetrisGame game, float elapsedTime) {
        boolean left = input.isDown(GLFW_KEY_LEFT) || input.isDown(GLFW_KEY_A);
        boolean right = input.isDown(GLFW_KEY_RIGHT) || input.isDown(GLFW_KEY_D);

        if (input.wasPressed(GLFW_KEY_LEFT, GLFW_KEY_A)) {
            startDirection(game, -1);
        } else if (input.wasPressed(GLFW_KEY_RIGHT, GLFW_KEY_D)) {
            startDirection(game, 1);
        }

        if (direction == -1 && !left) {
            direction = right ? 1 : 0;
            repeatTimer = 0f;
        } else if (direction == 1 && !right) {
            direction = left ? -1 : 0;
            repeatTimer = 0f;
        }

        if (direction != 0) {
            repeatTimer += elapsedTime;
            while (repeatTimer >= DAS + ARR) {
                repeatTimer -= ARR;
                game.move(direction);
            }
        }

        if (input.wasPressed(GLFW_KEY_DOWN, GLFW_KEY_S)) {
            game.softDrop();
            softDropTimer = 0f;
        } else if (input.isDown(GLFW_KEY_DOWN) || input.isDown(GLFW_KEY_S)) {
            softDropTimer += elapsedTime;
            while (softDropTimer >= SOFT_DROP_DELAY + SOFT_DROP_REPEAT) {
                softDropTimer -= SOFT_DROP_REPEAT;
                game.softDrop();
            }
        }

        if (input.wasPressed(GLFW_KEY_UP, GLFW_KEY_X, GLFW_KEY_W)) {
            game.rotate(true);
        }
        if (input.wasPressed(GLFW_KEY_Z, GLFW_KEY_Y, GLFW_KEY_LEFT_CONTROL)) {
            game.rotate(false);
        }
        if (input.wasPressed(GLFW_KEY_C, GLFW_KEY_LEFT_SHIFT)) {
            game.hold();
        }
        if (input.wasPressed(GLFW_KEY_SPACE)) {
            game.hardDrop();
        }
    }

    private void startDirection(TetrisGame game, int newDirection) {
        direction = newDirection;
        repeatTimer = 0f;
        game.move(newDirection);
    }
}
