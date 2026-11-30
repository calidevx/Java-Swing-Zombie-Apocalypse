package deadsignal.weapon;

import deadsignal.core.Util;

import java.awt.*;

import static deadsignal.weapon.GunArt.*;

/**
 * The artwork for every weapon, side view (for the HUD, armory and rewards) and top-down view
 * (held in the player's hands). Kept in one place so all the guns share one consistent style;
 * each Weapon subclass simply forwards to its own pair of methods here.
 */
final class WeaponArt {
    private WeaponArt() { }

    // ================================================================== M9 PISTOL
    static void pistolSide(Graphics2D g) {
        part(g, poly(14, 1, 23, 1, 21, 15, 19.5, 16.5, 12, 16.5, 11, 15), POLYMER);                 // raked grip
        part(g, poly(15, 3.5, 20.5, 3.5, 19, 14, 13.5, 14), WOOD_DARK);                              // grip panel
        g.setColor(new Color(0, 0, 0, 80)); for (double y = 5; y < 13.5; y += 1.4) g.draw(new java.awt.geom.Line2D.Double(15.4 - (y - 3.5) * 0.15, y, 20.2 - (y - 3.5) * 0.15, y));
        screw(g, 17.6, 5.5); screw(g, 16.5, 12);
        part(g, poly(13, -2, 40, -2, 40, 2, 26, 2, 24, 4, 13, 4), STEEL);                            // frame
        trigger(g, 27, 4.5);
        part(g, rect(12, -8, 31, 6.6, 1.2), STEEL_LIGHT);                                            // slide
        grooves(g, 14, 19, -7.2, -2.4, 1.1);
        g.setColor(new Color(20, 20, 24)); fr(g, 30, -6, 6, 2);                                  // ejection port
        part(g, rect(43, -6.6, 3, 3.4, 0.6), STEEL);                                                 // muzzle
        part(g, rect(41, -9.4, 1.6, 1.6, 0.3), POLYMER); part(g, rect(13, -9.4, 2.4, 1.6, 0.3), POLYMER); // sights
        part(g, poly(10.8, -6.5, 12.5, -7.2, 12.5, -4.5), STEEL);                                   // hammer
        glint(g, 13, 42, -7.4);
    }
    static void pistolTop(Graphics2D g) {
        topPart(g, 8, -2.2, 15, 4.4, STEEL_LIGHT);
        topPart(g, 21.5, -1.2, 2, 2.4, STEEL);
        g.setColor(new Color(20, 20, 24)); fr(g, 14, -0.6, 4, 1);
    }

    // ================================================================== PUMP SHOTGUN
    static void shotgunSide(Graphics2D g) {
        part(g, poly(0, -6.5, 15, -5, 15, 1.5, 11, 2.5, 0, 7), WOOD);                                // stock
        line(g, 2, -4.2, 13, -3.6, new Color(255, 230, 190, 70), 0.6f);
        part(g, rect(-0.8, -7, 1.8, 14.5, 0.6), new Color(30, 30, 30));                              // recoil pad
        part(g, rect(14, -7, 13, 8, 1), STEEL);                                                     // receiver
        g.setColor(new Color(20, 20, 24)); fr(g, 17, -5, 6, 2.2);
        trigger(g, 19, 2);
        part(g, rect(27, -6.8, 29, 2.8, 0.8), STEEL_LIGHT);                                          // barrel
        part(g, rect(27, -3.6, 22, 2.6, 1), STEEL);                                                 // magazine tube
        part(g, rect(31, -4.8, 13, 5.6, 2.2), WOOD);                                                // pump
        grooves(g, 32.5, 43, -4.2, 0.4, 1.3);
        g.setColor(new Color(230, 220, 180)); fo(g, 54, -8, 1, 1);                              // bead sight
        glint(g, 27, 55, -6.3); glint(g, 14.5, 26, -6.5);
    }
    static void shotgunTop(Graphics2D g) {
        topPart(g, 0, -2.6, 12, 5.2, WOOD);
        topPart(g, 11, -2.3, 8, 4.6, STEEL);
        topPart(g, 18, -1.4, 15, 2.8, STEEL_LIGHT);
        topPart(g, 19.5, -2.4, 8, 4.8, WOOD_DARK);
    }

