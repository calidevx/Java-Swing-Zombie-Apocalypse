package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;

import java.awt.*;

/** High rate of fire, low damage per bullet. */
public final class SubmachineGun extends Weapon {
    public SubmachineGun() { super("MP5 SMG", 2, 30, 210, 11f, 1.5f, 3, 1.5f, 28, "smg"); }

    @Override protected Weapon newInstance() { return new SubmachineGun(); }
    @Override public String getDescription() { return "Sprays bullets fast. Great for crowds and runners."; }
    @Override public int[] getRatings() { return new int[]{2, 5, 2, 4}; }
    @Override public String getTag() { return "CROWD CONTROL"; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        fireBullet(w, x, y, aim + Util.gauss() * 0.085f, 980, 0.62f, 14 * dmg, 35, 0, shotId);
    }

    @Override public void drawModel(Graphics2D g) { WeaponArt.smgTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.smgSide(g); }
}
