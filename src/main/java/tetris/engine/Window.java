package tetris.engine;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL30.GL_MAJOR_VERSION;
import static org.lwjgl.opengl.GL30.GL_MINOR_VERSION;
import static org.lwjgl.opengl.GL43.*;
import static org.lwjgl.system.MemoryUtil.NULL;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLDebugMessageCallback;

public final class Window {

    private static final int GL_MAJOR = 4;
    private static final int BEST_GL_MINOR = 6;
    private static final int MIN_GL_MINOR = 5;

    private long handle;
    private int width;
    private int height;

    private boolean fullscreen;
    private final int[] savedBounds = new int[4];

    private final Input input = new Input();
    private GLDebugMessageCallback debugCallback;

    public Window(String title, int requestedWidth, int requestedHeight) {
        if (!glfwInit()) {
            throw new IllegalStateException("A GLFW inicializálása sikertelen");
        }

        for (int minor = BEST_GL_MINOR; minor >= MIN_GL_MINOR && handle == NULL; minor--) {
            glfwDefaultWindowHints();
            glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
            glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
            glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, GL_MAJOR);
            glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, minor);
            glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
            glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
            glfwWindowHint(GLFW_OPENGL_DEBUG_CONTEXT, GLFW_TRUE);
            handle = glfwCreateWindow(requestedWidth, requestedHeight, title, NULL, NULL);
        }
        if (handle == NULL) {
            glfwTerminate();
            throw new IllegalStateException(
                    "Nem sikerült OpenGL 4.5+ kontextust létrehozni.");
        }
        GLFWErrorCallback.createPrint(System.err).set();

        GLFWVidMode mode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        if (mode != null) {
            glfwSetWindowPos(handle, (mode.width() - requestedWidth) / 2, (mode.height() - requestedHeight) / 2);
        }

        glfwMakeContextCurrent(handle);
        glfwSwapInterval(1);
        GL.createCapabilities();

        Shader.setGlslVersion(glGetInteger(GL_MAJOR_VERSION) * 100 + glGetInteger(GL_MINOR_VERSION) * 10);
        System.out.println("OpenGL " + glGetString(GL_VERSION) + " | " + glGetString(GL_RENDERER));

        setupDebugOutput();
        setupCallbacks();
        updateFramebufferSize();
        glfwShowWindow(handle);
    }

    private void setupDebugOutput() {
        debugCallback = GLDebugMessageCallback.create((source, type, id, severity, length, message, userParam) -> {
            if (type == GL_DEBUG_TYPE_ERROR || type == GL_DEBUG_TYPE_UNDEFINED_BEHAVIOR) {
                System.err.println("[OpenGL] " + GLDebugMessageCallback.getMessage(length, message));
            }
        });
        glEnable(GL_DEBUG_OUTPUT);
        glDebugMessageCallback(debugCallback, NULL);
    }

    private void setupCallbacks() {
        glfwSetKeyCallback(handle, (window, key, scancode, action, mods) -> input.onKey(key, action));
        glfwSetFramebufferSizeCallback(handle, (window, w, h) -> {
            width = w;
            height = h;
        });
    }

    private void updateFramebufferSize() {
        int[] w = new int[1];
        int[] h = new int[1];
        glfwGetFramebufferSize(handle, w, h);
        width = w[0];
        height = h[0];
    }

    public void swapAndPoll() {
        glfwSwapBuffers(handle);
        input.beginFrame();
        glfwPollEvents();
    }

    public void toggleFullscreen() {
        long monitor = glfwGetPrimaryMonitor();
        GLFWVidMode mode = glfwGetVideoMode(monitor);
        if (mode == null) {
            return;
        }
        if (!fullscreen) {
            int[] x = new int[1], y = new int[1], w = new int[1], h = new int[1];
            glfwGetWindowPos(handle, x, y);
            glfwGetWindowSize(handle, w, h);
            savedBounds[0] = x[0];
            savedBounds[1] = y[0];
            savedBounds[2] = w[0];
            savedBounds[3] = h[0];
            glfwSetWindowMonitor(handle, monitor, 0, 0, mode.width(), mode.height(), mode.refreshRate());
        } else {
            glfwSetWindowMonitor(handle, NULL, savedBounds[0], savedBounds[1], savedBounds[2], savedBounds[3],
                    GLFW_DONT_CARE);
        }
        fullscreen = !fullscreen;
        glfwSwapInterval(1);
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(handle);
    }

    public void requestClose() {
        glfwSetWindowShouldClose(handle, true);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public Input input() {
        return input;
    }

    public void destroy() {
        Callbacks.glfwFreeCallbacks(handle);
        glfwDestroyWindow(handle);
        if (debugCallback != null) {
            debugCallback.free();
        }
        glfwTerminate();
    }
}
