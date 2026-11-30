package deadsignal.weapon;

import java.awt.*;
import java.awt.geom.*;

/**
 * Small drawing kit shared by every weapon's artwork: shaded parts with outlines, polygons,
 * rails, screws and glints. Package-private: only weapons use it.
 */
final class GunArt {
    static final Color STEEL = new Color(52, 55, 62), STEEL_LIGHT = new Color(96, 100, 110), POLYMER = new Color(34, 35, 38),
            WOOD = new Color(132, 84, 46), WOOD_DARK = new Color(96, 58, 30), OLIVE = new Color(84, 92, 62), BRASS = new Color(200, 160, 70);

    private GunArt() { }

    static Shape poly(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        p.closePath();
        return p;
    }
    static Shape rect(double x, double y, double w, double h, double r) { return new RoundRectangle2D.Double(x, y, w, h, r, r); }

    /** Fills a part lit from above (light top edge, dark bottom) and outlines it. */
    static void part(Graphics2D g, Shape s, Color c) {
        Rectangle2D b = s.getBounds2D();
        g.setPaint(new GradientPaint(0, (float) b.getMinY(), shade(c, 1.45), 0, (float) b.getMaxY(), shade(c, 0.72)));
        g.fill(s);
        g.setColor(shade(c, 0.42)); g.setStroke(new BasicStroke(0.55f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(s);
    }
    static void line(Graphics2D g, double x1, double y1, double x2, double y2, Color c, float w) {
        g.setColor(c); g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); g.draw(new Line2D.Double(x1, y1, x2, y2));
    }
    /** A thin white highlight along the top of a metal part. */
    static void glint(Graphics2D g, double x1, double x2, double y) { line(g, x1, y, x2, y, new Color(255, 255, 255, 90), 0.5f); }
    static void screw(Graphics2D g, double x, double y) {
        g.setColor(new Color(150, 150, 156)); g.fill(new Ellipse2D.Double(x - 0.6, y - 0.6, 1.2, 1.2));
    }
    /** Picatinny rail teeth along the top of a receiver. */
    static void rail(Graphics2D g, double x1, double x2, double y) {
        part(g, rect(x1, y - 1, x2 - x1, 1.4, 0.4), POLYMER);
        g.setColor(new Color(20, 20, 22)); for (double x = x1 + 0.8; x < x2 - 0.5; x += 1.6) g.fill(new Rectangle2D.Double(x, y - 1.6, 0.9, 0.8));
    }
    /** Evenly spaced dark grooves (grip texture, pump ridges, slide serrations). */
    static void grooves(Graphics2D g, double x1, double x2, double y1, double y2, double step) {
        g.setColor(new Color(0, 0, 0, 90)); g.setStroke(new BasicStroke(0.45f));
        for (double x = x1; x <= x2; x += step) g.draw(new Line2D.Double(x, y1, x, y2));
    }
    static void trigger(Graphics2D g, double x, double y) {
        g.setColor(new Color(30, 30, 34)); g.setStroke(new BasicStroke(0.9f));
        g.draw(new Arc2D.Double(x - 3, y - 2.5, 6.5, 6, 180, 200, Arc2D.OPEN));
        g.draw(new Line2D.Double(x, y, x - 0.5, y + 2.3));
    }

    static void fr(Graphics2D g, double x, double y, double w, double h) { g.fill(new Rectangle2D.Double(x, y, w, h)); }
    static void fo(Graphics2D g, double x, double y, double w, double h) { g.fill(new Ellipse2D.Double(x, y, w, h)); }

    static Color shade(Color c, double f) {
        return new Color(clamp(c.getRed() * f), clamp(c.getGreen() * f), clamp(c.getBlue() * f), c.getAlpha());
    }
    private static int clamp(double v) { return (int) Math.max(0, Math.min(255, v)); }

    // ------------------------------------------------------------------ top-down helpers (weapon held in hands)
    /** A top-down part: a rounded strip with a highlight down the middle. */
    static void topPart(Graphics2D g, double x, double y, double w, double h, Color c) {
        Shape s = rect(x, y, w, h, Math.min(w, h) * 0.6);
        g.setPaint(new GradientPaint(0, (float) y, shade(c, 1.4), 0, (float) (y + h), shade(c, 0.75)));
        g.fill(s);
        g.setColor(shade(c, 0.4)); g.setStroke(new BasicStroke(0.6f)); g.draw(s);
        g.setColor(new Color(255, 255, 255, 60)); g.fill(new Rectangle2D.Double(x + 0.5, y + h * 0.3, w - 1, Math.max(0.5, h * 0.18)));
    }
}
