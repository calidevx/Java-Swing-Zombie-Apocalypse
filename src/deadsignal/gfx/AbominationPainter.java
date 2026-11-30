package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * THE ABOMINATION (Col. Dimaculangan): an armoured mutant with crimson growths, a bone-blade claw arm
 * and a six-barrel minigun whose barrels really spin. Growths pulse brighter as RAGE builds; he crouches
 * before a leap and spreads his arms to roar when he enrages.
 */
public final class AbominationPainter extends BossPainter {
    private static final Color ARMOR = new Color(44, 50, 40), ARMOR_HI = new Color(84, 92, 70), FLESH = new Color(146, 28, 38), BONE = new Color(228, 216, 190), GUN = new Color(56, 58, 64);

    public AbominationPainter() { super(190); }

    @Override public float getShadowRadius() { return 38; }
    @Override public float getFootstepWeight() { return 0.8f; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double lean = p.getLean() * 8, crouch = p.getCrouch(), raise = p.getRaise(), t = p.getTime(), rage = p.getCustom2();
        for (int side = -1; side <= 1; side += 2) {
            double fx = -2 + footOffset(p, side, 30), fy = side * (20 + crouch * 7);
            limb(g, -4, side * 13, fx, fy, 17, side, 13f, 11f, new Color(36, 40, 32));
            g.setColor(new Color(28, 26, 24)); g.fill(new RoundRectangle2D.Double(fx - 5, fy - 5.5, 15, 11, 5, 5));
        }
        // ammo drum on the back + feed belt
        blob(g, -32, 18, 12, 12, new Color(52, 54, 58));
        g.setColor(new Color(214, 170, 70)); for (int k = 0; k < 8; k++) Util.oval(g, -22 + k * 4.2, 24 + Math.sin(k + t * 8) * 1.5, 1.8, 2.4);
        // claw arm (left, -Y)
        double cx = 34 + footOffset(p, 1, 8) + lean + raise * 6 + Math.max(0, p.getPunch()) * 18, cy = -34 + raise * 8 - Math.max(0, -p.getPunch()) * 8;
        limb(g, 2, -26, cx, cy, 20, -1, 16f, 14f, FLESH);
        g.setColor(new Color(214, 76, 62)); Util.oval(g, 12, -30, 6, 5);
        g.setColor(BONE);
        for (int k = -1; k <= 1; k++) {
            Path2D blade = new Path2D.Double();
            blade.moveTo(cx + 2, cy + k * 6 - 3); blade.quadTo(cx + 16, cy + k * 9, cx + 26 - Math.abs(k) * 4, cy + k * 12); blade.lineTo(cx + 2, cy + k * 6 + 3); blade.closePath();
            g.fill(blade);
        }
        // minigun arm (right, +Y)
        double gx = 12 + footOffset(p, -1, 6) + lean - raise * 6, gy = 30 + raise * 8;
        limb(g, 2, 26, gx, gy, 10, 1, 12f, 11f, ARMOR);
        AffineTransform at = g.getTransform();
        g.translate(gx, gy); g.rotate(-raise * 0.6);
        g.setPaint(new GradientPaint(0, -10, Util.shade(GUN, 1.4), 0, 10, Util.shade(GUN, 0.7))); g.fill(new RoundRectangle2D.Double(-2, -10, 44, 20, 8, 8));
        double spin = p.getCustom();
        for (int k = 0; k < 6; k++) {
            double a = spin + k * Math.PI / 3, by = Math.sin(a) * 6;
            g.setColor(Math.cos(a) > 0 ? new Color(70, 72, 80) : new Color(30, 30, 34)); g.fillRect(40, (int) (by - 1.5), 22, 3);
        }
        g.setColor(new Color(90, 92, 100)); g.fillRect(40, -9, 3, 18); g.fillRect(58, -9, 3, 18);
        if (p.getGlow() > 0.5 && Math.sin(t * 60) > 0) glowDot(g, 66, 0, 5, new Color(255, 200, 90), 1f);
        g.setTransform(at);
        // armoured torso
        AffineTransform at2 = g.getTransform();
        double b = breath(p, 0.02) * (1 + rage * 0.05 * Math.sin(t * 10));
        g.translate(lean * 0.4, 0); g.scale(b * (1 + crouch * 0.1), b * (1 + crouch * 0.08));
        g.setPaint(new GradientPaint(-25, -31, ARMOR_HI, 25, 31, Util.shade(ARMOR, 0.7))); Util.oval(g, 0, 0, 25, 31);
        g.setColor(new Color(30, 34, 26)); g.fill(new RoundRectangle2D.Double(-14, -30, 24, 15, 8, 8)); g.fill(new RoundRectangle2D.Double(-14, 15, 24, 15, 8, 8));
        g.setColor(new Color(220, 180, 50)); g.fillRect(-8, -26, 8, 5);
        g.setColor(new Color(255, 90, 50, 210)); g.setStroke(new BasicStroke(1.8f)); Util.line(g, -10, -8, 4, 0); Util.line(g, 4, 0, -2, 10);
        for (int k = 0; k < 5; k++) {
            double gx2 = -14 - (k % 2) * 6, gy2 = -16 + k * 8, gr = 6 + (k % 3) * 1.5 + Math.sin(t * (3 + rage * 6) + k) * (1.2 + rage * 1.5);
            Color hot = mix(new Color(255, 170, 80), new Color(255, 240, 160), rage);
            g.setPaint(new RadialGradientPaint((float) gx2, (float) gy2, (float) gr, new float[]{0, 0.5f, 1}, new Color[]{hot, FLESH, Util.shade(FLESH, 0.6)}));
            Util.oval(g, gx2, gy2, gr, gr);
        }
        g.setColor(BONE);
        for (int k = 0; k < 3; k++) { double sy = -12 + k * 12; g.fillPolygon(new int[]{-20, -40 - k % 2 * 4, -20}, new int[]{(int) sy - 4, (int) sy, (int) sy + 4}, 3); }
        g.setColor(new Color(20, 22, 18)); g.setStroke(new BasicStroke(1.8f)); Util.ring(g, 0, 0, 25, 31);
        g.setTransform(at2);
        // officer cap + gas mask with red lenses
        double hx = 14 + lean * 1.2 - crouch * 4;
        g.setColor(new Color(40, 46, 32)); g.fill(new Arc2D.Double(hx - 15, -14, 28, 28, 100, 160, Arc2D.CHORD));
        g.setColor(new Color(210, 170, 50)); g.setStroke(new BasicStroke(2f)); g.draw(new Arc2D.Double(hx - 13, -12, 24, 24, 110, 140, Arc2D.OPEN));
        blob(g, hx + 1, 0, 10, 11, new Color(58, 60, 64));
        g.setColor(new Color(34, 36, 40)); Util.oval(g, hx + 10, 0, 4 + p.getMouth() * 2, 4 + p.getMouth() * 2);
        Color lens = mix(new Color(230, 30, 20), new Color(255, 200, 120), rage * 0.6 + p.getGlow() * 0.4);
        glowDot(g, hx + 6, -4.5, 2.4, lens, 1f); glowDot(g, hx + 6, 4.5, 2.4, lens, 1f);
    }
}
