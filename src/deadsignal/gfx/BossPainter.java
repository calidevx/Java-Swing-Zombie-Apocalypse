package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * ABSTRACT boss artist. Each subclass draws one boss, at the origin, facing +X, from a {@link BossPose}.
 * The base class offers shared anatomy helpers (two-bone limbs with knees/elbows, eyes, glow, shading)
 * so every boss walks, swings and casts with real moving parts instead of sliding a static picture.
 */
public abstract class BossPainter {
    private final int size;

    protected BossPainter(int size) { this.size = size; }

    /** Draws the body. The graphics origin is the boss centre, +X is forward. */
    public abstract void paint(Graphics2D g, BossPose p);
    /** Radius of the ground shadow. */
    public abstract float getShadowRadius();
    /** Size of the square buffer the body is painted into. */
    public final int getSize() { return size; }
    /** Hook: heavy bosses shake the screen and kick up more dust on every step. */
    public float getFootstepWeight() { return 0.3f; }
    /** Where the feet are, relative to the centre (for footstep dust). */
    public float getFootSpread() { return size * 0.12f; }

    // ------------------------------------------------------------------ anatomy helpers
    /** Two-bone limb from (x1,y1) to (x2,y2) with segment length {@code seg}; the joint bends to {@code bend} (+1/-1). */
    protected static Point2D.Double joint(double x1, double y1, double x2, double y2, double seg, double bend) {
        double dx = x2 - x1, dy = y2 - y1, d = Math.max(0.001, Math.hypot(dx, dy));
        double half = Math.min(d / 2, seg), h = Math.sqrt(Math.max(0, seg * seg - half * half));
        double mx = x1 + dx / 2, my = y1 + dy / 2;
        return new Point2D.Double(mx - dy / d * h * bend, my + dx / d * h * bend);
    }

    protected static void limb(Graphics2D g, double x1, double y1, double x2, double y2, double seg, double bend, float w1, float w2, Color c) {
        Point2D.Double k = joint(x1, y1, x2, y2, seg, bend);
        g.setColor(Util.shade(c, 0.6));
        g.setStroke(Util.st(w1 + 2)); Util.line(g, x1, y1, k.x, k.y);
        g.setStroke(Util.st(w2 + 2)); Util.line(g, k.x, k.y, x2, y2);
        g.setColor(c);
        g.setStroke(Util.st(w1)); Util.line(g, x1, y1, k.x, k.y);
        g.setStroke(Util.st(w2)); Util.line(g, k.x, k.y, x2, y2);
        g.setColor(Util.shade(c, 1.2)); Util.oval(g, k.x, k.y, w2 * 0.45, w2 * 0.45);
    }

    /** A shaded ellipse with an outline: the basic "body part" shape. */
    protected static void blob(Graphics2D g, double cx, double cy, double rx, double ry, Color c) {
        g.setPaint(new RadialGradientPaint((float) (cx - rx * 0.35), (float) (cy - ry * 0.4), (float) Math.max(rx, ry) * 1.3f,
                new float[]{0f, 1f}, new Color[]{Util.shade(c, 1.3), Util.shade(c, 0.62)}));
        Util.oval(g, cx, cy, rx, ry);
        g.setColor(Util.shade(c, 0.4)); g.setStroke(new BasicStroke(1.4f)); Util.ring(g, cx, cy, rx, ry);
    }

    protected static void glowDot(Graphics2D g, double x, double y, double r, Color c, double strength) {
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) (r * 3), new float[]{0f, 1f},
                new Color[]{Util.alpha(c, (int) (180 * strength)), Util.alpha(c, 0)}));
        Util.oval(g, x, y, r * 3, r * 3);
        g.setColor(Util.shade(c, 1.4)); Util.oval(g, x, y, r, r);
    }

    /** Walking feet positions along X: returns the forward offset of foot {@code side} (+1/-1). */
    protected static double footOffset(BossPose p, int side, double reach) { return Math.sin(p.getWalk() + (side > 0 ? 0 : Math.PI)) * reach * p.getStride(); }
    /** Foot lift (0..1) for a simple walk cycle. */
    protected static double footLift(BossPose p, int side) { return Math.max(0, Math.cos(p.getWalk() + (side > 0 ? 0 : Math.PI))) * p.getStride(); }
    /** Breathing scale, applied around the torso. */
    protected static double breath(BossPose p, double amount) { return 1 + Math.sin(p.getTime() * 2.2) * amount; }

    protected static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t), (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t), (int) (a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
}
