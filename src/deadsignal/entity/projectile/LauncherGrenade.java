package deadsignal.entity.projectile;

import deadsignal.core.Util;
import deadsignal.entity.Damageable;
import deadsignal.entity.Faction;
import deadsignal.game.GameWorld;
import deadsignal.gfx.Assets;
import deadsignal.gfx.LightEmitter;
import deadsignal.gfx.ParticleType;

import java.awt.*;

/** 40mm round from the M79. Explodes on contact with anything - or at the end of its flight. */
public final class LauncherGrenade extends Projectile implements LightEmitter {
    private boolean exploded;

    public LauncherGrenade(float x, float y, float angle, float damage) { super(x, y, 5, angle, 720, 0.85f, damage, true); }

    private void detonate(GameWorld w) {
        if (exploded) return;
        exploded = true;
        w.explode(getX() - getVx() * 0.01f, getY() - getVy() * 0.01f, 120, getDamage(), Faction.PLAYER);
    }

    @Override protected boolean onHitTarget(Damageable target, GameWorld w) { detonate(w); return true; }
    @Override protected void onExpire(GameWorld w) { detonate(w); }

    @Override protected void steer(GameWorld w, float dt) {
        if (Util.rf() < 0.7f) w.particles().spawn(ParticleType.SMOKE, getX(), getY(), Util.rf(-15, 15), Util.rf(-15, 15), 0.45f, 4, new Color(150, 150, 150, 120));
    }

    @Override
    public void render(Graphics2D g, Assets a) {
        float lift = (float) Math.sin(getAgeFraction() * Math.PI) * 7;
        g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, getX() + 2, getY() + 3, 4, 3);
        g.setColor(new Color(70, 80, 60)); Util.oval(g, getX(), getY() - lift, 4.5, 4.5);
        g.setColor(new Color(220, 190, 70)); Util.oval(g, getX() - 1, getY() - lift - 1, 1.6, 1.6);
    }

    @Override public float getLightX() { return getX(); }
    @Override public float getLightY() { return getY(); }
    @Override public float getLightRadius() { return 40; }
    @Override public float getLightIntensity(float t) { return 0.55f; }
}
