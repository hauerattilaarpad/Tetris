package tetris.engine;

import static org.lwjgl.opengl.GL11.GL_FALSE;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL41.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class Shader {

    private static final int MAX_GLSL_VERSION = 460;

    private static int glslVersion = MAX_GLSL_VERSION;

    private final int program;

    static void setGlslVersion(int version) {
        glslVersion = Math.min(version, MAX_GLSL_VERSION);
    }

    public Shader(String vertexFile, String fragmentFile) {
        int vertex = compile(GL_VERTEX_SHADER, vertexFile);
        int fragment = compile(GL_FRAGMENT_SHADER, fragmentFile);

        program = glCreateProgram();
        glAttachShader(program, vertex);
        glAttachShader(program, fragment);
        glLinkProgram(program);
        if (glGetProgrami(program, GL_LINK_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader linkelési hiba (" + vertexFile + " + " + fragmentFile + "):\n" + glGetProgramInfoLog(program));
        }
        glDetachShader(program, vertex);
        glDetachShader(program, fragment);
        glDeleteShader(vertex);
        glDeleteShader(fragment);
    }

    private static int compile(int type, String file) {
        String source = loadSource(file).replaceFirst("#version \\d+", "#version " + glslVersion);
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);
        if (glGetShaderi(shader, GL_COMPILE_STATUS) == GL_FALSE) {
            throw new IllegalStateException("Shader fordítási hiba (" + file + "):\n" + glGetShaderInfoLog(shader));
        }
        return shader;
    }

    private static String loadSource(String file) {
        try (InputStream in = Shader.class.getResourceAsStream("/shaders/" + file)) {
            if (in == null) {
                throw new IllegalStateException("Hiányzó shader fájl: " + file);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Nem olvasható shader fájl: " + file, e);
        }
    }

    public void use() {
        glUseProgram(program);
    }

    public void set(String uniform, float x, float y, float z, float w) {
        glProgramUniform4f(program, glGetUniformLocation(program, uniform), x, y, z, w);
    }

    public void delete() {
        glDeleteProgram(program);
    }
}
