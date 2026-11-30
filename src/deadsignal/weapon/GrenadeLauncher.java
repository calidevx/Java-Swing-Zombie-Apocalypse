package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.entity.projectile.LauncherGrenade;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Break-action launcher: one explosive round, then reload. Splash damage clears whole packs. */
public final class GrenadeLauncher extends Weapon {
    public GrenadeLauncher() { super("M79 LAUNCHER", 7, 1, 16, 1.6f, 1.0f, 10, 6, 32, "shotgun"); }

    @Override protected Weapon newInstance() { return new GrenadeLauncher(); }
    @Override public String getDescription() { return "Fires explosive rounds that blow up on impact. Hurts bosses and ghosts alike."; }
    @Override public int[] getRatings() { return new int[]{5, 1, 3, 1}; }
    @Override public String getTag() { return "EXPLOSIVE"; }
    @Override protected boolean countsForAccuracy() { return false; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        w.addProjectile(new LauncherGrenade(x, y, aim + Util.gauss() * 0.02f, 110 * dmg));
    }

    @Override public float getCrosshairSpread() { return super.getCrosshairSpread() + 4; }

    @Override public void drawModel(Graphics2D g) { WeaponArt.launcherTop(g); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.launcherSide(g); }
}
