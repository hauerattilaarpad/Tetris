package tetris;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;

import tetris.engine.BitmapFont;
import tetris.engine.Input;
import tetris.engine.SpriteBatch;
import tetris.engine.Timer;
import tetris.engine.Window;
import tetris.game.HighScores;
import tetris.game.PlayerController;
import tetris.game.TetrisGame;
import tetris.render.Effects;
import tetris.render.GameRenderer;
import tetris.render.Layout;

public final class TetrisApp {

    public enum State { MENU, PLAYING, PAUSED, GAME_OVER }

    private static final int MAX_START_LEVEL = 15;
    private static final float FADE_SPEED = 3f;
    private static final float TINT_SPEED = 3f;
    private static final float[] BACKGROUND = {0.05f, 0.06f, 0.11f};

    private final Window window = new Window("Tetris - OpenGL 4.6", (int) Layout.WIDTH, (int) Layout.HEIGHT);
    private final Input input = window.input();
    private final Timer timer = new Timer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();

    private final TetrisGame game = new TetrisGame();
    private final Effects fx = new Effects();
    private final GameRenderer renderer = new GameRenderer(batch, font);
    private final PlayerController controller = new PlayerController();
    private final HighScores highScores = new HighScores();

    private State state;
    private int startLevel = 1;
    private int lastRank = -1;
    private float time;
    private float fade;

    public TetrisApp() {
        game.setListener(fx);
        enterMenu();
    }

    public void run() {
        timer.init();
        while (!window.shouldClose()) {
            float elapsedTime = timer.getElapsedTime();

            update(elapsedTime);
            render();
            window.swapAndPoll();
        }
        cleanup();
    }

    private void update(float elapsedTime) {
        time += elapsedTime;
        fade = Math.min(1f, fade + elapsedTime * FADE_SPEED);
        handleGlobalKeys();

        switch (state) {
            case MENU -> {
                if (input.wasPressed(GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER, GLFW_KEY_SPACE)) {
                    startGame();
                } else if (input.wasPressed(GLFW_KEY_LEFT)) {
                    startLevel = Math.max(1, startLevel - 1);
                } else if (input.wasPressed(GLFW_KEY_RIGHT)) {
                    startLevel = Math.min(MAX_START_LEVEL, startLevel + 1);
                } else if (input.wasPressed(GLFW_KEY_ESCAPE)) {
                    window.requestClose();
                }
            }
            case PLAYING -> {
                controller.update(input, game, elapsedTime);
                game.update(elapsedTime);
                if (game.phase() == TetrisGame.Phase.GAME_OVER) {
                    lastRank = highScores.submit(game.score(), game.lines(), game.level());
                    state = State.GAME_OVER;
                } else if (input.wasPressed(GLFW_KEY_P, GLFW_KEY_ESCAPE)) {
                    state = State.PAUSED;
                }
            }
            case PAUSED -> {
                if (input.wasPressed(GLFW_KEY_P, GLFW_KEY_ESCAPE, GLFW_KEY_ENTER)) {
                    controller.reset();
                    state = State.PLAYING;
                } else if (input.wasPressed(GLFW_KEY_R)) {
                    startGame();
                } else if (input.wasPressed(GLFW_KEY_M)) {
                    enterMenu();
                }
            }
            case GAME_OVER -> {
                if (input.wasPressed(GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER, GLFW_KEY_R)) {
                    startGame();
                } else if (input.wasPressed(GLFW_KEY_ESCAPE, GLFW_KEY_M)) {
                    enterMenu();
                }
            }
        }

        if (state != State.PAUSED) {
            fx.update(elapsedTime);
        }
        updateTint(elapsedTime);
    }

    private void handleGlobalKeys() {
        if (input.wasPressed(GLFW_KEY_F11)) {
            window.toggleFullscreen();
        }
    }

    private void enterMenu() {
        state = State.MENU;
        fx.reset();
        fade = 0f;
    }

    private void startGame() {
        state = State.PLAYING;
        lastRank = -1;
        fx.reset();
        controller.reset();
        game.reset(startLevel);
        fade = 0f;
    }

    private void updateTint(float elapsedTime) {
        int level = state == State.MENU ? startLevel : game.level();
        float[] target = Layout.levelColor(level);
        float blend = 1f - (float) Math.exp(-TINT_SPEED * elapsedTime);
        float[] accent = renderer.accent();
        for (int i = 0; i < 3; i++) {
            accent[i] += (target[i] - accent[i]) * blend;
        }
    }

    private void render() {
        int width = window.width();
        int height = window.height();
        if (width <= 0 || height <= 0) {
            return;
        }
        glViewport(0, 0, width, height);
        glClearColor(BACKGROUND[0], BACKGROUND[1], BACKGROUND[2], 1f);
        glClear(GL_COLOR_BUFFER_BIT);

        float shake = state == State.PAUSED ? 0f : 1f;
        font.bind();
        batch.setView(Layout.WIDTH, Layout.HEIGHT, width, height, shake * fx.shakeX(), shake * fx.shakeY());

        if (state == State.MENU) {
            batch.begin(false);
            renderer.drawMenu(highScores, startLevel, time);
            batch.end();
        } else {
            drawGame();
        }

        if (fade < 1f) {
            batch.begin(false);
            renderer.dim(1f - fade);
            batch.end();
        }
    }

    private void drawGame() {
        batch.begin(false);
        renderer.drawPlayfield(game, fx, highScores.best());
        batch.end();

        batch.begin(true);
        renderer.drawGlow(game, fx);
        batch.end();

        batch.begin(false);
        renderer.drawPopups(fx.popups());
        switch (state) {
            case PAUSED -> renderer.drawPause();
            case GAME_OVER -> renderer.drawGameOver(game, lastRank, time);
            default -> { }
        }
        batch.end();
    }

    private void cleanup() {
        batch.delete();
        font.delete();
        window.destroy();
    }

    public void toggleFullscreen() {
        window.toggleFullscreen();
    }
}
