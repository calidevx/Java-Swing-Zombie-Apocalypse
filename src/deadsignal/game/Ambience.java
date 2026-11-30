package deadsignal.game;

import deadsignal.core.Const;
import deadsignal.core.Util;
import deadsignal.entity.Player;
import deadsignal.entity.zombie.Zombie;
import deadsignal.entity.zombie.ZombieType;
import deadsignal.gfx.ParticleType;
import deadsignal.mission.BossMission;
import deadsignal.world.GameMap;
import deadsignal.world.Theme;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * The creepy atmosphere director. Single responsibility: scares and set-pieces that make each map
 * feel alive - lightning and thunder, power blackouts (zombie eyes glowing in the dark), shadows
 * darting past, whispers and screams, a heartbeat when hurt, and AMBUSHES: the dead burst out of
 * lockers, morgue drawers, store shelves and graves as the player walks by.
 */
public final class Ambience {
    private static final float AMBUSH_RADIUS = 105;
    private final Theme theme;
    private final List<float[]> ambushSpots = new ArrayList<>();
    private final List<float[]> shadows = new ArrayList<>();
    private float lightningTimer = Util.rf(6, 12), lightning, thunderDelay = -1;
    private float blackoutTimer = Util.rf(25, 40), blackout;
    private float whisperTimer = Util.rf(10, 20), shadowTimer = Util.rf(15, 25), heartbeatTimer, ambushCooldown;
    private int ambushes;

    public Ambience(GameMap map) {
        theme = map.getTheme();
        for (float[] s : map.getAmbushSpots()) ambushSpots.add(s.clone());
    }

    public void update(GameWorld w, float dt) {
        Player p = w.getPlayer();
        updateLightning(w, dt);
        updateBlackout(w, dt);
        whisperTimer -= dt;
        if (whisperTimer <= 0) {
            whisperTimer = Util.rf(14, 28);
            w.audio().play(Util.rf() < 0.6f ? "whisper" : "scream", Util.rf(0.25f, 0.5f), Util.rf(0.8f, 1.2f));
        }
        shadowTimer -= dt;
        if (shadowTimer <= 0 && !p.isDead()) {
            shadowTimer = Util.rf(18, 34);
            float a = Util.rf(0, 6.283f), d = Util.rf(260, 380), dir = Util.rf() < 0.5f ? 1 : -1;
            float sx = p.getX() + (float) Math.cos(a) * d, sy = p.getY() + (float) Math.sin(a) * d;
            float tx = -(float) Math.sin(a) * dir, ty = (float) Math.cos(a) * dir;
            shadows.add(new float[]{sx - tx * 180, sy - ty * 180, tx * 340, ty * 340, 1.1f});
            w.audio().play("whisper", 0.35f, 1.3f);
        }
        for (int i = shadows.size() - 1; i >= 0; i--) {
            float[] s = shadows.get(i);
            s[0] += s[2] * dt; s[1] += s[3] * dt; s[4] -= dt;
            if (s[4] <= 0) shadows.remove(i);
        }
        heartbeatTimer -= dt;
        if (!p.isDead() && p.getHealthFraction() < 0.3f && heartbeatTimer <= 0) { heartbeatTimer = 0.95f; w.audio().play("heartbeat", 0.6f, 1f); }
        updateAmbushes(w, dt);
    }

    private void updateLightning(GameWorld w, float dt) {
        lightning = Math.max(0, lightning - dt * 3.2f);
        if (thunderDelay > 0) { thunderDelay -= dt; if (thunderDelay <= 0) { w.audio().play("thunder", 0.8f, Util.rf(0.85f, 1.1f)); w.shake(3); } }
        if (!theme.hasLightning()) return;
        lightningTimer -= dt;
        if (lightningTimer <= 0) {
            lightningTimer = Util.rf(9, 20);
            lightning = 1f;
            thunderDelay = Util.rf(0.3f, 1.2f);
        }
    }

    private void updateBlackout(GameWorld w, float dt) {
        if (!theme.hasBlackouts()) return;
        if (blackout > 0) {
            blackout -= dt;
            if (blackout <= 0) w.audio().play("zap", 0.5f, 0.5f);
            return;
        }
        blackoutTimer -= dt;
        if (blackoutTimer <= 0) {
            blackoutTimer = Util.rf(28, 48);
            blackout = Util.rf(2.2f, 3.4f);
            w.audio().play("zap", 0.6f, 0.35f);
            w.audio().play("whisper", 0.45f, 0.9f);
        }
    }

    private void updateAmbushes(GameWorld w, float dt) {
        ambushCooldown -= dt;
        if (ambushCooldown > 0 || !w.isMissionActive() || w.getMission() instanceof BossMission || w.zombieCount() > 40) return;
        Player p = w.getPlayer();
        for (int i = 0; i < ambushSpots.size(); i++) {
            float[] s = ambushSpots.get(i);
            if (Util.dist(p.getX(), p.getY(), s[0], s[1]) > AMBUSH_RADIUS) continue;
            ambushSpots.remove(i);
            trigger(w, s[0], s[1]);
            ambushCooldown = 9f;
            return;
        }
    }

