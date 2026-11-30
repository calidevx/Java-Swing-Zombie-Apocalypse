package deadsignal.gfx;

import deadsignal.core.Const;
import deadsignal.core.Util;
import deadsignal.world.Tile;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Sprite factory: generates every tile texture and animated character frame in code.
 * Internal arrays are private; callers ask for frames through typed methods (encapsulation).
 */
public final class Assets {
    // Internal indices (match the enum ordinals of ZombieSprite). Boss bodies are drawn live by BossPainter subclasses.
    private static final class Z { static final int WALKER = 0, RUNNER = 1, BRUTE = 2, SPITTER = 3, EXPLODER = 4, CRAWLER = 5, SOLDIER = 6, SPIDERLING = 7, N = 8;
        static final int[] SIZE = {48, 48, 84, 54, 60, 44, 48, 40}; }
    private static final class IK { static final int RADIO = 0, FUEL = 1, SURVIVOR = 2, GENERATOR = 3, DRIVE = 4, TRANSMITTER = 5, NODE = 6, SAMPLE = 7, EXIT = 8; }
    private static final class PK { static final int CASH = 0, AMMO = 1, HEALTH = 2, GRENADE = 3, MAGNET = 4; }

    private final BufferedImage[][] ground = new BufferedImage[Tile.GROUND_COUNT][];
    private final Color[] groundAvg = new Color[Tile.GROUND_COUNT];
    private BufferedImage[] legs = new BufferedImage[8], survivor = new BufferedImage[4];
    private BufferedImage torso, torsoFlash;
    private final BufferedImage[][][] zf = new BufferedImage[Z.N][3][8], zff = new BufferedImage[Z.N][3][8];
    private final BufferedImage[] canopy = new BufferedImage[6];
    private final BufferedImage[] itemImg = new BufferedImage[9], pickImg = new BufferedImage[5];
    private BufferedImage vignette, redVig;

    static final Color[] ZSKIN = {new Color(120, 148, 100), new Color(146, 150, 118), new Color(108, 128, 112), new Color(156, 138, 118)};
    static final Color[] ZSHIRT = {new Color(120, 40, 40), new Color(50, 70, 110), new Color(92, 92, 92), new Color(150, 140, 100),
            new Color(60, 90, 60), new Color(130, 100, 60), new Color(170, 170, 165), new Color(110, 60, 110)};
    static final Color[] ZPANTS = {new Color(40, 45, 60), new Color(70, 60, 45), new Color(50, 50, 50), new Color(80, 70, 90)};

    public Assets() {
        for (int id = 0; id < Tile.GROUND_COUNT; id++) {
            ground[id] = new BufferedImage[4];
            for (int v = 0; v < 4; v++) {
                BufferedImage im = Util.img(32, 32);
                drawGround(im, id, v, new Random(id * 1000 + v * 31 + 7));
                ground[id][v] = im;
            }
            groundAvg[id] = avg(ground[id][0]);
        }
        buildPlayer();
        for (int t = 0; t < Z.N; t++) for (int v = 0; v < 3; v++) {
            Random pr = new Random(t * 100 + v * 7 + 3);
            Color skin = ZSKIN[pr.nextInt(ZSKIN.length)], shirt = ZSHIRT[pr.nextInt(ZSHIRT.length)], pants = ZPANTS[pr.nextInt(ZPANTS.length)];
            if (t == Z.SOLDIER) { shirt = new Color(80, 88, 58); pants = new Color(62, 68, 46); }
            if (t == Z.RUNNER) skin = Util.shade(skin, 0.9);
            long seed = t * 1000L + v;
            for (int f = 0; f < 8; f++) {
                int S = Z.SIZE[t];
                BufferedImage im = Util.img(S, S);
                Graphics2D g = Util.g(im); g.translate(S / 2, S / 2);
                drawZombie(g, t, f / 8.0 * Math.PI * 2, skin, shirt, pants, new Random(seed));
                g.dispose();
                zf[t][v][f] = im; zff[t][v][f] = Util.flash(im);
            }
        }
        for (int f = 0; f < 4; f++) {
            BufferedImage im = Util.img(48, 48); Graphics2D g = Util.g(im); g.translate(24, 24);
            drawSurvivor(g, f / 4.0 * Math.PI * 2); g.dispose(); survivor[f] = im;
        }
        for (int k = 0; k < 3; k++) for (int v = 0; v < 2; v++) canopy[k * 2 + v] = makeCanopy(k, v);
        for (int k = 0; k < 9; k++) itemImg[k] = makeItem(k);
        for (int k = 0; k < 5; k++) pickImg[k] = makePickup(k);
        vignette = makeVignette(new Color(0, 0, 0), 190);
        redVig = makeVignette(new Color(160, 0, 0), 210);
    }

    private static Color avg(BufferedImage im) {
        long r = 0, g = 0, b = 0; int n = 0;
        for (int y = 0; y < im.getHeight(); y += 2) for (int x = 0; x < im.getWidth(); x += 2) {
            int c = im.getRGB(x, y); r += (c >> 16) & 255; g += (c >> 8) & 255; b += c & 255; n++;
        }
        return new Color((int) (r / n), (int) (g / n), (int) (b / n));
    }

    private static BufferedImage makeVignette(Color c, int a) {
        BufferedImage im = Util.img(Const.WIDTH, Const.HEIGHT);
        Graphics2D g = Util.g(im);
        float r = (float) Math.hypot(Const.WIDTH / 2.0, Const.HEIGHT / 2.0);
        g.setPaint(new RadialGradientPaint(Const.WIDTH / 2f, Const.HEIGHT / 2f, r, new float[]{0f, 0.55f, 1f},
                new Color[]{Util.alpha(c, 0), Util.alpha(c, 0), Util.alpha(c, a)}));
        g.fillRect(0, 0, Const.WIDTH, Const.HEIGHT);
        g.dispose();
        return im;
    }

