package tetris.engine;

public final class Timer {

    private static final float MAX_ELAPSED_TIME = 0.1f;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private double lastLoopTime;

    public void init() {
        lastLoopTime = getTime();
    }

    public float getElapsedTime() {
        double time = getTime();
        float elapsedTime = (float) (time - lastLoopTime);
        lastLoopTime = time;
        return Math.min(elapsedTime, MAX_ELAPSED_TIME);
    }

    private double getTime() {
        return System.nanoTime() / NANOS_PER_SECOND;
    }
}
