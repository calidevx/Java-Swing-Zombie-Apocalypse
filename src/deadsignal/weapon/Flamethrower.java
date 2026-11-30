package deadsignal.weapon;

import deadsignal.core.Util;
import deadsignal.entity.Player;
import deadsignal.entity.projectile.FlameJet;
import deadsignal.game.GameWorld;

import java.awt.*;

/** Sprays FlameJets instead of bullets; overrides the muzzle effects and accuracy rules. */
public final class Flamethrower extends Weapon {
    public Flamethrower() { super("FLAMETHROWER", 4, 120, 360, 28f, 2.2f, 0.5f, 0.4f, 35, "flame"); }

    @Override protected Weapon newInstance() { return new Flamethrower(); }
    @Override public String getDescription() { return "Sets the infected ablaze. Fire passes through crowds."; }
    @Override public int[] getRatings() { return new int[]{3, 5, 1, 3}; }
    @Override public String getTag() { return "BURN THEM ALL"; }
    @Override protected boolean countsForAccuracy() { return false; }
    @Override protected float soundVolume() { return 0.5f; }
    @Override public boolean showMuzzleFlash() { return false; }

    @Override protected void fireProjectiles(GameWorld w, float x, float y, float aim, float dmg, int shotId) {
        w.addProjectile(new FlameJet(x, y, aim + Util.gauss() * 0.16f, 360 * Util.rf(0.9f, 1.1f), 0.5f * Util.rf(0.85f, 1.1f), 7 * dmg));
    }

    @Override protected void muzzleEffects(GameWorld w, Player shooter, float x, float y, float aim) {
        w.addFlash(x, y, 120, 0.08f, new Color(255, 150, 50));
    }

    @Override public void drawModel(Graphics2D g) { WeaponArt.flameTop(g, clock()); }
    @Override public void drawProfile(Graphics2D g) { WeaponArt.flameSide(g, clock()); }
}