    // ---------------------------------------------------------------- tiles
    private void drawGround(BufferedImage im, int id, int v, Random r) {
        Graphics2D g;
        switch (id) {
            case Tile.GRASS:
                Util.noise(im, new Color(56, 86, 42), 9, r); g = Util.g(im);
                for (int i = 0; i < 3; i++) { g.setColor(new Color(100, 104, 52, 55)); Util.oval(g, r.nextInt(32), r.nextInt(32), 4 + r.nextInt(6), 3 + r.nextInt(4)); }
                for (int i = 0; i < 26; i++) {
                    int x = r.nextInt(32), y = r.nextInt(32);
                    g.setColor(r.nextBoolean() ? new Color(80, 122, 56) : new Color(38, 64, 30)); g.drawLine(x, y, x + r.nextInt(3) - 1, y - 2 - r.nextInt(3));
                }
                if (r.nextInt(4) == 0) { g.setColor(new Color(170, 160, 90)); g.fillRect(r.nextInt(30), r.nextInt(30), 2, 2); }
                g.dispose(); break;
            case Tile.DIRT:
                Util.noise(im, new Color(104, 84, 58), 12, r); g = Util.g(im);
                for (int i = 0; i < 6; i++) { g.setColor(new Color(80 + r.nextInt(40), 70 + r.nextInt(30), 56)); Util.oval(g, r.nextInt(32), r.nextInt(32), 1 + r.nextInt(2), 1 + r.nextInt(2)); }
                g.setColor(new Color(70, 56, 40, 70)); Util.oval(g, r.nextInt(32), r.nextInt(32), 6, 4);
                g.dispose(); break;
            case Tile.ROAD: case Tile.LINE_H: case Tile.LINE_V:
                Util.noise(im, new Color(52, 53, 56), 6, r); g = Util.g(im);
                if (r.nextInt(3) == 0) { g.setColor(new Color(28, 28, 30, 90)); Util.oval(g, r.nextInt(32), r.nextInt(32), 6 + r.nextInt(5), 4 + r.nextInt(4)); }
                for (int i = 0; i < 8; i++) { g.setColor(new Color(70, 70, 72)); g.fillRect(r.nextInt(32), r.nextInt(32), 1, 1); }
                g.setColor(new Color(205, 175, 50, 210));
                if (id == Tile.LINE_H && v % 2 == 0) g.fillRect(4, 15, 22, 3);
                if (id == Tile.LINE_V && v % 2 == 0) g.fillRect(15, 4, 3, 22);
                g.dispose(); break;
            case Tile.WALK:
                Util.noise(im, new Color(128, 126, 120), 7, r); g = Util.g(im);
                g.setColor(new Color(98, 96, 92)); g.drawLine(0, 0, 31, 0); g.drawLine(0, 16, 31, 16); g.drawLine(0, 0, 0, 31); g.drawLine(16, 0, 16, 31);
                if (r.nextInt(3) == 0) { g.setColor(new Color(90, 88, 84)); g.drawLine(r.nextInt(16), r.nextInt(16), 8 + r.nextInt(16), 8 + r.nextInt(16)); }
                g.dispose(); break;
            case Tile.WOOD:
                g = Util.g(im);
                for (int row = 0; row < 4; row++) {
                    Color c = new Color(112 + r.nextInt(24), 76 + r.nextInt(14), 46 + r.nextInt(10));
                    g.setColor(c); g.fillRect(0, row * 8, 32, 8);
                    for (int k = 0; k < 10; k++) { g.setColor(Util.shade(c, 0.85 + r.nextFloat() * 0.3)); g.fillRect(r.nextInt(32), row * 8 + 1 + r.nextInt(6), 4 + r.nextInt(6), 1); }
                    g.setColor(new Color(60, 40, 24)); g.drawLine(0, row * 8 + 7, 31, row * 8 + 7);
                    int seam = (row * 13 + v * 7) % 32; g.drawLine(seam, row * 8, seam, row * 8 + 7);
                }
                g.dispose(); break;
            case Tile.CARPET:
                Util.noise(im, new Color(92, 40, 46), 6, r); g = Util.g(im);
                g.setColor(new Color(130, 100, 60, 90)); for (int k = 4; k < 32; k += 8) for (int j = 4; j < 32; j += 8) g.fillRect(k, j, 2, 2);
                g.dispose(); break;
            case Tile.WTILE:
                Util.noise(im, new Color(196, 202, 202), 4, r); g = Util.g(im);
                g.setColor(new Color(150, 156, 156)); g.drawLine(0, 0, 31, 0); g.drawLine(0, 16, 31, 16); g.drawLine(0, 0, 0, 31); g.drawLine(16, 0, 16, 31);
                if (r.nextInt(3) == 0) { g.setColor(new Color(150, 140, 110, 70)); Util.oval(g, r.nextInt(32), r.nextInt(32), 5, 4); }
                g.dispose(); break;
            case Tile.METAL:
                Util.noise(im, new Color(80, 88, 96), 5, r); g = Util.g(im);
                g.setColor(new Color(100, 108, 118)); for (int k = 0; k < 32; k += 6) for (int j = (k / 6) % 2 * 3; j < 32; j += 6) g.drawLine(k, j, k + 2, j + 2);
                g.setColor(new Color(50, 56, 62)); g.drawRect(0, 0, 31, 31);
                g.setColor(new Color(130, 138, 146)); g.fillRect(2, 2, 2, 2); g.fillRect(28, 2, 2, 2); g.fillRect(2, 28, 2, 2); g.fillRect(28, 28, 2, 2);
                g.dispose(); break;
            case Tile.CONC:
                Util.noise(im, new Color(112, 110, 104), 9, r); g = Util.g(im);
                if (r.nextInt(2) == 0) { g.setColor(new Color(80, 78, 74)); int x = r.nextInt(32), y = r.nextInt(32); g.drawLine(x, y, x + r.nextInt(14) - 7, y + r.nextInt(14) - 7); }
                g.setColor(new Color(0, 0, 0, 30)); Util.oval(g, r.nextInt(32), r.nextInt(32), 7, 5);
                g.dispose(); break;
            case Tile.SEWER:
                g = Util.g(im);
                for (int row = 0; row < 4; row++) for (int k = -1; k < 3; k++) {
                    int bx = k * 16 + (row % 2) * 8, by = row * 8;
                    g.setColor(new Color(66 + r.nextInt(14), 60 + r.nextInt(10), 48 + r.nextInt(8))); g.fillRect(bx, by, 15, 7);
                }
                g.setColor(new Color(44, 40, 34)); for (int row = 0; row < 4; row++) g.drawLine(0, row * 8 + 7, 31, row * 8 + 7);
                if (r.nextInt(2) == 0) { g.setColor(new Color(60, 100, 50, 110)); Util.oval(g, r.nextInt(32), r.nextInt(32), 4, 3); }
                g.dispose(); break;
            case Tile.WATER:
                Util.noise(im, new Color(30, 62, 56), 3, new Random(77)); g = Util.g(im);
                g.setColor(new Color(70, 120, 105, 120)); g.setStroke(new BasicStroke(1.2f));
                for (int k = 0; k < 4; k++) {
                    double ph = v * Math.PI / 2 + k * 1.7;
                    int yy = (k * 8 + 4);
                    Path2D p = new Path2D.Double(); p.moveTo(0, yy + Math.sin(ph) * 2);
                    for (int x = 0; x <= 32; x += 4) p.lineTo(x, yy + Math.sin(ph + x * 0.4) * 2);
                    g.draw(p);
                }
                g.setColor(new Color(110, 100, 60, 120)); Util.oval(g, (v * 8 + 5) % 32, 20, 2, 1.5);
                g.dispose(); break;
            case Tile.ASH: case Tile.FIRE:
                Util.noise(im, new Color(42, 36, 33), 8, new Random(id == Tile.FIRE ? 55 : r.nextInt())); g = Util.g(im);
                for (int i = 0; i < 4; i++) { g.setColor(new Color(70, 64, 60, 90)); Util.oval(g, r.nextInt(32), r.nextInt(32), 4, 3); }
                for (int i = 0; i < 3; i++) { g.setColor(new Color(255, 110, 30, 150)); g.fillRect(r.nextInt(32), r.nextInt(32), 1, 1); }
                if (id == Tile.FIRE) {
                    Random fr = new Random(900 + v);
                    for (int k = 0; k < 4; k++) {
                        float fx = 6 + fr.nextInt(20), fy = 10 + fr.nextInt(16), fh = 9 + fr.nextInt(8);
                        g.setPaint(new RadialGradientPaint(fx, fy, fh, new float[]{0f, 0.45f, 1f},
                                new Color[]{new Color(255, 240, 150, 240), new Color(255, 130, 30, 200), new Color(200, 30, 0, 0)}));
                        g.fill(new Ellipse2D.Float(fx - fh * 0.6f, fy - fh * 1.2f, fh * 1.2f, fh * 1.6f));
                    }
                }
                g.dispose(); break;
            case Tile.TOXIC:
                Util.noise(im, new Color(80, 88, 96), 5, new Random(66)); g = Util.g(im);
                g.setPaint(new RadialGradientPaint(16, 16, 17, new float[]{0, 0.8f, 1}, new Color[]{new Color(120, 255, 90, 230), new Color(60, 190, 50, 210), new Color(40, 120, 30, 0)}));
                g.fillOval(1, 2, 30, 28);
                Random br = new Random(300 + v);
                for (int k = 0; k < 4; k++) { g.setColor(new Color(200, 255, 170, 200)); Util.ring(g, 6 + br.nextInt(20), 6 + br.nextInt(20), 1 + v % 3, 1 + v % 3); }
                g.dispose(); break;
            case Tile.RUBBLE:
                Util.noise(im, new Color(92, 88, 82), 10, r); g = Util.g(im);
                for (int i = 0; i < 7; i++) {
                    int x = r.nextInt(30), y = r.nextInt(30), s = 2 + r.nextInt(5);
                    g.setColor(new Color(0, 0, 0, 70)); g.fillRect(x + 1, y + 1, s, s);
                    g.setColor(new Color(120 + r.nextInt(30), 116 + r.nextInt(25), 108 + r.nextInt(20))); g.fillRect(x, y, s, s);
                }
                g.dispose(); break;
            case Tile.COURT:
                Util.noise(im, new Color(56, 96, 70), 4, r); g = Util.g(im);
                if (r.nextInt(3) == 0) { g.setColor(new Color(40, 70, 50, 90)); Util.oval(g, r.nextInt(32), r.nextInt(32), 6, 4); }
                g.dispose(); break;
            case Tile.MARBLE:
                Util.noise(im, new Color(196, 190, 180), 3, r); g = Util.g(im);
                g.setColor(new Color(160, 154, 146)); g.drawLine(0, 0, 31, 0); g.drawLine(0, 0, 0, 31);
                g.setColor(new Color(150, 146, 140, 90)); g.setStroke(new BasicStroke(1f));
                for (int k = 0; k < 2; k++) { int x = r.nextInt(32), y = r.nextInt(32); g.drawLine(x, y, x + r.nextInt(16) - 8, y + r.nextInt(16) - 8); }
                g.setColor(new Color(255, 255, 255, 50)); g.fillRect(2, 2, 12, 2);
                g.dispose(); break;
            case Tile.SOIL:
                Util.noise(im, new Color(52, 46, 38), 10, r); g = Util.g(im);
                for (int i = 0; i < 14; i++) { int x = r.nextInt(32), y = r.nextInt(32); g.setColor(r.nextBoolean() ? new Color(70, 72, 44) : new Color(60, 54, 36)); g.drawLine(x, y, x + r.nextInt(3) - 1, y - 2 - r.nextInt(2)); }
                if (r.nextInt(3) == 0) { g.setColor(new Color(34, 28, 22, 120)); Util.oval(g, r.nextInt(32), r.nextInt(32), 5, 3); }
                g.dispose(); break;
            case Tile.GRAVEL:
                Util.noise(im, new Color(108, 102, 94), 12, r); g = Util.g(im);
                for (int i = 0; i < 26; i++) { g.setColor(new Color(130 + r.nextInt(40), 124 + r.nextInt(34), 112 + r.nextInt(30))); g.fillRect(r.nextInt(31), r.nextInt(31), 2, 2); }
                g.dispose(); break;
            case Tile.CLASSROOM:
                Util.noise(im, new Color(140, 56, 48), 5, r); g = Util.g(im);
                g.setColor(new Color(110, 40, 34)); g.drawLine(0, 0, 31, 0); g.drawLine(0, 0, 0, 31);
                if (r.nextInt(3) == 0) { g.setColor(new Color(90, 30, 24, 120)); Util.oval(g, r.nextInt(32), r.nextInt(32), 6, 4); }
                g.dispose(); break;
            case Tile.STONE:
                Util.noise(im, new Color(96, 92, 86), 6, r); g = Util.g(im);
                g.setColor(new Color(64, 60, 56));
                g.drawLine(0, 0, 31, 0); g.drawLine(0, 15, 31, 15); g.drawLine((v * 9) % 32, 0, (v * 9) % 32, 15); g.drawLine((v * 9 + 16) % 32, 16, (v * 9 + 16) % 32, 31);
                if (r.nextInt(2) == 0) { g.setColor(new Color(70, 90, 60, 80)); Util.oval(g, r.nextInt(32), r.nextInt(32), 4, 3); }
                g.dispose(); break;
            default:
                Util.noise(im, new Color(80, 80, 80), 8, r);
        }
    }

