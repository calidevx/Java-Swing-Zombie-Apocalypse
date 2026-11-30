package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * Padre Anselmo, THE CENSER: a towering rotting priest in a torn cassock and purple stole, swinging a
 * brass incense burner that pours green smoke. When casting MIASMA he whirls it in a circle overhead.
 */
public final class CenserPainter extends BossPainter {
    private static final Color ROBE = new Color(34, 26, 40), STOLE = new Color(110, 40, 120), SKIN = new Color(150, 160, 130), BRASS = new Color(196, 160, 70);

    public CenserPainter() { super(150); }

    @Override public float getShadowRadius() { return 30; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double t = p.getTime(), crouch = p.getCrouch(), lean = p.getLean() * 8;
        // feet poking out from under the robe
        for (int side = -1; side <= 1; side += 2) {
            double fx = 8 + footOffset(p, side, 24) + lean * 0.5, fy = side * 11;
            g.setColor(new Color(20, 16, 18)); Util.oval(g, fx + 6, fy, 7, 4.5);
        }
        // robe with a ragged swaying hem
        Path2D robe = new Path2D.Double();
        int n = 22;
        for (int k = 0; k <= n; k++) {
            double a = k / (double) n * Math.PI * 2;
            double rr = 27 + (k % 2 == 0 ? 3 : -1) + Math.sin(t * 3 + k) * 1.5 + Math.sin(p.getWalk() + a) * 2 * p.getStride();
            double x = Math.cos(a) * rr * (1 + crouch * 0.1) + lean * 0.4, y = Math.sin(a) * rr * 0.92 * (1 + crouch * 0.15);
            if (k == 0) robe.moveTo(x, y); else robe.lineTo(x, y);
        }
        robe.closePath();
        g.setPaint(new RadialGradientPaint(-6, -4, 34, new float[]{0, 1}, new Color[]{Util.shade(ROBE, 1.6), Util.shade(ROBE, 0.7)}));
        g.fill(robe);
        g.setColor(new Color(12, 8, 14)); g.setStroke(new BasicStroke(1.6f)); g.draw(robe);
        // stole: two strips over the shoulders with gold crosses
        for (int side = -1; side <= 1; side += 2) {
            g.setColor(STOLE); g.fill(new RoundRectangle2D.Double(-22 + lean * 0.3, side * 9 - 3, 34, 7, 5, 5));
            g.setColor(new Color(220, 180, 70)); g.fillRect((int) (-14 + lean * 0.3), side * 9 - 2, 2, 5); g.fillRect((int) (-15 + lean * 0.3), side * 9, 4, 1);
        }
        // censer arm (right side, +Y) and censer
        double orbit = p.getCustom(), swing = Math.sin(t * 2.6) * 0.7;
        double hx = 18 + p.getRaise() * 8 + p.getPunch() * 10 + lean, hy = 22 - p.getRaise() * 6;
        double ca = p.getRaise() > 0.5 ? orbit : Math.PI * 0.15 + swing;
        double cr = 26 + p.getRaise() * 18;
        double cx = hx + Math.cos(ca) * cr, cy = hy + Math.sin(ca) * cr;
        limb(g, 4 + lean * 0.5, 17, hx, hy, 13, 1, 8f, 7f, ROBE);
        g.setColor(new Color(120, 110, 80)); g.setStroke(new BasicStroke(1.6f)); Util.line(g, hx, hy, cx, cy);
        for (int k = 0; k < 3; k++) {         // green smoke trailing the censer
            double sx = cx - Math.cos(ca + 0.5) * k * 7, sy = cy - Math.sin(ca + 0.5) * k * 7;
            g.setColor(new Color(120, 220, 90, 70 - k * 18 + (int) (p.getGlow() * 60))); Util.oval(g, sx, sy, 7 + k * 3, 7 + k * 3);
        }
        blob(g, cx, cy, 7, 7, BRASS);
        g.setColor(new Color(170, 255, 120, 160 + (int) (Math.sin(t * 9) * 60))); for (int k = 0; k < 4; k++) Util.oval(g, cx + Math.cos(k * 1.57 + t) * 3.5, cy + Math.sin(k * 1.57 + t) * 3.5, 1.2, 1.2);
        g.setColor(SKIN); Util.oval(g, hx, hy, 4.5, 4.5);
        // left arm holding a black prayer book
        double lx = 16 + footOffset(p, 1, 4) + p.getRaise() * 6 + lean, ly = -20 + p.getRaise() * 4;
        limb(g, 4 + lean * 0.5, -17, lx, ly, 12, -1, 8f, 7f, ROBE);
        g.setColor(new Color(16, 14, 16)); g.fill(new RoundRectangle2D.Double(lx - 2, ly - 6, 9, 12, 2, 2));
        g.setColor(new Color(200, 170, 60)); g.fillRect((int) lx + 2, (int) ly - 3, 1, 6); g.fillRect((int) lx, (int) ly - 1, 5, 1);
        g.setColor(SKIN); Util.oval(g, lx, ly, 4, 4);
        // collar and head
        double headX = 9 + lean * 1.1 - crouch * 3;
        g.setColor(new Color(20, 16, 22)); Util.oval(g, headX - 2, 0, 13, 13);
        g.setColor(new Color(235, 235, 230)); g.fillRect((int) headX - 1, -6, 3, 12);
        blob(g, headX + 2, 0, 11, 10, SKIN);
        g.setColor(new Color(90, 110, 80, 150)); Util.oval(g, headX - 2, -4, 4, 3); Util.oval(g, headX + 1, 5, 3, 2);
        g.setColor(new Color(60, 70, 50)); g.setStroke(new BasicStroke(1f)); Util.line(g, headX - 3, 3, headX + 4, 6);
        Color eye = mix(new Color(210, 240, 80), new Color(240, 255, 200), p.getGlow());
        glowDot(g, headX + 8, -3.5, 1.6, eye, 0.8f + p.getGlow() * 0.2f); glowDot(g, headX + 8, 3.5, 1.6, eye, 0.8f + p.getGlow() * 0.2f);
        if (p.getMouth() > 0.05) { g.setColor(new Color(30, 10, 10)); Util.oval(g, headX + 10, 0, 2 + p.getMouth() * 2, 3 + p.getMouth() * 3); }
    }
}
