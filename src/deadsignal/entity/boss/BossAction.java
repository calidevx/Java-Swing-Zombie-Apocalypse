package deadsignal.entity.boss;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;
import deadsignal.gfx.BossPose;
import deadsignal.gfx.ParticleType;

import java.awt.Color;

/**
 * The body language of a special skill. Every constant overrides {@link #apply} (how the pose moves
 * over the action's 0..1 timeline) and {@link #emit} (particles and shakes at key moments) -
 * constant-specific methods, so a boss just calls {@code perform(BossAction.SLAM, 0.8f)}.
 */
public enum BossAction {
    /** Arms raised overhead, energy gathering in the hands, released in a burst. */
    CAST {
        @Override void apply(BossPose p, float t) {
            float up = Math.min(1, t / 0.3f) * (t < 0.85f ? 1 : (1 - t) / 0.15f);
            p.setRaise(up); p.setGlow(up); p.setMouth(0.3f * up); p.setCrouch(-0.15f * up);
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (t < 0.8f) for (int k = 0; k < 2; k++) {
                float a = Util.rf(0, 6.283f), d = b.getRadius() * Util.rf(2f, 3f);
                w.particles().spawn(ParticleType.GLOW, b.getX() + (float) Math.cos(a) * d, b.getY() + (float) Math.sin(a) * d,
                        -(float) Math.cos(a) * d * 2.2f, -(float) Math.sin(a) * d * 2.2f, 0.42f, 3, c);
            }
            if (crossed(prev, t, 0.85f)) burst(w, b, c, 26);
        }
    },
    /** Wind up with arms high, then smash the ground: squash, dust ring, screen shake. */
    SLAM {
        @Override void apply(BossPose p, float t) {
            if (t < 0.5f) { float k = t / 0.5f; p.setRaise(k); p.setCrouch(-0.25f * k); p.setLean(-0.4f * k); }
            else if (t < 0.68f) { p.setRaise(0); p.setCrouch(1); p.setLean(0.7f); p.setPunch(1); }
            else { float k = 1 - (t - 0.68f) / 0.32f; p.setCrouch(k); p.setLean(0.5f * k); }
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (crossed(prev, t, 0.52f)) {
                float fx = b.getX() + (float) Math.cos(b.getAngle()) * b.getRadius(), fy = b.getY() + (float) Math.sin(b.getAngle()) * b.getRadius();
                w.particles().spawn(ParticleType.RING, fx, fy, 0, 0, 0.4f, b.getRadius() * 2.4f, new Color(220, 200, 170));
                for (int i = 0; i < 24; i++) w.particles().spawn(ParticleType.SMOKE, fx, fy, Util.rf(-220, 220), Util.rf(-220, 220), Util.rf(0.4f, 0.9f), Util.rf(6, 11), new Color(120, 108, 92, 170));
                for (int i = 0; i < 12; i++) w.particles().spawn(ParticleType.CHUNK, fx, fy, Util.rf(-260, 260), Util.rf(-260, 260), 0.7f, 3, new Color(90, 84, 76)).withSpin(Util.rf(-20, 20));
                w.shake(12);
                w.audio().play("explode", 0.6f, 0.6f);
            }
        }
    },
    /** Rear back and roar: mouth wide, arms spread, rings of force. */
    ROAR {
        @Override void apply(BossPose p, float t) {
            float k = (float) Math.sin(Math.min(1, t) * Math.PI);
            p.setMouth(k); p.setRaise(0.55f * k); p.setCrouch(-0.35f * k); p.setLean(-0.3f * k); p.setGlow(k);
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            for (float mark = 0.2f; mark < 0.9f; mark += 0.2f) if (crossed(prev, t, mark)) {
                w.particles().spawn(ParticleType.RING, b.getX(), b.getY(), 0, 0, 0.45f, b.getRadius() * 2.8f, c);
                w.shake(5);
            }
        }
    },
    /** Pull the arm back, then hurl it forward. */
    THROW {
        @Override void apply(BossPose p, float t) {
            if (t < 0.5f) { p.setPunch(-t / 0.5f); p.setRaise(0.5f * t / 0.5f); p.setLean(-0.3f); }
            else if (t < 0.65f) { p.setPunch(1); p.setRaise(0.1f); p.setLean(0.5f); }
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (crossed(prev, t, 0.5f)) for (int i = 0; i < 8; i++)
                w.particles().spawn(ParticleType.SMOKE, b.getX(), b.getY(), (float) Math.cos(b.getAngle()) * Util.rf(80, 220), (float) Math.sin(b.getAngle()) * Util.rf(80, 220), 0.35f, 5, new Color(200, 200, 200, 90));
        }
    },
    /** A full-body spin. */
    SPIN {
        @Override void apply(BossPose p, float t) {
            float e = t * t * (3 - 2 * t);
            p.setSpin(e * (float) Math.PI * 4); p.setRaise(0.6f); p.setGlow(0.6f);
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            float a = b.getAngle() + t * 12.6f;
            w.particles().spawn(ParticleType.GLOW, b.getX() + (float) Math.cos(a) * b.getRadius() * 1.3f, b.getY() + (float) Math.sin(a) * b.getRadius() * 1.3f, 0, 0, 0.35f, 3.5f, c);
        }
    },
    /** Head down, leaning hard into a rush. */
    CHARGE {
        @Override void apply(BossPose p, float t) { p.setLean(1); p.setCrouch(0.3f); p.setMouth(0.5f); }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (Util.rf() < 0.6f) w.particles().spawn(ParticleType.SMOKE, b.getX() - (float) Math.cos(b.getAngle()) * b.getRadius(), b.getY() - (float) Math.sin(b.getAngle()) * b.getRadius(),
                    Util.rf(-40, 40), Util.rf(-40, 40), 0.6f, 7, new Color(130, 120, 104, 150));
        }
    },
    /** Kneel and call: a glowing rune circle and rising sparks. */
    SUMMON {
        @Override void apply(BossPose p, float t) {
            float k = (float) Math.sin(Math.min(1, t) * Math.PI);
            p.setCrouch(0.55f * k); p.setRaise(0.65f * k); p.setGlow(k); p.setMouth(0.4f * k);
        }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (crossed(prev, t, 0.05f)) w.particles().spawn(ParticleType.RING, b.getX(), b.getY(), 0, 0, 0.9f, b.getRadius() * 2.2f, c);
            if (Util.rf() < 0.7f) {
                float a = Util.rf(0, 6.283f), d = b.getRadius() * Util.rf(0.5f, 1.8f);
                w.particles().spawn(ParticleType.GLOW, b.getX() + (float) Math.cos(a) * d, b.getY() + (float) Math.sin(a) * d, 0, -60, 0.7f, 3, c);
            }
        }
    },
    /** Sink low before jumping. */
    CROUCH {
        @Override void apply(BossPose p, float t) { p.setCrouch(Math.min(1, t * 2.5f)); p.setLean(0.3f); p.setRaise(0.3f * t); }
        @Override void emit(GameWorld w, Boss b, float t, float prev, Color c) {
            if (Util.rf() < 0.3f) w.particles().spawn(ParticleType.SMOKE, b.getX() + Util.rf(-20, 20), b.getY() + Util.rf(-20, 20), Util.rf(-30, 30), Util.rf(-30, 30), 0.5f, 6, new Color(120, 110, 96, 140));
        }
    };

    /** Shapes the pose at time {@code t} (0..1) through the action. */
    abstract void apply(BossPose p, float t);
    /** Effects for the frame that moved the action from {@code prev} to {@code t}. */
    abstract void emit(GameWorld w, Boss b, float t, float prev, Color c);

    static boolean crossed(float prev, float t, float mark) { return prev < mark && t >= mark; }

    static void burst(GameWorld w, Boss b, Color c, int n) {
        for (int i = 0; i < n; i++) w.particles().spawn(ParticleType.GLOW, b.getX(), b.getY(), Util.rf(-260, 260), Util.rf(-260, 260), 0.5f, 3.5f, c);
        w.particles().spawn(ParticleType.RING, b.getX(), b.getY(), 0, 0, 0.4f, b.getRadius() * 2.6f, c);
        w.addFlash(b.getX(), b.getY(), b.getRadius() * 4, 0.2f, c);
    }
}
