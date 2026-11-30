package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Slow, scoped rifle. Each round tears through up to four enemies in a line. */
public final class MarksmanRifle extends Weapon {
    public MarksmanRifle() { super("M14 MARKSMAN", 6, 8, 56, 1.7f, 2.2f, 9, 5, 42, "rifle"); }

    @Override protected Weapon newInstance() { return new MarksmanRifle(); }
    @Override public String getDescription() { return "Massive damage per shot. Rounds pierce up to four enemies in a line."; }
    @Override public int[] getRatings() { return new int[]{5, 1, 5, 2}; }
    @Override public String getTag() { return "PIERCING"; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        fireBullet(w, x, y, aim + Util.gauss() * 0.006f, 1900, 0.8f, 115 * dmg, 180, 4, shotId);
    }

    @Override public float getCrosshairSpread() { return 3 + getRecoilOffset(); }

    @Override public void drawModel(Graphics2D g) { WeaponArt.marksmanTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.marksmanSide(g); }
}
