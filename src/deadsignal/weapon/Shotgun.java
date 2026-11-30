package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Eight pellets per shot - devastating up close. */
public final class Shotgun extends Weapon {
    private static final int PELLETS = 8;

    public Shotgun() { super("PUMP SHOTGUN", 1, 6, 36, 1.25f, 1.7f, 6, 7, 32, "shotgun"); }

    @Override protected Weapon newInstance() { return new Shotgun(); }
    @Override public String getDescription() { return "Eight pellets per blast. Shreds anything that gets too close."; }
    @Override public int[] getRatings() { return new int[]{5, 1, 1, 2}; }
    @Override public String getTag() { return "CLOSE RANGE"; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        for (int i = 0; i < PELLETS; i++) fireBullet(w, x, y, aim + Util.gauss() * 0.13f, 820, 0.32f, 13 * dmg, 70, 0, shotId);
    }

    @Override public float getCrosshairSpread() { return super.getCrosshairSpread() + 6; }

    @Override public void drawModel(Graphics2D g) { WeaponArt.shotgunTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.shotgunSide(g); }
}
