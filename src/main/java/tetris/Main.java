package tetris;

public final class Main {

    public static void main(String[] args) {
        TetrisApp app = new TetrisApp();
        for (String arg : args) {
            if (arg.equals("--fullscreen")) {
                app.toggleFullscreen();
            }
        }
        app.run();
    }
}
