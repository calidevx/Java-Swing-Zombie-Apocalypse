package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * THE TANK, once the mall's strongman mascot "Big Benjie": a calcified giant with knuckle-walking arms,
 * a torn red singlet and rocky plates. SLAM lifts both fists overhead and smashes them down; THROW raises a boulder.
 */
public final class TankPainter extends BossPainter {
    private static final Color SKIN = new Color(132, 112, 96), ROCK = new Color(104, 96, 88), SINGLET = new Color(170, 36, 34), PANTS = new Color(56, 60, 80);

    public TankPainter() { super(190); }

    @Override public float getShadowRadius() { return 44; }
    @Override public float getFootstepWeight() { return 1f; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double crouch = p.getCrouch(), lean = p.getLean() * 10, raise = p.getRaise();
        // thick legs
        for (int side = -1; side <= 1; side += 2) {
            double fx = -4 + footOffset(p, side, 30) + lean * 0.3, fy = side * (24 + crouch * 6);
            limb(g, -8, side * 16, fx, fy, 16, side, 15f, 13f, PANTS);
            g.setColor(new Color(40, 34, 30)); g.fill(new RoundRectangle2D.Double(fx - 6, fy - 6, 18, 12, 6, 6));
        }
        // the arms: swing while walking, rise for SLAM, punch forward
        double[] hand = new double[4];
        for (int side = -1; side <= 1; side += 2) {
            double swing = footOffset(p, -side, 14);
            double hx = 34 + swing + lean + raise * 4 + p.getPunch() * (side > 0 ? 22 : 6) - crouch * 4;
            double hy = side * (36 - raise * 22 + crouch * 8);
            hand[side > 0 ? 0 : 2] = hx; hand[side > 0 ? 1 : 3] = hy;
            double sx = 6 + lean * 0.5, sy = side * 28;
            limb(g, sx, sy, hx, hy, 24, side, 22f, 18f, SKIN);
        }
        // torso: huge, rocky shoulders behind, singlet over the chest
        double b = breath(p, 0.02) * (1 + crouch * 0.1);
        AffineTransform at = g.getTransform();
        g.translate(lean * 0.4, 0); g.scale(b * (1 + crouch * 0.12), b);
        blob(g, -6, 0, 24, 40, SKIN);
        blob(g, -14, 0, 18, 30, Util.shade(SKIN, 0.85));
        for (int k = 0; k < 6; k++) {
            double px = -20 + (k % 3) * 8, py = (k < 3 ? -1 : 1) * (12 + (k % 2) * 8);
            Path2D plate = new Path2D.Double();
            plate.moveTo(px - 8, py); plate.lineTo(px - 2, py - 7); plate.lineTo(px + 6, py - 3); plate.lineTo(px + 5, py + 6); plate.lineTo(px - 4, py + 7); plate.closePath();
            g.setColor(ROCK); g.fill(plate); g.setColor(Util.shade(ROCK, 0.55)); g.setStroke(new BasicStroke(1.2f)); g.draw(plate);
        }
        g.setColor(SINGLET); g.fill(new Arc2D.Double(-24, -30, 44, 60, -70, 140, Arc2D.CHORD));
        g.setColor(new Color(240, 220, 90)); g.setFont(new Font("SansSerif", Font.BOLD, 7));
        AffineTransform t2 = g.getTransform(); g.rotate(Math.PI / 2); g.drawString("BENJIE", -13, -11); g.setTransform(t2);
        g.setColor(new Color(90, 20, 20)); g.setStroke(new BasicStroke(1.5f)); Util.line(g, 18, -8, 26, 2); Util.line(g, 14, 10, 22, 14);
        g.setTransform(at);
        // fists (drawn over the body when raised or punching)
        for (int k = 0; k < 2; k++) {
            double hx = hand[k * 2], hy = hand[k * 2 + 1], fr = 12 + raise * 3;
            blob(g, hx, hy, fr, fr, Util.shade(SKIN, 0.95));
            g.setColor(Util.shade(SKIN, 0.55)); g.setStroke(new BasicStroke(1.4f));
            for (int f = -1; f <= 1; f++) Util.line(g, hx + fr * 0.4, hy + f * 4, hx + fr * 0.95, hy + f * 4);
        }
        if (p.getCustom() > 0.01) {              // boulder held overhead
            double bx = 40 + lean, by = 0;
            blob(g, bx, by, 22 * p.getCustom(), 20 * p.getCustom(), new Color(118, 110, 100));
            g.setColor(new Color(70, 64, 58)); g.setStroke(new BasicStroke(1.5f)); Util.line(g, bx - 8, by - 6, bx + 4, by + 2);
        }
        // small head sunk between the shoulders
        double hx = 22 + lean * 1.3 - crouch * 6;
        blob(g, hx, 0, 13, 14, Util.shade(SKIN, 1.05));
        g.setColor(new Color(60, 50, 44)); g.fill(new Arc2D.Double(hx - 13, -14, 20, 28, 90, 180, Arc2D.CHORD));
        glowDot(g, hx + 8, -5, 1.8, new Color(255, 200, 60), 0.9f); glowDot(g, hx + 8, 5, 1.8, new Color(255, 200, 60), 0.9f);
        double jaw = 3 + p.getMouth() * 7;
        g.setColor(new Color(40, 10, 10)); g.fill(new Ellipse2D.Double(hx + 8, -jaw, 6 + p.getMouth() * 3, jaw * 2));
        g.setColor(new Color(230, 220, 190)); for (int k = -1; k <= 1; k++) g.fillRect((int) hx + 10, (int) (k * jaw * 0.5) - 1, 3, 2);
    }
}