    // ================================================================== MP5 SMG
    static void smgSide(Graphics2D g) {
        line(g, 0, -5, 11, -5, new Color(60, 62, 68), 1.4f);                                          // folding stock struts
        line(g, 0, 2, 11, -1, new Color(60, 62, 68), 1.4f);
        part(g, rect(-1, -6.5, 2.4, 10, 0.8), POLYMER);
        part(g, poly(14, 0, 19, 0, 18, 11, 13, 11), POLYMER);                                         // grip
        grooves(g, 14, 18, 2, 10, 1.2);
        part(g, rect(10, -7, 26, 7.5, 1.4), STEEL);                                                 // receiver
        part(g, rect(14, -9.5, 19, 2.6, 1.2), STEEL_LIGHT);                                         // cocking tube
        trigger(g, 21, 1);
        Shape mag = poly(24, 0.5, 28.5, 0.5, 30.5, 9, 30, 15, 26, 15, 26.5, 9);                       // curved magazine
        part(g, mag, POLYMER);
        grooves(g, 25.5, 29, 3, 13, 1.4);
        part(g, rect(35, -6.5, 9, 6.5, 2), POLYMER);                                                // handguard
        grooves(g, 36, 43, -5.6, -0.8, 1.4);
        part(g, rect(43.5, -5, 7, 2.6, 0.6), STEEL_LIGHT);                                          // barrel
        part(g, poly(46, -5, 48, -10, 50, -10, 51, -5), STEEL);                                       // front sight hood
        part(g, poly(13, -9.5, 15, -12, 17, -9.5), STEEL);                                            // rear sight drum
        glint(g, 11, 35, -6.6);
    }
    static void smgTop(Graphics2D g) {
        topPart(g, 3, -2.2, 6, 4.4, POLYMER);
        topPart(g, 8, -2.8, 15, 5.6, STEEL);
        topPart(g, 22, -2.4, 4, 4.8, POLYMER);
        topPart(g, 25.5, -1, 4, 2, STEEL_LIGHT);
    }

    // ================================================================== M4 RIFLE
    static void rifleSide(Graphics2D g) {
        part(g, rect(4, -4.6, 12, 3, 1), STEEL);                                                    // buffer tube
        part(g, poly(-1, -7, 8, -6, 9, 3, 3, 4, -1, 4), POLYMER);                                     // collapsible stock
        part(g, poly(16, 0, 21, 0, 20, 11, 15.5, 11), POLYMER);                                       // grip
        grooves(g, 16, 20, 2, 10, 1.3);
        part(g, rect(14, -7, 18, 7.6, 1.2), new Color(60, 62, 58));                                 // receiver
        rail(g, 15, 32, -7);
        trigger(g, 23, 1);
        Shape mag = poly(25, 0.5, 30, 0.5, 31.5, 8, 31, 14, 26.5, 14, 26.5, 8);
        part(g, mag, new Color(52, 54, 50));
        part(g, rect(31.5, -6.6, 15, 6.6, 1), POLYMER);                                             // quad-rail handguard
        rail(g, 32, 46.5, -6.6);
        for (double x = 33; x < 46; x += 2.4) { g.setColor(new Color(0, 0, 0, 120)); fr(g, x, -4, 1, 2); }
        part(g, rect(46.5, -4.2, 7, 2.2, 0.6), STEEL_LIGHT);                                        // barrel
        part(g, rect(53, -4.8, 3.6, 3.4, 0.6), STEEL);                                              // flash hider
        grooves(g, 54, 56.2, -4.4, -1.8, 0.8);
        part(g, poly(45, -6.6, 46.5, -11, 48, -11, 49, -6.6), POLYMER);                               // front sight post
        part(g, rect(20, -12.4, 7, 4.6, 1.6), POLYMER);                                             // red-dot optic
        g.setColor(new Color(255, 70, 60)); fo(g, 26, -11.2, 1, 1);
        g.setColor(new Color(120, 200, 255, 160)); fr(g, 26, -11.6, 1, 2);
        glint(g, 15, 31, -5.6);
    }
    static void rifleTop(Graphics2D g) {
        topPart(g, 0, -2.4, 7, 4.8, POLYMER);
        topPart(g, 6, -1, 5, 2, STEEL);
        topPart(g, 10, -2.6, 13, 5.2, new Color(60, 62, 58));
        topPart(g, 22, -2.2, 10, 4.4, POLYMER);
        topPart(g, 31, -0.9, 6, 1.8, STEEL_LIGHT);
        topPart(g, 14, -1.6, 4, 3.2, POLYMER);
    }