    // ---------------------------------------------------------------- body parts
    private static void leg(Graphics2D g, double hx, double hy, double fx, double fy, float w, Color pants, Color boots) {
        g.setStroke(Util.st(w)); g.setColor(pants); Util.line(g, hx, hy, fx, fy);
        g.setColor(boots); Util.oval(g, fx + (fx >= hx ? 2 : -1), fy, w * 0.75, w * 0.55);
    }
    private static void limb(Graphics2D g, double x1, double y1, double x2, double y2, Color sleeve, Color skin, float w) {
        double mx = x1 + (x2 - x1) * 0.45, my = y1 + (y2 - y1) * 0.45;
        g.setStroke(Util.st(w + 1)); g.setColor(sleeve); Util.line(g, x1, y1, mx, my);
        g.setStroke(Util.st(w)); g.setColor(skin); Util.line(g, mx, my, x2, y2);
        g.setColor(Util.shade(skin, 0.8)); Util.oval(g, x2, y2, w * 0.58, w * 0.58);
    }
    private static void torsoShape(Graphics2D g, double cx, double rx, double ry, Color shirt, Random r, int blood) {
        g.setPaint(new GradientPaint((float) -rx, (float) -ry, Util.shade(shirt, 1.2), (float) rx, (float) ry, Util.shade(shirt, 0.68)));
        Util.oval(g, cx, 0, rx, ry);
        for (int i = 0; i < 3; i++) {
            double a = r.nextDouble() * Math.PI * 2, ex = cx + Math.cos(a) * rx * 0.85, ey = Math.sin(a) * ry * 0.85;
            g.setColor(Util.shade(shirt, 0.45));
            Path2D p = new Path2D.Double(); p.moveTo(ex, ey); p.lineTo(ex + r.nextGaussian() * 3, ey + r.nextGaussian() * 3); p.lineTo(ex + r.nextGaussian() * 3, ey + r.nextGaussian() * 3); p.closePath();
            g.fill(p);
        }
        for (int i = 0; i < blood; i++) {
            g.setColor(new Color(110, 12, 12, 200));
            Util.oval(g, cx + (r.nextDouble() - 0.5) * rx, (r.nextDouble() - 0.5) * ry * 1.2, 1.5 + r.nextDouble() * 2.5, 1.5 + r.nextDouble() * 2.5);
        }
        g.setColor(Util.shade(shirt, 0.45)); g.setStroke(new BasicStroke(1.2f)); Util.ring(g, cx, 0, rx, ry);
    }
    private static void zHead(Graphics2D g, double x, double y, double rr, Color skin, Random r, boolean redEyes, boolean helmet) {
        g.setColor(skin); Util.oval(g, x, y, rr, rr);
        g.setColor(Util.shade(skin, 0.72)); g.fill(new Arc2D.Double(x - rr, y - rr, rr * 2, rr * 2, 100, 160, Arc2D.CHORD));
        g.setColor(new Color(100, 20, 20, 210)); Util.oval(g, x - rr * 0.3 + r.nextDouble() * rr * 0.4, y + (r.nextDouble() - 0.5) * rr, rr * 0.28, rr * 0.22);
        Color e = redEyes ? new Color(255, 50, 30) : new Color(40, 10, 10);
        g.setColor(e); Util.oval(g, x + rr * 0.55, y - rr * 0.38, rr * 0.18, rr * 0.18); Util.oval(g, x + rr * 0.55, y + rr * 0.38, rr * 0.18, rr * 0.18);
        if (helmet) {
            g.setColor(new Color(72, 82, 52)); Util.oval(g, x - 1, y, rr * 1.12, rr * 1.12);
            g.setColor(new Color(52, 60, 38)); g.setStroke(new BasicStroke(1.3f)); Util.ring(g, x - 1, y, rr * 1.12, rr * 1.12);
            g.setColor(new Color(96, 106, 70)); Util.oval(g, x - 3, y - 2, rr * 0.4, rr * 0.3);
        } else if (r.nextBoolean()) {
            g.setColor(new Color(50, 40, 30, 210)); g.fill(new Arc2D.Double(x - rr, y - rr, rr * 2, rr * 2, 120, 120, Arc2D.CHORD));
        }
        g.setColor(Util.shade(skin, 0.5)); g.setStroke(new BasicStroke(1f)); Util.ring(g, x, y, rr, rr);
    }