    private void trigger(GameWorld w, float x, float y) {
        ambushes++;
        boolean grave = theme == Theme.CEMETERY;
        ZombieType[] types = grave ? new ZombieType[]{ZombieType.CRAWLER, ZombieType.WALKER, ZombieType.CRAWLER}
                : theme == Theme.HOSPITAL ? new ZombieType[]{ZombieType.CRAWLER, ZombieType.RUNNER}
                : new ZombieType[]{ZombieType.RUNNER, ZombieType.WALKER};
        int n = 2 + (Util.rf() < 0.4f ? 1 : 0);
        for (int k = 0; k < n; k++) {
            float zx = x + Util.rf(-14, 14), zy = y + Util.rf(-14, 14);
            if (w.getMap().collides(zx, zy, 10)) { zx = x; zy = y; }
            Zombie z = w.spawnZombie(types[k % types.length], zx, zy);
            if (z != null) z.applyImpulse(Util.rf(-120, 120), Util.rf(-120, 120));
        }
        Color debris = grave ? new Color(70, 56, 40) : new Color(150, 150, 150);
        for (int i = 0; i < 22; i++) w.particles().spawn(grave ? ParticleType.CHUNK : ParticleType.SPARK, x, y, Util.rf(-220, 220), Util.rf(-220, 220), Util.rf(0.3f, 0.7f), Util.rf(2, 4), debris);
        for (int i = 0; i < 8; i++) w.particles().spawn(ParticleType.SMOKE, x, y, Util.rf(-50, 50), Util.rf(-50, 50), 0.8f, 10, new Color(40, 30, 30, 150));
        w.addText("!", x, y - 30, new Color(255, 70, 60), 26);
        w.audio().play("roar", 0.8f, 1.5f);
        w.audio().play("scream", 0.35f, 1.4f);
        w.shake(9);
    }

    /** Darkness for this frame (-1 = theme default). Lightning lights everything; blackouts kill the lamps. */
    public float darknessOverride() {
        float base = theme.getDarkness();
        if (lightning > 0) return base * (1 - 0.75f * flashCurve());
        if (blackout > 0) return Math.min(0.97f, base + 0.2f);
        return -1;
    }
    /** How bright the map's own lamps are right now (0 during a blackout, with a flicker at the edges). */
    public float mapLightLevel() {
        if (blackout <= 0) return 1;
        return blackout < 0.35f && ((int) (blackout * 30)) % 2 == 0 ? 0.7f : 0f;
    }
    private float flashCurve() { return lightning > 0.75f || (lightning > 0.35f && lightning < 0.5f) ? 1 : lightning * 0.6f; }

    /** World-space: shadowy figures darting past the edge of the light. */
    public void renderWorld(Graphics2D g) {
        for (float[] s : shadows) {
            float a = Math.min(1, s[4] * 2) * 0.55f;
            float ang = (float) Math.atan2(s[3], s[2]);
            java.awt.geom.AffineTransform at = g.getTransform();
            g.translate(s[0], s[1]); g.rotate(ang);
            g.setColor(new Color(4, 2, 6, (int) (a * 255)));
            Util.oval(g, 0, 0, 9, 13); Util.oval(g, 6, 0, 6, 6);
            for (int k = 1; k <= 3; k++) { g.setColor(new Color(4, 2, 6, (int) (a * 255 / (k + 1)))); Util.oval(g, -k * 14, 0, 8, 12); }
            g.setTransform(at);
        }
    }

    /** Screen-space, after lighting: glowing eyes during blackouts and the lightning flash. */
    public void renderScreen(Graphics2D g, GameWorld w) {
        if (blackout > 0) {
            int sx = w.camera().viewX(), sy = w.camera().viewY();
            for (Zombie z : w.getZombies()) {
                if (!w.camera().isVisible(z.getX(), z.getY(), 20)) continue;
                float a = z.getAngle(), ex = z.getX() - sx + (float) Math.cos(a) * z.getRadius() * 0.55f, ey = z.getY() - sy + (float) Math.sin(a) * z.getRadius() * 0.55f;
                float px = -(float) Math.sin(a) * 3, py = (float) Math.cos(a) * 3;
                g.setColor(new Color(255, 40, 30, 90)); Util.oval(g, ex, ey, 7, 7);
                g.setColor(new Color(255, 90, 70)); Util.oval(g, ex + px, ey + py, 1.4, 1.4); Util.oval(g, ex - px, ey - py, 1.4, 1.4);
            }
        }
        if (lightning > 0) {
            g.setColor(new Color(220, 230, 255, (int) (110 * flashCurve())));
            g.fillRect(0, 0, Const.WIDTH, Const.HEIGHT);
        }
    }

    public boolean isBlackout() { return blackout > 0; }
    public int getAmbushCount() { return ambushes; }
}