    // ================================================================== FLAMETHROWER
    static void flameSide(Graphics2D g, double t) {
        part(g, rect(2, -11, 14, 9, 4.5), new Color(176, 36, 30));                                  // fuel canister
        line(g, 4, -9, 14, -9, new Color(255, 200, 190, 90), 0.7f);
        part(g, rect(5, -12.5, 3, 2, 0.5), BRASS);                                                  // valve
        g.setColor(new Color(250, 210, 40)); g.fill(poly(10, -6, 13, -6, 11.5, -8.6));              // hazard sign
        part(g, rect(0, -2, 38, 4.6, 2), STEEL);                                                    // main pipe
        part(g, poly(10, 2, 15, 2, 14, 12, 9.5, 12), POLYMER);                                        // rear grip
        trigger(g, 16, 2.6);
        part(g, poly(27, 2, 31, 2, 30.5, 10, 27, 10), POLYMER);                                       // front grip
        line(g, 15, -6, 22, -4, new Color(40, 40, 44), 1.1f);                                         // fuel hose
        line(g, 22, -4, 26, -2, new Color(40, 40, 44), 1.1f);
        part(g, rect(34, -4.4, 15, 8.8, 2), new Color(80, 84, 90));                                 // heat shield
        g.setColor(new Color(10, 10, 12)); for (double x = 36; x < 48; x += 2.6) { fo(g, x, -3, 1, 1); fo(g, x, 1, 1, 1); }
        part(g, rect(49, -2.4, 5, 4.8, 1), STEEL_LIGHT);                                            // nozzle
        double f = 2.5 + Math.sin(t * 20) * 0.6;
        g.setPaint(new RadialGradientPaint(56f, 0f, (float) (f * 1.6), new float[]{0, 1}, new Color[]{new Color(120, 180, 255, 230), new Color(255, 140, 40, 0)}));
        g.fill(new java.awt.geom.Ellipse2D.Double(54, -f, f * 1.6, f * 2));                       // pilot light
        glint(g, 1, 37, -1.4);
    }
    static void flameTop(Graphics2D g, double t) {
        topPart(g, 1, -4.5, 13, 9, new Color(176, 36, 30));
        topPart(g, 12, -1.5, 18, 3, STEEL);
        topPart(g, 27, -2.6, 8, 5.2, new Color(80, 84, 90));
        g.setColor(new Color(255, 160, 40, 200)); Util.oval(g, 37, 0, 1.6 + Math.sin(t * 20) * 0.4, 1.4);
    }

    // ================================================================== TESLA RIFLE
    static void teslaSide(Graphics2D g, double t) {
        part(g, poly(0, -6, 12, -5, 12, 3, 6, 5, 0, 4), new Color(44, 50, 62));                       // stock
        part(g, poly(13, 1, 18, 1, 17, 11, 12.5, 11), POLYMER);                                       // grip
        trigger(g, 20, 1.6);
        part(g, rect(11, -7, 30, 8, 2), new Color(62, 70, 86));                                     // body
        Shape tube = rect(14, -12.5, 20, 4.4, 2.2);                                                 // capacitor tube
        g.setColor(new Color(40, 50, 60)); g.fill(tube);
        float pulse = (float) (0.6 + 0.4 * Math.sin(t * 6));
        g.setColor(new Color(110, 230, 255, (int) (140 + 100 * pulse))); g.fill(rect(15, -11.6, 18 * pulse + 1, 2.6, 1.3));
        g.setColor(new Color(200, 240, 255)); g.setStroke(new BasicStroke(0.5f)); g.draw(tube);
        for (int k = 0; k < 5; k++) part(g, rect(22 + k * 3.2, -8.4, 2.2, 10.8, 0.8), new Color(200, 120, 60)); // copper coils
        part(g, rect(41, -4, 6, 4, 0.8), STEEL_LIGHT);                                              // emitter base
        part(g, poly(46, -4, 54, -7, 54, -5.6, 47, -2.6), STEEL);                                     // emitter prongs
        part(g, poly(46, 0, 54, 3, 54, 1.6, 47, -1.4), STEEL);
        g.setColor(new Color(160, 240, 255, 220)); g.setStroke(new BasicStroke(0.7f));
        java.awt.geom.Path2D arc = new java.awt.geom.Path2D.Double();
        arc.moveTo(53.5, -6.2);
        for (int k = 1; k <= 5; k++) arc.lineTo(53.5 + Math.sin(t * 40 + k * 2.1) * 1.4, -6.2 + k * 1.6);
        g.draw(arc);
        g.setPaint(new RadialGradientPaint(53.5f, -2f, 5f, new float[]{0, 1}, new Color[]{new Color(120, 230, 255, 150), new Color(120, 230, 255, 0)}));
        g.fill(new java.awt.geom.Ellipse2D.Double(48.5, -7, 10, 10));
        glint(g, 12, 40, -6.6);
    }
    static void teslaTop(Graphics2D g, double t) {
        topPart(g, 1, -2.4, 9, 4.8, new Color(44, 50, 62));
        topPart(g, 9, -2.8, 22, 5.6, new Color(62, 70, 86));
        g.setColor(new Color(200, 120, 60)); for (int k = 0; k < 4; k++) fr(g, 16 + k * 3, -3, 2, 6);
        g.setColor(new Color(110, 230, 255, (int) (160 + 80 * Math.sin(t * 6)))); fr(g, 10, -0.6, 14, 1);
        topPart(g, 30, -1.6, 5, 3.2, STEEL_LIGHT);
        g.setColor(new Color(150, 235, 255, 220)); Util.oval(g, 36.5, 0, 1.6 + Math.random() * 0.6, 1.6);
    }

