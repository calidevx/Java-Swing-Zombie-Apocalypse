package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * THE MAESTRO (Maestro Celso Bautista): a dead bandleader in a tattered tailcoat and top hat. The tails
 * flap as he moves; when he conducts, both arms wave to the beat and the baton leaves a glowing trail.
 */
public final class MaestroPainter extends BossPainter {
    private static final Color COAT = new Color(26, 24, 30), SKIN = new Color(170, 176, 150);

    public MaestroPainter() { super(150); }

    @Override public float getShadowRadius() { return 24; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double t = p.getTime(), raise = p.getRaise(), lean = p.getLean() * 8, beat = p.getCustom();
        for (int side = -1; side <= 1; side += 2) {
            double fx = -2 + footOffset(p, side, 16), fy = side * 8;
            limb(g, -2, side * 6, fx, fy, 10, side, 6f, 5f, new Color(20, 20, 24));
            g.setColor(new Color(10, 10, 12)); Util.oval(g, fx + 4, fy, 6, 3.2);
        }
        // tailcoat tails flapping behind
        for (int side = -1; side <= 1; side += 2) {
            double flap = Math.sin(t * 6 + side + p.getWalk()) * 3 * (0.4 + p.getStride());
            Path2D tail = new Path2D.Double();
            tail.moveTo(-6, side * 4); tail.lineTo(-30 + flap, side * (9 + flap * 0.5)); tail.lineTo(-24 + flap, side * 2); tail.closePath();
            g.setColor(COAT); g.fill(tail); g.setColor(Util.shade(COAT, 0.5)); g.setStroke(new BasicStroke(1f)); g.draw(tail);
        }
        // arms: conducting waves both hands to the beat
        double wave = Math.sin(beat) * raise;
        double bx = 18 + lean + raise * 6 + wave * 6, by = 18 - raise * 6 + Math.cos(beat) * 8 * raise;
        double lx = 16 + lean + raise * 4 - wave * 5, ly = -18 + raise * 4 - Math.cos(beat * 0.5) * 6 * raise;
        limb(g, 2 + lean * 0.5, 12, bx, by, 11, 1, 6f, 5f, COAT);
        limb(g, 2 + lean * 0.5, -12, lx, ly, 11, -1, 6f, 5f, COAT);
        double ba = 0.2 - wave * 0.9 - raise * 0.4;
        double tipX = bx + Math.cos(ba) * 22, tipY = by + Math.sin(ba) * 22;
        if (raise > 0.2) {
            for (int k = 1; k <= 4; k++) {
                double pb = beat - k * 0.25, pw = Math.sin(pb) * raise, pa = 0.2 - pw * 0.9 - raise * 0.4;
                double px = 18 + lean + raise * 6 + pw * 6 + Math.cos(pa) * 22, py = 18 - raise * 6 + Math.cos(pb) * 8 * raise + Math.sin(pa) * 22;
                g.setColor(new Color(255, 230, 150, 140 - k * 30)); Util.oval(g, px, py, 2.5, 2.5);
            }
        }
        g.setColor(new Color(240, 236, 220)); g.setStroke(Util.st(1.8f)); Util.line(g, bx, by, tipX, tipY);
        glowDot(g, tipX, tipY, 1.5, new Color(255, 230, 150), 0.6f + raise * 0.4f);
        g.setColor(new Color(236, 236, 230)); Util.oval(g, bx, by, 4, 4); Util.oval(g, lx, ly, 4, 4);   // white gloves
        // body: tailcoat, white shirt front, red bow tie
        AffineTransform at = g.getTransform();
        g.translate(lean * 0.4, 0); g.rotate(Math.sin(t * 2) * 0.05 * (1 - p.getStride()));
        blob(g, 0, 0, 14, 17, COAT);
        g.setColor(new Color(230, 228, 220)); g.fill(new Arc2D.Double(-2, -8, 20, 16, -75, 150, Arc2D.CHORD));
        g.setColor(new Color(200, 30, 40)); g.fillPolygon(new int[]{12, 16, 12}, new int[]{-4, 0, 4}, 3); g.fillPolygon(new int[]{16, 20, 20}, new int[]{0, -4, 4}, 3);
        g.setTransform(at);
        // head + top hat (brim and crown seen from above)
        double hx = 9 + lean * 1.2;
        blob(g, hx, 0, 8, 8, SKIN);
        g.setColor(new Color(14, 12, 16)); Util.oval(g, hx - 1, 0, 13, 12);
        g.setColor(new Color(36, 32, 40)); Util.oval(g, hx - 1, 0, 8.5, 8);
        g.setColor(new Color(150, 20, 40)); g.setStroke(new BasicStroke(1.5f)); Util.ring(g, hx - 1, 0, 9, 8.5);
        glowDot(g, hx + 9, -3, 1.1, new Color(255, 220, 120), 0.7f); glowDot(g, hx + 9, 3, 1.1, new Color(255, 220, 120), 0.7f);
    }
}
