package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * THE SHEPHERD (Dr. Villacorta, Patient Zero): a tall figure in a tattered black cloak over a bloodied
 * lab coat, a crown of bone spikes, writhing tendrils, and a shepherd's crook that glows when he casts.
 * CAST lifts the crook overhead with both hands; SUMMON plants it in the ground.
 */
public final class ShepherdPainter extends BossPainter {
    private static final Color CLOAK = new Color(28, 14, 36), COAT = new Color(210, 206, 200), SKIN = new Color(170, 160, 190), STAFF = new Color(70, 50, 34);
    private final Color tint;

    public ShepherdPainter() { this(null); }
    /** A tinted copy is used for the three split aspects. */
    public ShepherdPainter(Color tint) { super(210); this.tint = tint; }

    @Override public float getShadowRadius() { return 36; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double t = p.getTime(), raise = p.getRaise(), crouch = p.getCrouch(), lean = p.getLean() * 8;
        Color cloak = tint == null ? CLOAK : mix(CLOAK, tint, 0.35);
        // tendrils from the back
        for (int k = 0; k < 6; k++) {
            double base = (k - 2.5) * 0.45;
            Path2D tend = new Path2D.Double();
            tend.moveTo(-14, Math.sin(base) * 18);
            for (int s = 1; s <= 6; s++) {
                double d = s * 9, w = Math.sin(t * 3 + k * 1.7 + s * 0.8) * (4 + s);
                tend.lineTo(-14 - Math.cos(base) * d + w * 0.3, Math.sin(base) * (18 + d) + w);
            }
            g.setColor(Util.alpha(tint == null ? new Color(120, 40, 150) : tint, 200)); g.setStroke(Util.st(3.5f - k % 2)); g.draw(tend);
        }
        // feet barely showing under the cloak
        for (int side = -1; side <= 1; side += 2) { g.setColor(new Color(20, 14, 20)); Util.oval(g, 8 + footOffset(p, side, 14), side * 10, 6, 4); }
        // cloak: wide, its torn hem trailing behind and swaying
        Path2D c = new Path2D.Double();
        int n = 26;
        for (int k = 0; k <= n; k++) {
            double a = k / (double) n * Math.PI * 2, back = Math.max(0, -Math.cos(a));
            double rr = 30 + back * 14 + (k % 2 == 0 ? 4 : -2) * back + Math.sin(t * 4 + k * 0.9) * 2.5 * (0.4 + back) + Math.sin(p.getWalk() + a) * 2 * p.getStride();
            double x = Math.cos(a) * rr + lean * 0.4, y = Math.sin(a) * rr * (0.9 + crouch * 0.12);
            if (k == 0) c.moveTo(x, y); else c.lineTo(x, y);
        }
        c.closePath();
        g.setPaint(new RadialGradientPaint(0, 0, 44, new float[]{0, 1}, new Color[]{Util.shade(cloak, 2.2), cloak}));
        g.fill(c);
        g.setColor(new Color(8, 4, 10)); g.setStroke(new BasicStroke(1.6f)); g.draw(c);
        // lab coat on the shoulders, stained
        g.setColor(COAT); g.fill(new Arc2D.Double(-12 + lean * 0.4, -22, 36, 44, -80, 160, Arc2D.CHORD));
        g.setColor(new Color(130, 10, 20, 200)); Util.oval(g, 12 + lean * 0.4, 8, 5, 4); Util.oval(g, 8 + lean * 0.4, -12, 3, 3);
        // staff hand (+Y) and free hand (-Y)
        double sx = 20 + lean + raise * 6, sy = 22 - raise * 18 + crouch * 6;
        double planted = p.getCustom();       // 1 = staff planted forward in the ground
        sx += planted * 14; sy -= planted * 8;
        limb(g, 6 + lean * 0.5, 16, sx, sy, 13, 1, 7f, 6f, cloak);
        double fx = 22 + lean + raise * 4 + footOffset(p, 1, 6), fy = -20 + raise * 14;
        limb(g, 6 + lean * 0.5, -16, fx, fy, 13, -1, 7f, 6f, cloak);
        g.setColor(SKIN); Util.oval(g, fx, fy, 4.5, 4.5);
        g.setColor(new Color(230, 220, 230)); for (int f = -1; f <= 1; f++) Util.line(g, fx + 3, fy + f * 2, fx + 8, fy + f * 3);
        // the crook: lies along the arm, swings upright overhead when casting
        double ang = -0.25 - raise * 1.05 + planted * 0.25;
        double len = 58, tx = sx + Math.cos(ang) * len, ty = sy + Math.sin(ang) * len, bx = sx - Math.cos(ang) * 20, by = sy - Math.sin(ang) * 20;
        g.setColor(Util.shade(STAFF, 0.6)); g.setStroke(Util.st(5)); Util.line(g, bx, by, tx, ty);
        g.setColor(STAFF); g.setStroke(Util.st(3.4f)); Util.line(g, bx, by, tx, ty);
        g.setStroke(Util.st(3.4f));
        g.draw(new Arc2D.Double(tx - 8, ty - 8, 16, 16, Math.toDegrees(-ang) - 90, 220, Arc2D.OPEN));
        Color gem = tint == null ? new Color(255, 80, 220) : tint;
        glowDot(g, tx + Math.cos(ang) * 4, ty + Math.sin(ang) * 4, 3 + p.getGlow() * 2.5, gem, 0.6f + p.getGlow() * 0.4f);
        g.setColor(SKIN); Util.oval(g, sx, sy, 4.5, 4.5);
        // head: crown of bone spikes, glowing eyes
        double hx = 14 + lean * 1.2 - crouch * 4;
        g.setColor(new Color(240, 236, 220));
        for (int k = 0; k < 7; k++) {
            double a = Math.PI * 0.55 + k * Math.PI * 0.15;
            Path2D sp = new Path2D.Double();
            sp.moveTo(hx + Math.cos(a - 0.12) * 9, Math.sin(a - 0.12) * 9);
            sp.lineTo(hx + Math.cos(a) * (17 + (k % 2) * 4), Math.sin(a) * (17 + (k % 2) * 4));
            sp.lineTo(hx + Math.cos(a + 0.12) * 9, Math.sin(a + 0.12) * 9);
            sp.closePath(); g.fill(sp);
        }
        blob(g, hx, 0, 10, 10, SKIN);
        Color eye = tint == null ? new Color(255, 120, 255) : Util.shade(tint, 1.3);
        glowDot(g, hx + 6, -3.5, 1.7, eye, 1f); glowDot(g, hx + 6, 3.5, 1.7, eye, 1f);
        if (p.getMouth() > 0.05) { g.setColor(new Color(30, 0, 30)); Util.oval(g, hx + 8, 0, 2 + p.getMouth() * 2, 2 + p.getMouth() * 3); }
    }
}