    // ================================================================== M14 MARKSMAN
    static void marksmanSide(Graphics2D g) {
        part(g, poly(-2, -5.5, 14, -4, 35, -4, 35, -0.8, 19, -0.8, 16, 2.5, 11, 3.5, -2, 6.5), WOOD); // full wooden stock
        line(g, 0, -3.8, 33, -3, new Color(255, 230, 190, 70), 0.6f);
        part(g, rect(-3, -6, 1.8, 13, 0.6), new Color(30, 30, 30));
        trigger(g, 20, 1);
        part(g, rect(16, -6.6, 16, 3.2, 0.8), STEEL);                                               // receiver
        part(g, rect(22, -0.2, 5, 6, 0.6), STEEL);                                                  // box magazine
        part(g, rect(32, -5.4, 22, 2.2, 0.6), STEEL_LIGHT);                                         // long barrel
        part(g, rect(54, -6.2, 4.2, 3.8, 0.6), STEEL);                                              // muzzle brake
        g.setColor(new Color(10, 10, 12)); fr(g, 55, -5.6, 1, 2); fr(g, 57, -5.6, 1, 2);
        part(g, rect(14, -9, 3, 3, 0.6), POLYMER); part(g, rect(27, -9, 3, 3, 0.6), POLYMER);         // scope mounts
        part(g, rect(11, -13, 21, 4.4, 2.2), new Color(30, 32, 36));                                // scope tube
        part(g, rect(9, -14, 4, 6.4, 1.2), new Color(30, 32, 36));                                  // eyepiece
        part(g, rect(29, -14.4, 5, 7.2, 1.4), new Color(30, 32, 36));                               // objective bell
        g.setColor(new Color(90, 170, 230)); fr(g, 33, -13, 1, 4);                              // lens glint
        part(g, rect(19, -15.4, 3, 2.4, 0.6), POLYMER);                                             // turret
        glint(g, 12, 30, -12.4);
    }
    static void marksmanTop(Graphics2D g) {
        topPart(g, 0, -2.6, 22, 5.2, WOOD);
        topPart(g, 9, -1.8, 16, 3.6, new Color(30, 32, 36));
        topPart(g, 25, -0.9, 14, 1.8, STEEL_LIGHT);
        topPart(g, 38.5, -1.4, 3.5, 2.8, STEEL);
    }

    // ================================================================== M79 LAUNCHER
    static void launcherSide(Graphics2D g) {
        part(g, poly(0, -5, 16, -4, 16, 3, 10, 3, 0, 7), WOOD);                                         // wooden stock
        line(g, 2, -2.6, 14, -2.2, new Color(255, 230, 190, 60), 0.6f);
        part(g, rect(-1, -5.5, 1.8, 13, 0.6), new Color(40, 40, 40));
        part(g, rect(15, -6, 8, 8, 1.4), STEEL);                                                    // receiver / hinge
        g.setColor(new Color(150, 150, 156)); fo(g, 20, -1, 2, 2);
        trigger(g, 18, 2.4);
        part(g, rect(23, -8.4, 25, 10.6, 2.8), OLIVE);                                              // fat barrel
        line(g, 24, -7, 47, -7, new Color(255, 255, 255, 60), 0.8f);
        part(g, rect(47, -9, 3.4, 11.8, 1.4), GunArt.shade(OLIVE, 0.8));                            // muzzle ring
        part(g, rect(27, 2, 12, 3.6, 1.6), WOOD);                                                   // fore-end
        part(g, poly(25, -8.4, 27, -15, 30, -15, 31, -8.4), POLYMER);                                 // ladder sight
        g.setColor(new Color(10, 10, 12)); fr(g, 27, -13, 2, 3);
        part(g, rect(45, -11, 1.6, 2.6, 0.4), POLYMER);                                             // front blade
    }
    static void launcherTop(Graphics2D g) {
        topPart(g, 0, -2.6, 13, 5.2, WOOD);
        topPart(g, 12, -2.6, 5, 5.2, STEEL);
        topPart(g, 16, -3.6, 15, 7.2, OLIVE);
        topPart(g, 30.5, -3.9, 2.5, 7.8, GunArt.shade(OLIVE, 0.8));
    }
}
