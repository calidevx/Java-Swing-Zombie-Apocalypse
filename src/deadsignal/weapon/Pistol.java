package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Starting sidearm with unlimited reserve ammo. */
public final class Pistol extends Weapon {
    public Pistol() { super("M9 PISTOL", 0, 12, 0, 4.5f, 1.0f, 3, 2, 22, "pistol"); }

    @Override public boolean hasInfiniteAmmo() { return true; }
    @Override protected Weapon newInstance() { return new Pistol(); }
    @Override public String getDescription() { return "Reliable sidearm with endless ammo. Never leaves your side."; }
    @Override public int[] getRatings() { return new int[]{2, 3, 3, 5}; }
    @Override public String getTag() { return "SIDEARM"; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        fireBullet(w, x, y, aim + Util.gauss() * 0.035f, 950, 0.75f, 24 * dmg, 60, 0, shotId);
    }

    @Override public void drawModel(Graphics2D g) { WeaponArt.pistolTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.pistolSide(g); }
}
