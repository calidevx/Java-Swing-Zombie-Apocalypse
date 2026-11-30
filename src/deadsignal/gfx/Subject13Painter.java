package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * SUBJECT 13: BioGen's escaped super-soldier. Lanky grey-blue body with glowing cyan veins, a black
 * containment harness, broken shackles, long blade claws. It crouches and drives its fists into the
 * floor for FAULT LINE, and leans into a sprint when it dashes.
 */
public final class Subject13Painter extends BossPainter {
    private static final Color SKIN = new Color(150, 166, 184), HARNESS = new Color(26, 28, 34), VEIN = new Color(90, 230, 255);

    public Subject13Painter() { super(140); }

    @Override public float getShadowRadius() { return 22; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double lean = p.getLean() * 9, crouch = p.getCrouch(), raise = p.getRaise(), t = p.getTime();
        for (int side = -1; side <= 1; side += 2) {
            double fx = -4 + footOffset(p, side, 22) - lean * 0.4, fy = side * (10 + crouch * 8);
            limb(g, -4, side * 7, fx, fy, 13, side, 7f, 5.5f, Util.shade(SKIN, 0.8));
            g.setColor(new Color(60, 64, 70)); Util.oval(g, fx + 4, fy, 6, 3.4);
            g.setColor(new Color(230, 230, 220)); for (int k = -1; k <= 1; k++) Util.oval(g, fx + 10, fy + k * 2, 1.2, 1.2);
        }
        double[] hands = new double[4];
        for (int side = -1; side <= 1; side += 2) {
            double swing = footOffset(p, -side, 12);
            double hx = 18 + swing + lean * 1.2 + raise * 10 + (side > 0 ? p.getPunch() * 20 : 0) - (p.getLean() > 0.5 ? 26 : 0);
            double hy = side * (20 - raise * 12 + crouch * 6);
            limb(g, 6 + lean * 0.5, side * 13, hx, hy, 15, side, 6f, 5f, SKIN);
            hands[side > 0 ? 0 : 2] = hx; hands[side > 0 ? 1 : 3] = hy;
            g.setColor(new Color(40, 40, 46)); g.fill(new RoundRectangle2D.Double(hx - 8, hy - 3.5, 6, 7, 2, 2));       // broken shackle
            g.setColor(new Color(120, 120, 126)); g.setStroke(new BasicStroke(1.2f));
            Util.line(g, hx - 8, hy, hx - 14 - Math.sin(t * 6 + side) * 2, hy + side * 4);
        }
        for (int k = 0; k < 2; k++) {        // blade claws
            double hx = hands[k * 2], hy = hands[k * 2 + 1];
            g.setColor(new Color(235, 240, 245));
            for (int f = -1; f <= 1; f++) {
                Path2D c = new Path2D.Double();
                c.moveTo(hx, hy + f * 2.2 - 1); c.lineTo(hx + 13 + raise * 3, hy + f * 3.5); c.lineTo(hx, hy + f * 2.2 + 1); c.closePath();
                g.fill(c);
            }
            if (p.getGlow() > 0.1) glowDot(g, hx + 6, hy, 2, VEIN, p.getGlow());
        }
        // torso with harness
        AffineTransform at = g.getTransform();
        g.translate(lean * 0.5, 0); g.scale(breath(p, 0.025) * (1 + crouch * 0.1), 1 + crouch * 0.12);
        blob(g, 2, 0, 15, 17, SKIN);
        g.setColor(new Color(VEIN.getRed(), VEIN.getGreen(), VEIN.getBlue(), 120 + (int) (60 * Math.sin(t * 5)) + (int) (p.getGlow() * 70)));
        g.setStroke(new BasicStroke(1.3f));
        Path2D vein = new Path2D.Double(); vein.moveTo(-8, -8); vein.quadTo(0, -2, -4, 6); vein.quadTo(2, 10, 10, 8); g.draw(vein);
        Util.line(g, 4, -12, 10, -4);
        g.setColor(HARNESS); g.setStroke(new BasicStroke(3.2f));
        Util.line(g, -10, -12, 12, 12); Util.line(g, -10, 12, 12, -12);
        g.setColor(new Color(200, 200, 60)); g.fillRect(-2, -3, 6, 6);
        g.setColor(Color.BLACK); g.setFont(new Font("SansSerif", Font.BOLD, 5)); g.drawString("13", -2, 2);
        g.setTransform(at);
        // elongated head
        double hx = 18 + lean * 1.4 - crouch * 4;
        blob(g, hx, 0, 10, 7.5, Util.shade(SKIN, 1.08));
        g.setColor(new Color(40, 44, 52)); g.fill(new RoundRectangle2D.Double(hx + 2, -4, 7, 8, 3, 3));
        glowDot(g, hx + 6, -3.2, 1.4, VEIN, 1f); glowDot(g, hx + 6, 3.2, 1.4, VEIN, 1f);
    }
}