    private void buildPlayer() {
        Color pants = new Color(38, 42, 54), boots = new Color(24, 22, 20);
        for (int f = 0; f < 8; f++) {
            BufferedImage im = Util.img(48, 48); Graphics2D g = Util.g(im); g.translate(24, 24);
            double s = Math.sin(f / 8.0 * Math.PI * 2);
            leg(g, 0, -5.5, s * 9, -6, 6.5f, pants, boots);
            leg(g, 0, 5.5, -s * 9, 6, 6.5f, pants, boots);
            g.dispose(); legs[f] = im;
        }
        torso = Util.img(60, 60);
        Graphics2D g = Util.g(torso); g.translate(30, 30);
        Color skin = new Color(198, 152, 118);
        g.setColor(new Color(72, 66, 48)); g.fill(new RoundRectangle2D.Double(-18, -9, 10, 18, 5, 5));
        g.setColor(new Color(46, 42, 30)); g.setStroke(new BasicStroke(1.2f)); g.draw(new RoundRectangle2D.Double(-18, -9, 10, 18, 5, 5));
        g.setColor(new Color(150, 30, 30)); g.fillRect(-15, -2, 4, 4);
        g.setPaint(new GradientPaint(-6, -14, new Color(50, 86, 146), 6, 14, new Color(24, 44, 86)));
        Util.oval(g, 0, 0, 9.5, 14);
        g.setColor(new Color(14, 24, 48)); g.setStroke(new BasicStroke(1.4f)); Util.ring(g, 0, 0, 9.5, 14);
        g.setColor(new Color(230, 220, 90)); g.setStroke(new BasicStroke(2f)); Util.line(g, -3, -12.5, -3, 12.5);
        Color sleeve = new Color(36, 64, 112);
        g.setStroke(Util.st(6)); g.setColor(sleeve); Util.line(g, 1, -11, 9, -6); Util.line(g, 1, 11, 7, 6);
        g.setStroke(Util.st(4.5f)); g.setColor(skin); Util.line(g, 9, -6, 13, -3); Util.line(g, 7, 6, 10, 3);
        Util.oval(g, 13, -2.5, 3, 3); Util.oval(g, 10.5, 3, 3, 3);
        g.setColor(skin); Util.oval(g, 1, 0, 7.5, 7.5);
        g.setColor(new Color(34, 24, 18)); g.fill(new Arc2D.Double(-6.5, -7.5, 15, 15, 80, 200, Arc2D.CHORD));
        g.setColor(Util.shade(skin, 0.7)); g.setStroke(new BasicStroke(1.1f)); Util.ring(g, 1, 0, 7.5, 7.5);
        g.dispose();
        torsoFlash = Util.flash(torso);
    }

