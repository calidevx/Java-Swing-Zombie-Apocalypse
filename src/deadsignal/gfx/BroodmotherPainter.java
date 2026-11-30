package deadsignal.gfx;

import deadsignal.core.Util;

import java.awt.*;
import java.awt.geom.*;

/**
 * THE BROODMOTHER: a bloated spider-thing. Six legs walk in an alternating tripod gait; severed legs
 * show as bleeding stumps. Her egg sac pulses (and swells before a BROOD), and she rears up her front
 * legs to cast BLOOD RITE.
 */
public final class BroodmotherPainter extends BossPainter {
    private static final Color SHELL = new Color(86, 40, 98), LEG = new Color(52, 24, 60), SAC = new Color(140, 70, 130);

    public BroodmotherPainter() { super(210); }

    @Override public float getShadowRadius() { return 48; }
    @Override public float getFootstepWeight() { return 0.5f; }

    @Override
    public void paint(Graphics2D g, BossPose p) {
        double t = p.getTime(), raise = p.getRaise(), crouch = p.getCrouch();
        int legs = p.getLegs();
        // legs: (2 - i) * 2 + side index -> back legs are lost first
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 3; i++) {
            int id = (2 - i) * 2 + (side > 0 ? 1 : 0);
            double hipX = 12 - i * 13, hipY = side * 14;
            if (id >= legs) {
                g.setColor(LEG); g.setStroke(Util.st(7)); Util.line(g, hipX, hipY, hipX + 4, hipY + side * 12);
                g.setColor(new Color(170, 30, 40)); Util.oval(g, hipX + 4, hipY + side * 12, 4, 4);
                g.setColor(new Color(120, 200, 60, 160)); Util.oval(g, hipX + 5, hipY + side * 15, 2, 2);
                continue;
            }
            double phase = p.getWalk() + (i % 2 == 0 ? 0 : Math.PI) + (side > 0 ? Math.PI : 0);
            double reach = 16 * p.getStride();
            double fx = hipX + 22 - i * 14 + Math.sin(phase) * reach, fy = side * (52 - Math.abs(i - 1) * 4) - side * Math.max(0, Math.cos(phase)) * 6 * p.getStride();
            if (i == 0 && raise > 0.05) { fx = hipX + 30 + raise * 22; fy = side * (40 - raise * 22); }     // reared front legs
            fy *= 1 - crouch * 0.15;
            Point2D.Double knee = joint(hipX, hipY, fx, fy, 30, -side);
            g.setColor(Util.shade(LEG, 0.6)); g.setStroke(Util.st(8)); Util.line(g, hipX, hipY, knee.x, knee.y);
            g.setStroke(Util.st(5.5f)); Util.line(g, knee.x, knee.y, fx, fy);
            g.setColor(LEG); g.setStroke(Util.st(6)); Util.line(g, hipX, hipY, knee.x, knee.y);
            g.setStroke(Util.st(4)); Util.line(g, knee.x, knee.y, fx, fy);
            g.setColor(new Color(120, 70, 130)); Util.oval(g, knee.x, knee.y, 3.5, 3.5);
            g.setColor(new Color(20, 8, 24)); Util.oval(g, fx, fy, 2.6, 2.6);
            if (i == 0 && raise > 0.3) glowDot(g, fx, fy, 2.5, new Color(255, 60, 60), (float) raise);
        }
        // abdomen / egg sac
        double sac = 1 + Math.sin(t * 3) * 0.03 + p.getCustom() * 0.16;
        blob(g, -30, 0, 34 * sac, 28 * sac, SHELL);
        g.setColor(new Color(60, 24, 70)); g.setStroke(new BasicStroke(1.4f));
        for (int k = -2; k <= 2; k++) g.draw(new Arc2D.Double(-60 * sac, k * 9 - 4, 56 * sac, 10, 20, 140, Arc2D.OPEN));
        for (int k = 0; k < 9; k++) {
            double ex = -40 + (k % 3) * 9 + Math.sin(k * 7.1) * 2, ey = (k / 3 - 1) * 11 + Math.cos(k * 3.3) * 2;
            double er = 3.6 + Math.sin(t * 4 + k) * 0.6 + p.getCustom() * 2.5;
            g.setPaint(new RadialGradientPaint((float) ex - 1, (float) ey - 1, (float) er * 1.3f, new float[]{0, 1}, new Color[]{new Color(250, 240, 140), Util.shade(SAC, 0.9)}));
            Util.oval(g, ex, ey, er, er);
        }
        // thorax and head
        double rear = raise * 6 - crouch * 4;
        blob(g, 10 + rear, 0, 19, 17, Util.shade(SHELL, 0.9));
        double hx = 30 + rear * 1.6;
        blob(g, hx, 0, 12, 11, new Color(70, 30, 80));
        double mand = 0.3 + p.getMouth() * 0.9 + Math.sin(t * 8) * 0.1;
        for (int side = -1; side <= 1; side += 2) {
            g.setColor(new Color(220, 210, 190)); g.setStroke(Util.st(3));
            Path2D m = new Path2D.Double();
            m.moveTo(hx + 8, side * 5); m.quadTo(hx + 18, side * (8 + mand * 6), hx + 20, side * (2 + mand * 3));
            g.draw(m);
        }
        for (int k = 0; k < 4; k++) {
            double ey = (k - 1.5) * 4, ex = hx + 6 + (k == 0 || k == 3 ? -2 : 0);
            glowDot(g, ex, ey, 1.3, new Color(255, 40, 40), 0.8f + p.getGlow() * 0.2f);
        }
    }
}
