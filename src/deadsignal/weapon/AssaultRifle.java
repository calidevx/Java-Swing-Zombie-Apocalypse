package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Accurate, hard-hitting and its rounds pierce through one extra target. */
public final class AssaultRifle extends Weapon {
    public AssaultRifle() { super("M4 RIFLE", 3, 30, 180, 7.5f, 1.9f, 3, 2.5f, 36, "rifle"); }

    @Override protected Weapon newInstance() { return new AssaultRifle(); }
    @Override public String getDescription() { return "Accurate, hard-hitting rounds that pierce one extra target."; }
    @Override public int[] getRatings() { return new int[]{3, 4, 4, 4}; }
    @Override public String getTag() { return "ALL-ROUNDER"; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        fireBullet(w, x, y, aim + Util.gauss() * 0.03f, 1250, 0.9f, 32 * dmg, 70, 1, shotId);
    }

    @Override public void drawModel(Graphics2D g) { WeaponArt.rifleTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.rifleSide(g); }
}
