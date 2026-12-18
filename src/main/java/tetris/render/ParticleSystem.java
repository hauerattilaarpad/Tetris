package tetris.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import tetris.engine.SpriteBatch;

public final class ParticleSystem {

    private static final float GRAVITY = 900f;
    private static final float DRAG = 1.2f;

    private static final class Particle {
        float x;
        float y;
        float velocityX;
        float velocityY;
        float life;
        final float maxLife;
        final float size;
        final float[] color;

        Particle(float x, float y, float velocityX, float velocityY, float life, float size, float[] color) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.life = life;
            this.maxLife = life;
            this.size = size;
            this.color = color;
        }
    }

    private final List<Particle> particles = new ArrayList<>();

    public void spawn(float x, float y, float velocityX, float velocityY, float life, float size, float[] color) {
        particles.add(new Particle(x, y, velocityX, velocityY, life, size, color));
    }

    public void update(float elapsedTime) {
        float damping = (float) Math.exp(-DRAG * elapsedTime);
        Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle p = iterator.next();
            p.life -= elapsedTime;
            if (p.life <= 0f) {
                iterator.remove();
                continue;
            }
            p.velocityX *= damping;
            p.velocityY = p.velocityY * damping + GRAVITY * elapsedTime;
            p.x += p.velocityX * elapsedTime;
            p.y += p.velocityY * elapsedTime;
        }
    }

    public void draw(SpriteBatch batch) {
        for (Particle p : particles) {
            float t = p.life / p.maxLife;
            batch.particle(p.x, p.y, p.size * (0.4f + 0.6f * t), p.color, 2.2f, t);
        }
    }

    public void clear() {
        particles.clear();
    }
}