    private void drawZombie(Graphics2D g, int type, double ph, Color skin, Color shirt, Color pants, Random r) {
        double s = Math.sin(ph), c = Math.cos(ph);
        Color boots = new Color(30, 26, 24);
        switch (type) {
            case Z.WALKER: case Z.SOLDIER: {
                leg(g, 0, -5, s * 7, -5.5, 6f, pants, boots);
                leg(g, 0, 5, -s * 5 - 1, 5.5, 6f, pants, boots);
                limb(g, 0, -10, 15 + s * 2, -8 + c * 1.5, shirt, skin, 4.5f);
                limb(g, 0, 10, 14 - s * 2, 8 - c * 1.5, shirt, skin, 4.5f);
                torsoShape(g, 0, 8.5, 13, shirt, r, type == Z.SOLDIER ? 2 : 3);
                if (type == Z.SOLDIER) { g.setColor(new Color(50, 56, 36)); g.fillRect(-12, -2, 6, 4); g.setColor(new Color(110, 116, 80)); Util.oval(g, -3, -6, 3, 2); Util.oval(g, 1, 5, 3, 2); }
                zHead(g, 3, 0, 7, skin, r, false, type == Z.SOLDIER);
                break;
            }
            case Z.RUNNER: {
                leg(g, 0, -4.5, s * 11, -5, 5.5f, pants, boots);
                leg(g, 0, 4.5, -s * 11, 5, 5.5f, pants, boots);
                limb(g, 0, -9, 4 + s * 9, -13, shirt, skin, 4f);
                limb(g, 0, 9, 4 - s * 9, 13, shirt, skin, 4f);
                torsoShape(g, 1, 7.5, 12, shirt, r, 4);
                zHead(g, 5, 0, 6.5, skin, r, true, false);
                break;
            }
            case Z.BRUTE: {
                leg(g, -2, -10, s * 9 - 2, -12, 11f, pants, boots);
                leg(g, -2, 10, -s * 9 - 2, 12, 11f, pants, boots);
                limb(g, 0, -18, 26 + s * 3, -16 + c * 2, skin, skin, 10f);
                limb(g, 0, 18, 26 - s * 3, 16 - c * 2, skin, skin, 10f);
                g.setColor(Util.shade(skin, 0.75)); Util.oval(g, 28 + s * 3, -16, 6, 6); Util.oval(g, 28 - s * 3, 16, 6, 6);
                g.setPaint(new GradientPaint(-15, -22, Util.shade(skin, 1.1), 15, 22, Util.shade(skin, 0.6))); Util.oval(g, 0, 0, 15, 23);
                g.setColor(Util.shade(skin, 0.55)); g.setStroke(new BasicStroke(1.4f));
                Util.line(g, -4, -14, 6, -6); Util.line(g, -4, 14, 6, 6); Util.ring(g, 0, 0, 15, 23);
                g.setColor(new Color(120, 20, 20, 200)); Util.oval(g, 3, -8, 3, 2); Util.oval(g, -6, 9, 4, 2);
                g.setColor(new Color(90, 90, 96)); g.setStroke(new BasicStroke(2.5f)); Util.line(g, -13, -10, 10, 18);
                g.setColor(Util.shade(skin, 0.8)); for (int k = -3; k <= 3; k++) Util.oval(g, -11, k * 5, 2.4, 2);
                zHead(g, 10, 0, 8.5, Util.shade(skin, 0.95), r, true, false);
                break;
            }
            case Z.SPITTER: {
                leg(g, 0, -5, s * 6, -5.5, 6f, pants, boots);
                leg(g, 0, 5, -s * 6, 5.5, 6f, pants, boots);
                limb(g, 0, -10, 6 + s * 2, -14, shirt, skin, 4f);
                limb(g, 0, 10, 6 - s * 2, 14, shirt, skin, 4f);
                torsoShape(g, 0, 8.5, 12.5, shirt, r, 2);
                double sw = 1 + 0.08 * Math.sin(ph * 2);
                g.setPaint(new RadialGradientPaint(7, 0, (float) (11 * sw), new float[]{0, 1}, new Color[]{new Color(210, 230, 90), new Color(120, 150, 40)}));
                Util.oval(g, 7, 0, 8 * sw, 9.5 * sw);
                g.setColor(new Color(90, 110, 30)); g.setStroke(new BasicStroke(1f));
                Util.line(g, 2, -5, 11, -1); Util.line(g, 2, 5, 11, 2); Util.ring(g, 7, 0, 8 * sw, 9.5 * sw);
                zHead(g, 14, 0, 5.5, skin, r, false, false);
                g.setColor(new Color(160, 230, 60, 200)); Util.oval(g, 20, 1, 2, 1.5);
                break;
            }
            case Z.EXPLODER: {
                leg(g, 0, -7, s * 5, -8, 7f, pants, boots);
                leg(g, 0, 7, -s * 5, 8, 7f, pants, boots);
                limb(g, 0, -13, 9 + s * 2, -15, skin, skin, 4f);
                limb(g, 0, 13, 9 - s * 2, 15, skin, skin, 4f);
                Color body = new Color(172, 140, 96);
                double sw = 1 + 0.05 * Math.sin(ph * 2);
                g.setPaint(new RadialGradientPaint(-3, -3, 20, new float[]{0, 1}, new Color[]{Util.shade(body, 1.2), Util.shade(body, 0.65)}));
                Util.oval(g, 0, 0, 14 * sw, 16 * sw);
                for (int k = 0; k < 9; k++) {
                    double a = r.nextDouble() * Math.PI * 2, d = r.nextDouble() * 11;
                    double pr = (2.5 + r.nextDouble() * 2.5) * (1 + 0.25 * Math.sin(ph * 2 + k));
                    double px = Math.cos(a) * d, py = Math.sin(a) * d * 1.1;
                    g.setPaint(new RadialGradientPaint((float) px, (float) py, (float) pr, new float[]{0, 1}, new Color[]{new Color(255, 230, 110), new Color(220, 130, 30)}));
                    Util.oval(g, px, py, pr, pr);
                }
                g.setColor(Util.shade(body, 0.5)); g.setStroke(new BasicStroke(1.2f)); Util.ring(g, 0, 0, 14 * sw, 16 * sw);
                zHead(g, 13, 0, 5, skin, r, false, false);
                break;
            }
            case Z.SPIDERLING: {
                for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 4; i++) {
                    double phi = ph * 1.5 + i * 1.6 + (side > 0 ? Math.PI : 0);
                    double bx = 4 - i * 4, kx = bx + 4 + Math.sin(phi) * 3, ky = side * 11, fx = bx + 7 + Math.sin(phi + 0.7) * 4 - i * 3, fy = side * 16;
                    g.setColor(new Color(50, 24, 54)); g.setStroke(Util.st(2.2f)); Util.line(g, bx, side * 3, kx, ky); Util.line(g, kx, ky, fx, fy);
                }
                g.setPaint(new RadialGradientPaint(-6, -2, 10, new float[]{0, 1}, new Color[]{new Color(150, 90, 160), new Color(60, 28, 70)}));
                Util.oval(g, -6, 0, 8, 7);
                g.setColor(new Color(170, 240, 90)); Util.oval(g, -7, -2, 1.6, 1.6); Util.oval(g, -4, 2, 1.4, 1.4);
                g.setColor(new Color(70, 36, 78)); Util.oval(g, 4, 0, 5, 4.5);
                g.setColor(new Color(255, 40, 40)); Util.oval(g, 7, -1.6, 1.1, 1.1); Util.oval(g, 7, 1.6, 1.1, 1.1); Util.oval(g, 6, 0, 0.9, 0.9);
                break;
            }
            case Z.CRAWLER: {
                leg(g, -7, -4, -17 - s * 2, -8, 4.5f, pants, boots);
                leg(g, -7, 4, -17 + s * 2, 8, 4.5f, pants, boots);
                limb(g, 3, -5, 14 + s * 5, -11, skin, skin, 3.5f);
                limb(g, 3, 5, 14 - s * 5, 11, skin, skin, 3.5f);
                g.setPaint(new GradientPaint(-10, -6, Util.shade(skin, 1.05), 10, 6, Util.shade(skin, 0.6))); Util.oval(g, -2, 0, 10, 6.5);
                g.setColor(Util.shade(skin, 0.55)); for (int k = -8; k <= 4; k += 3) Util.oval(g, k, 0, 1.3, 1.3);
                g.setColor(new Color(110, 15, 15, 200)); Util.oval(g, -4, 2, 3, 2);
                zHead(g, 9, 0, 5.5, skin, r, true, false);
                break;
            }
        }
    }

    private void drawSurvivor(Graphics2D g, double ph) {
        Color skin = new Color(206, 164, 128), shirt = new Color(190, 120, 60), pants = new Color(60, 70, 90);
        leg(g, 0, -5, 0, -5.5, 6f, pants, new Color(40, 30, 24));
        leg(g, 0, 5, 0, 5.5, 6f, pants, new Color(40, 30, 24));
        limb(g, 0, -10, 6 + Math.sin(ph) * 5, -20, shirt, skin, 4f);
        limb(g, 0, 10, 6, 11, shirt, skin, 4f);
        torsoShape(g, 0, 8.5, 12.5, shirt, new Random(4), 0);
        g.setColor(skin); Util.oval(g, 2, 0, 7, 7);
        g.setColor(new Color(80, 50, 30)); g.fill(new Arc2D.Double(-5, -7, 14, 14, 70, 220, Arc2D.CHORD));
    }

    private BufferedImage makeCanopy(int kind, int v) {
        BufferedImage im = Util.img(80, 80); Graphics2D g = Util.g(im); g.translate(40, 40);
        Random r = new Random(kind * 10 + v);
        if (kind == 2) {
            g.setColor(new Color(34, 28, 24)); g.setStroke(Util.st(3));
            for (int k = 0; k < 7; k++) {
                double a = r.nextDouble() * 6.28, L = 18 + r.nextInt(14);
                Util.line(g, 0, 0, Math.cos(a) * L, Math.sin(a) * L);
                g.setStroke(Util.st(1.5f)); Util.line(g, Math.cos(a) * L * 0.6, Math.sin(a) * L * 0.6, Math.cos(a + 0.5) * L * 0.9, Math.sin(a + 0.5) * L * 0.9); g.setStroke(Util.st(3));
            }
            g.setColor(new Color(255, 120, 30, 200)); for (int k = 0; k < 4; k++) Util.oval(g, r.nextInt(30) - 15, r.nextInt(30) - 15, 1.5, 1.5);
        } else {
            Color a = kind == 0 ? new Color(46, 88, 40) : new Color(98, 88, 46), b = kind == 0 ? new Color(76, 124, 56) : new Color(130, 110, 56);
            g.setColor(new Color(0, 0, 0, 60)); Util.oval(g, 6, 8, 30, 26);
            for (int k = 0; k < 9; k++) {
                double cx = r.nextGaussian() * 9, cy = r.nextGaussian() * 9, rr = 11 + r.nextInt(8);
                g.setPaint(new RadialGradientPaint((float) (cx - 4), (float) (cy - 4), (float) rr * 1.4f, new float[]{0, 1}, new Color[]{b, a}));
                Util.oval(g, cx, cy, rr, rr);
            }
            for (int k = 0; k < 20; k++) { g.setColor(Util.alpha(Util.shade(b, 1.2), 140)); Util.oval(g, r.nextGaussian() * 14, r.nextGaussian() * 14, 1.6, 1.6); }
        }
        g.dispose();
        return im;
    }

    private BufferedImage makeItem(int k) {
        BufferedImage im = Util.img(40, 40); Graphics2D g = Util.g(im); g.translate(20, 20);
        switch (k) {
            case IK.RADIO:
                g.setColor(new Color(50, 54, 58)); g.fillRoundRect(-12, -7, 24, 15, 4, 4);
                g.setColor(new Color(30, 30, 32)); for (int i = 0; i < 4; i++) g.fillRect(-9, -4 + i * 3, 10, 1);
                g.setColor(new Color(200, 40, 40)); Util.oval(g, 7, -2, 2, 2);
                g.setColor(new Color(150, 150, 150)); g.setStroke(Util.st(1.5f)); Util.line(g, 9, -7, 15, -16);
                break;
            case IK.FUEL:
                g.setColor(new Color(190, 30, 30)); g.fillRoundRect(-9, -11, 18, 22, 5, 5);
                g.setColor(new Color(140, 20, 20)); g.setStroke(new BasicStroke(2f)); Util.line(g, -6, -7, 6, 7); Util.line(g, 6, -7, -6, 7);
                g.setColor(new Color(60, 60, 60)); g.fillRect(-4, -15, 8, 4);
                break;
            case IK.GENERATOR:
                g.setColor(new Color(210, 170, 30)); g.fillRoundRect(-14, -11, 28, 22, 4, 4);
                g.setColor(new Color(50, 46, 30)); for (int i = 0; i < 5; i++) g.fillRect(-10 + i * 5, -7, 3, 10);
                g.setColor(new Color(40, 40, 40)); Util.oval(g, 9, 6, 3, 3);
                break;
            case IK.DRIVE:
                g.setColor(new Color(26, 28, 32)); g.fillRoundRect(-9, -7, 18, 14, 3, 3);
                g.setColor(new Color(60, 200, 255)); g.fillRect(-6, 2, 12, 2);
                g.setColor(new Color(120, 120, 130)); g.fillRect(-4, -9, 8, 3);
                break;
            case IK.TRANSMITTER:
                g.setColor(new Color(70, 76, 66)); g.fillRect(-10, -4, 20, 14);
                g.setColor(new Color(160, 165, 170)); g.setStroke(Util.st(2)); g.draw(new Arc2D.Double(-12, -18, 24, 20, 200, 140, Arc2D.OPEN));
                Util.line(g, 0, -4, 0, -12);
                g.setColor(new Color(255, 60, 40)); Util.oval(g, 0, -13, 2.5, 2.5);
                break;
            case IK.SAMPLE:
                g.setColor(new Color(200, 230, 240, 180)); g.fillRoundRect(-4, -13, 8, 26, 6, 6);
                g.setColor(new Color(220, 20, 60)); g.fillRoundRect(-3, -3, 6, 15, 5, 5);
                g.setColor(new Color(120, 120, 130)); g.fillRect(-5, -15, 10, 4);
                break;
            default: break;
        }
        g.dispose();
        return im;
    }

    private BufferedImage makePickup(int k) {
        BufferedImage im = Util.img(24, 24); Graphics2D g = Util.g(im); g.translate(12, 12);
        switch (k) {
            case PK.CASH:
                for (int i = 2; i >= 0; i--) {
                    g.setColor(new Color(60, 140, 70)); g.fillRoundRect(-8 + i, -5 + i, 16, 9, 2, 2);
                    g.setColor(new Color(30, 90, 40)); g.drawRoundRect(-8 + i, -5 + i, 16, 9, 2, 2);
                }
                g.setColor(new Color(200, 240, 180)); g.setFont(new Font("SansSerif", Font.BOLD, 9)); g.drawString("$", -3, 5);
                break;
            case PK.AMMO:
                g.setColor(new Color(80, 86, 50)); g.fillRect(-8, -5, 16, 11);
                g.setColor(new Color(220, 190, 70)); for (int i = 0; i < 4; i++) g.fillRect(-6 + i * 4, -9, 2, 5);
                g.setColor(new Color(50, 54, 30)); g.drawRect(-8, -5, 16, 11);
                break;
            case PK.HEALTH:
                g.setColor(new Color(235, 235, 230)); g.fillRoundRect(-8, -7, 16, 14, 3, 3);
                g.setColor(new Color(210, 30, 30)); g.fillRect(-2, -5, 4, 10); g.fillRect(-5, -2, 10, 4);
                break;
            case PK.MAGNET:
                g.setColor(new Color(120, 200, 255, 90)); Util.oval(g, 0, 0, 11, 11);
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(210, 40, 40)); g.draw(new Arc2D.Double(-7, -8, 14, 14, 0, 180, Arc2D.OPEN));
                g.drawLine(-7, -1, -7, 5); g.drawLine(7, -1, 7, 5);
                g.setColor(new Color(220, 220, 225)); g.fillRect(-9, 4, 5, 4); g.fillRect(4, 4, 5, 4);
                break;
            case PK.GRENADE:
                g.setColor(new Color(60, 80, 46)); Util.oval(g, 0, 1, 6, 7);
                g.setColor(new Color(40, 54, 30)); g.drawLine(-5, 1, 5, 1);
                g.setColor(new Color(160, 160, 160)); g.fillRect(-2, -8, 4, 3); Util.ring(g, 4, -7, 2, 2);
                break;
        }
        g.dispose();
        return im;
    }

    // ------------------------------------------------------------------ public API
    public BufferedImage ground(int tile, int variant) { return ground[tile][variant & 3]; }
    public Color groundAverage(int tile) { return groundAvg[tile]; }
    public BufferedImage playerLegs(int frame) { return legs[frame & 7]; }
    public BufferedImage playerTorso(boolean flash) { return flash ? torsoFlash : torso; }
    public BufferedImage zombie(ZombieSprite s, int variant, int frame, boolean flash) { return (flash ? zff : zf)[s.ordinal()][variant % 3][frame & 7]; }
    public BufferedImage survivor(int frame) { return survivor[frame & 3]; }
    public BufferedImage canopy(int kind, int variant) { return canopy[kind * 2 + variant]; }
    public BufferedImage item(ItemSprite s) {
        switch (s) {
            case RADIO: return itemImg[IK.RADIO]; case FUEL: return itemImg[IK.FUEL]; case GENERATOR: return itemImg[IK.GENERATOR];
            case DRIVE: return itemImg[IK.DRIVE]; case TRANSMITTER: return itemImg[IK.TRANSMITTER]; default: return itemImg[IK.SAMPLE];
        }
    }
    public BufferedImage pickup(PickupSprite s) { return pickImg[s.ordinal()]; }
    public BufferedImage vignette() { return vignette; }
    public BufferedImage redVignette() { return redVig; }
}
