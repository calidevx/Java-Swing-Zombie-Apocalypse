package deadsignal.ui;

import deadsignal.core.Util;
import deadsignal.story.Speaker;

import java.awt.*;
import java.awt.geom.*;

/** Draws a small character portrait for each speaker. */
public final class Portraits {
    private Portraits() { }

    public static void draw(Graphics2D g, Speaker who, int x, int y, int s) {
        Shape oldClip = g.getClip();
        g.setColor(new Color(20, 22, 28)); g.fillRoundRect(x, y, s, s, 10, 10);
        g.clip(new RoundRectangle2D.Float(x, y, s, s, 10, 10));
        g.setPaint(new GradientPaint(x, y, Util.shade(who.getColor(), 0.35), x, y + s, new Color(10, 10, 14))); g.fillRect(x, y, s, s);
        double cx = x + s / 2.0, cy = y + s * 0.52, r = s * 0.27;
        if (who == Speaker.RADIO || who == Speaker.SYSTEM || who == Speaker.TIP) {
            java.util.Random rnd = new java.util.Random(System.nanoTime() / 80_000_000L);
            for (int i = 0; i < 160; i++) { int v = 30 + rnd.nextInt(110); g.setColor(new Color(v, v, v, 120)); g.fillRect(x + rnd.nextInt(s), y + rnd.nextInt(s), 2, 2); }
            g.setColor(new Color(60, 64, 70)); g.fillRoundRect(x + s / 5, y + s / 3, s * 3 / 5, s / 3, 6, 6);
            g.setColor(who == Speaker.SYSTEM ? new Color(255, 70, 60) : new Color(120, 220, 140)); Util.oval(g, x + s * 0.68, y + s / 2.0, 3, 3);
            g.setColor(new Color(150, 150, 150)); g.setStroke(new BasicStroke(2f)); Util.line(g, x + s * 0.7, y + s / 3.0, x + s * 0.82, y + s * 0.15);
        } else {
            Color skin = new Color(196, 150, 112), hair = new Color(24, 18, 14), shirt = new Color(40, 70, 120);
            switch (who) {
                case NOIRAM: skin = new Color(188, 140, 100); shirt = new Color(36, 60, 110); break;
                case KWAK: skin = new Color(200, 156, 118); hair = new Color(30, 24, 20); shirt = new Color(232, 234, 236); break;
                case COLONEL: skin = new Color(170, 128, 100); hair = new Color(150, 150, 150); shirt = new Color(80, 88, 58); break;
                case SHEPHERD: skin = new Color(170, 160, 190); hair = null; shirt = new Color(60, 20, 70); break;
                case TOMAS: skin = new Color(176, 126, 90); hair = new Color(40, 34, 30); shirt = new Color(40, 44, 60); break;
                case NENA: skin = new Color(200, 150, 112); hair = new Color(80, 74, 70); shirt = new Color(236, 236, 240); break;
                case BUBOY: skin = new Color(196, 146, 106); hair = new Color(16, 12, 10); shirt = new Color(236, 240, 244); break;
                case SURVIVOR: skin = new Color(206, 160, 120); hair = new Color(70, 50, 30); shirt = new Color(170, 100, 60); break;
                case NARRATOR: skin = new Color(120, 120, 120); break;
                default: break;
            }
            g.setColor(shirt); g.fill(new Ellipse2D.Double(cx - s * 0.42, cy + r * 0.9, s * 0.84, s * 0.7));
            if (who == Speaker.KWAK) {          // white coat lapels + stethoscope
                g.setColor(new Color(60, 120, 170)); g.fill(new Ellipse2D.Double(cx - r * 0.4, cy + r * 0.9, r * 0.8, r * 1.4));
                g.setColor(new Color(40, 40, 46)); g.setStroke(new BasicStroke(2f)); g.draw(new Arc2D.Double(cx - r * 0.9, cy + r * 0.5, r * 1.8, r * 1.6, 200, 140, Arc2D.OPEN));
                g.setColor(new Color(190, 190, 196)); Util.oval(g, cx + r * 0.55, cy + r * 1.75, 3, 3);
            }
            if (who == Speaker.NENA) { g.setColor(hair); Util.oval(g, cx, cy - r * 1.15, r * 0.45, r * 0.4); }       // hair bun
            if (who == Speaker.TOMAS) { g.setColor(new Color(200, 170, 60)); g.fillRect((int) (cx - r * 0.75), (int) (cy + r * 1.2), 7, 5); }  // guard badge
            if (who == Speaker.BUBOY) { g.setColor(new Color(30, 60, 120)); g.fill(new Ellipse2D.Double(cx - r * 0.15, cy + r * 0.95, r * 0.3, r * 0.9)); } // school necktie
            g.setColor(skin); g.fill(new Ellipse2D.Double(cx - r, cy - r * 1.1, r * 2, r * 2.2));
            if (hair != null) { g.setColor(hair); g.fill(new Arc2D.Double(cx - r, cy - r * 1.15, r * 2, r * 1.4, 0, 180, Arc2D.CHORD)); }
            if (who == Speaker.KWAK) {          // a stubborn little hair tuft that never stays down
                g.setColor(hair); Path2D tuft = new Path2D.Double();
                tuft.moveTo(cx - 2, cy - r * 1.05); tuft.quadTo(cx + r * 0.1, cy - r * 1.7, cx + r * 0.45, cy - r * 1.45); tuft.quadTo(cx + r * 0.2, cy - r * 1.3, cx + 3, cy - r * 1.0); g.fill(tuft);
                g.setColor(new Color(200, 200, 205)); Util.oval(g, cx - r * 0.55, cy - r * 0.75, r * 0.22, r * 0.22);   // head mirror
            }
            if (who == Speaker.NOIRAM) {        // headband + stubble
                g.setColor(new Color(200, 40, 40)); g.fillRect((int) (cx - r), (int) (cy - r * 0.55), (int) (r * 2), (int) (r * 0.18));
            }
            if (who == Speaker.TOMAS || who == Speaker.COLONEL) {   // cap
                g.setColor(who == Speaker.TOMAS ? new Color(30, 34, 50) : new Color(70, 78, 50));
                g.fill(new Arc2D.Double(cx - r * 1.15, cy - r * 1.4, r * 2.3, r * 1.4, 0, 180, Arc2D.CHORD));
                g.fillRect((int) (cx - r * 1.3), (int) (cy - r * 0.75), (int) (r * 2.6), (int) (r * 0.25));
                g.setColor(new Color(210, 180, 60)); Util.oval(g, cx, cy - r * 0.95, 3, 3);
            }
            if (who == Speaker.COLONEL) { g.setColor(new Color(140, 140, 140)); g.fillRect((int) (cx - r * 0.5), (int) (cy + r * 0.35), (int) r, 3); }
            if (who == Speaker.SHEPHERD) {
                g.setColor(new Color(240, 236, 220));
                for (int k = 0; k < 5; k++) {
                    double a = Math.PI * 1.15 + k * Math.PI * 0.175;
                    Path2D sp = new Path2D.Double();
                    sp.moveTo(cx + Math.cos(a - 0.15) * r, cy - r * 0.3 + Math.sin(a - 0.15) * r);
                    sp.lineTo(cx + Math.cos(a) * r * 1.7, cy - r * 0.3 + Math.sin(a) * r * 1.7);
                    sp.lineTo(cx + Math.cos(a + 0.15) * r, cy - r * 0.3 + Math.sin(a + 0.15) * r);
                    sp.closePath(); g.fill(sp);
                }
            }
            g.setColor(who == Speaker.SHEPHERD ? new Color(240, 160, 255) : new Color(30, 24, 20));
            Util.oval(g, cx - r * 0.4, cy - r * 0.05, r * 0.13, r * 0.13); Util.oval(g, cx + r * 0.4, cy - r * 0.05, r * 0.13, r * 0.13);
            if (who == Speaker.KWAK || who == Speaker.NENA) {
                g.setColor(new Color(40, 40, 40)); g.setStroke(new BasicStroke(1.5f));
                Util.ring(g, cx - r * 0.4, cy - r * 0.05, r * 0.28, r * 0.24); Util.ring(g, cx + r * 0.4, cy - r * 0.05, r * 0.28, r * 0.24);
                Util.line(g, cx - r * 0.12, cy - r * 0.05, cx + r * 0.12, cy - r * 0.05);
            }
            if (who == Speaker.TOMAS) { g.setColor(hair); g.fill(new Arc2D.Double(cx - r * 0.45, cy + r * 0.2, r * 0.9, r * 0.45, 0, 180, Arc2D.CHORD)); }  // mustache
            g.setColor(Util.shade(skin, 0.6)); g.setStroke(new BasicStroke(1.5f)); Util.line(g, cx - r * 0.3, cy + r * 0.5, cx + r * 0.3, cy + r * 0.5);
            if (who == Speaker.NOIRAM) { g.setColor(new Color(60, 40, 30, 90)); g.fill(new Arc2D.Double(cx - r, cy - r * 0.4, r * 2, r * 1.5, 180, 180, Arc2D.CHORD)); }
        }
        for (int yy = y; yy < y + s; yy += 3) { g.setColor(new Color(0, 0, 0, 35)); g.fillRect(x, yy, s, 1); }
        g.setClip(oldClip);
        g.setColor(who.getColor()); g.setStroke(new BasicStroke(1.5f)); g.drawRoundRect(x, y, s, s, 10, 10);
    }
}
