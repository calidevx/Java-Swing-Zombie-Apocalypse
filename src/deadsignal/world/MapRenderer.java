package deadsignal.world;

import deadsignal.core.Util;
import deadsignal.gfx.Assets;
import deadsignal.gfx.ZombieSprite;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Pre-renders a generated map into one big ground image (single responsibility: drawing tiles). */
final class MapRenderer {
    private MapRenderer() { }

    private static boolean isWallAt(GameMap m, int x, int y) { return Tile.isWall(m.getTile(x, y)); }

    static void render(GameMap m, Assets A) {
        m.image = new BufferedImage(m.w * 32, m.h * 32, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = m.image.createGraphics();
        Util.hq(g);
        Random r = new Random(1234 + m.w);
        for (int y = 0; y < m.h; y++) for (int x = 0; x < m.w; x++) {
            int i = y * m.w + x, id = m.tiles[i];
            int gid = Tile.isSolid(id) ? m.under[i] : id;
            if (Tile.isSolid(gid)) gid = m.theme.getGround();
            g.drawImage(A.ground(gid, ((x * 7 + y * 13) ^ (x * y)) & 3), x * 32, y * 32, null);
        }
        drawDecor(m, g);
        drawDecals(m, g, A, r);
        // shadows cast by solids
        for (int y = 0; y < m.h; y++) for (int x = 0; x < m.w; x++) {
            if (m.isSolid(x, y)) continue;
            int px = x * 32, py = y * 32;
            if (m.isSolid(x, y - 1)) { g.setPaint(new GradientPaint(px, py, new Color(0, 0, 0, 110), px, py + 9, new Color(0, 0, 0, 0))); g.fillRect(px, py, 32, 9); }
            if (m.isSolid(x - 1, y)) { g.setPaint(new GradientPaint(px, py, new Color(0, 0, 0, 90), px + 7, py, new Color(0, 0, 0, 0))); g.fillRect(px, py, 7, 32); }
        }
        // walls & props
        for (int y = 0; y < m.h; y++) for (int x = 0; x < m.w; x++) {
            int id = m.getTile(x, y);
            if (!Tile.isSolid(id)) continue;
            Random rr = new Random(x * 92821L + y * 17L);
            if (Tile.isWall(id)) drawWall(m, g, id, x, y, rr);
            else if (id == Tile.FOUNTAIN) drawFountain(m, g, x, y);
            else drawProp(g, id, x * 32, y * 32, rr, m.theme);
        }
        for (CarWreck c : m.cars) drawCar(g, c, m.theme);
        for (int[] l : m.lamps) {
            float px = l[0] * 32 + 16, py = l[1] * 32 + 16;
            g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, px + 3, py + 3, 5, 5);
            g.setColor(new Color(50, 52, 56)); Util.oval(g, px, py, 5, 5);
            g.setColor(new Color(255, 230, 160)); Util.oval(g, px, py, 2.5, 2.5);
        }
        for (Tree tr : m.trees) {
            g.setColor(new Color(0, 0, 0, 80)); Util.oval(g, tr.getX() + 4, tr.getY() + 5, 9, 7);
            g.setColor(tr.getKind() == 2 ? new Color(40, 30, 24) : new Color(84, 60, 38)); Util.oval(g, tr.getX(), tr.getY(), 7, 7);
        }
        for (int[] c : m.candles) drawCandles(g, c[0] * 32 + 16, c[1] * 32 + 16, new Random(c[0] * 31L + c[1]));
        drawGraffiti(m, g, r);
        m.decals = m.image.createGraphics(); Util.hq(m.decals);
        // minimap
        m.minimap = new BufferedImage(m.w * 2, m.h * 2, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < m.h; y++) for (int x = 0; x < m.w; x++) {
            int id = m.getTile(x, y);
            Color c;
            if (Tile.isWall(id)) c = new Color(150, 150, 150);
            else if (Tile.isSolid(id)) c = new Color(90, 90, 90);
            else c = Util.shade(A.groundAverage(id), 0.65);
            int rgb = (220 << 24) | (c.getRGB() & 0xFFFFFF);
            m.minimap.setRGB(x * 2, y * 2, rgb); m.minimap.setRGB(x * 2 + 1, y * 2, rgb); m.minimap.setRGB(x * 2, y * 2 + 1, rgb); m.minimap.setRGB(x * 2 + 1, y * 2 + 1, rgb);
        }
        g.dispose();
    }

    // ================================================================== decorations painted on the floor
    private static void drawDecor(GameMap m, Graphics2D g) {
        for (int[] d : m.decor) {
            int x0 = d[1] * 32, y0 = d[2] * 32, x1 = d[3] * 32 + 32, y1 = d[4] * 32 + 32;
            switch (d[0]) {
                case MapLayout.DECOR_COURT: {
                    g.setColor(new Color(150, 60, 40, 150)); g.fillRect(x0 + 8, y0 + (y1 - y0) / 2 - 56, 120, 112); g.fillRect(x1 - 128, y0 + (y1 - y0) / 2 - 56, 120, 112);
                    g.setColor(new Color(235, 235, 225, 200)); g.setStroke(new BasicStroke(3f));
                    g.drawRect(x0 + 6, y0 + 6, x1 - x0 - 12, y1 - y0 - 12);
                    int cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
                    Util.line(g, cx, y0 + 6, cx, y1 - 6); Util.ring(g, cx, cy, 52, 52);
                    g.drawRect(x0 + 8, cy - 56, 120, 112); g.drawRect(x1 - 128, cy - 56, 120, 112);
                    g.draw(new Arc2D.Double(x0 - 150, cy - 170, 340, 340, -70, 140, Arc2D.OPEN));
                    g.draw(new Arc2D.Double(x1 - 190, cy - 170, 340, 340, 110, 140, Arc2D.OPEN));
                    break;
                }
                case MapLayout.DECOR_PARKING: {
                    g.setColor(new Color(220, 220, 210, 150)); g.setStroke(new BasicStroke(2f));
                    for (int y = y0 + 16; y < y1; y += 96) Util.line(g, x0 + 8, y, x1 - 8, y);
                    for (int x = x0 + 48; x < x1; x += 128) Util.line(g, x, y0 + 8, x, y1 - 8);
                    break;
                }
                case MapLayout.DECOR_STAGE: {
                    g.setPaint(new GradientPaint(0, y0, new Color(120, 10, 20), 0, y0 + 40, new Color(70, 4, 10)));
                    g.fillRect(x0, y0, x1 - x0, 40);
                    g.setColor(new Color(40, 0, 6));
                    for (int x = x0; x < x1; x += 14) g.fillRect(x, y0, 3, 40);
                    g.setColor(new Color(200, 160, 60)); g.fillRect(x0, y0 + 38, x1 - x0, 3);
                    g.setColor(new Color(60, 36, 20)); g.fillRect(x0, y1 - 6, x1 - x0, 6);
                    g.setColor(new Color(255, 230, 150)); for (int x = x0 + 16; x < x1; x += 40) Util.oval(g, x, y1 - 3, 3, 2);
                    break;
                }
                case MapLayout.DECOR_RUNNER: {
                    g.setColor(new Color(120, 14, 24, 220)); g.fillRect(x0 + 4, y0, x1 - x0 - 8, y1 - y0);
                    g.setColor(new Color(200, 160, 60, 200)); g.setStroke(new BasicStroke(2f));
                    Util.line(g, x0 + 7, y0, x0 + 7, y1); Util.line(g, x1 - 7, y0, x1 - 7, y1);
                    if (x1 - x0 > y1 - y0) { Util.line(g, x0, y0 + 7, x1, y0 + 7); Util.line(g, x0, y1 - 7, x1, y1 - 7); }
                    break;
                }
                case MapLayout.DECOR_HELIPAD: {
                    float px = x0 + 16, py = y0 + 16;
                    g.setColor(new Color(80, 80, 78)); Util.oval(g, px, py, 70, 70);
                    g.setColor(new Color(220, 190, 60)); g.setStroke(new BasicStroke(4f)); Util.ring(g, px, py, 62, 62);
                    g.setFont(new Font("SansSerif", Font.BOLD, 64)); g.drawString("H", px - 22, py + 23);
                    break;
                }
                case MapLayout.DECOR_TRAIL: {
                    Random r = new Random(x0 * 7L + y0);
                    float y = y0 + 16;
                    for (int x = x0; x < x1; x += 3) {
                        y += r.nextFloat() * 2 - 1;
                        g.setColor(new Color(90 + r.nextInt(30), 6, 6, 120 + r.nextInt(60))); Util.oval(g, x, y, 3 + r.nextFloat() * 3, 2 + r.nextFloat() * 3);
                    }
                    for (int k = 0; k < 3; k++) handprint(g, x0 + r.nextInt(Math.max(1, x1 - x0)), y0 + 6 + r.nextInt(20), r.nextDouble() * 6, new Color(110, 8, 8, 190));
                    break;
                }
                case MapLayout.DECOR_ZEBRA: {
                    g.setColor(new Color(225, 225, 215, 170));
                    for (int x = x0 + 4; x < x1; x += 18) g.fillRect(x, y0 + 4, 9, y1 - y0 - 8);
                    break;
                }
                default: break;
            }
        }
    }

    private static boolean creepy(Theme t) { return t == Theme.HOSPITAL || t == Theme.CEMETERY || t == Theme.LAB || t == Theme.SCHOOL; }

    private static void drawDecals(GameMap m, Graphics2D g, Assets A, Random r) {
        int n = creepy(m.theme) ? 220 : 150;
        for (int k = 0; k < n; k++) {
            int x = 1 + r.nextInt(m.w - 2), y = 1 + r.nextInt(m.h - 2), id = m.getTile(x, y);
            if (Tile.isSolid(id) || Tile.isAnimated(id)) continue;
            float px = x * 32 + r.nextInt(32), py = y * 32 + r.nextInt(32);
            int kind = r.nextInt(12);
            if (kind < 4) Util.splat(g, px, py, 6 + r.nextInt(10), r, new Color(110, 10, 10));
            else if (kind < 6) {
                g.setColor(new Color(220, 215, 200, 170));
                AffineTransform at = g.getTransform(); g.translate(px, py); g.rotate(r.nextDouble() * 6);
                g.fillRect(-3, -2, 6, 4); g.setTransform(at);
            } else if (kind < 8) {
                g.setColor(new Color(0, 0, 0, 80)); g.setStroke(new BasicStroke(1f));
                Path2D p = new Path2D.Float(); p.moveTo(px, py);
                for (int s = 0; s < 4; s++) { px += r.nextInt(17) - 8; py += r.nextInt(17) - 8; p.lineTo(px, py); }
                g.draw(p);
            } else if (kind < 10 && creepy(m.theme)) {
                handprint(g, px, py, r.nextDouble() * 6.28, new Color(100 + r.nextInt(40), 6, 6, 170));
            } else if (id == Tile.ROAD) {
                g.setColor(new Color(40, 40, 42)); Util.oval(g, x * 32 + 16, y * 32 + 16, 10, 10);
                g.setColor(new Color(70, 70, 72)); g.setStroke(new BasicStroke(1.5f)); Util.ring(g, x * 32 + 16, y * 32 + 16, 10, 10);
            } else {
                g.setColor(new Color(0, 0, 0, 50)); Util.oval(g, px, py, 10 + r.nextInt(10), 6 + r.nextInt(6));
            }
        }
        int corpses = m.theme == Theme.HOSPITAL || m.theme == Theme.CEMETERY ? 28 : 18;
        for (int k = 0; k < corpses; k++) {
            int x = 2 + r.nextInt(m.w - 4), y = 2 + r.nextInt(m.h - 4);
            if (Tile.isSolid(m.getTile(x, y)) || Tile.isAnimated(m.getTile(x, y))) continue;
            float px = x * 32 + 16, py = y * 32 + 16;
            Util.splat(g, px, py, 14, r, new Color(95, 8, 8));
            BufferedImage im = Util.darken(A.zombie(r.nextInt(2) == 0 ? ZombieSprite.WALKER : ZombieSprite.RUNNER, r.nextInt(3), 0, false), 0.55f, 0.85f);
            AffineTransform at = g.getTransform(); g.translate(px, py); g.rotate(r.nextDouble() * 6.28); g.scale(1, 0.85);
            g.drawImage(im, -im.getWidth() / 2, -im.getHeight() / 2, null); g.setTransform(at);
            if (r.nextInt(3) == 0) {          // drag trail leading away from the body
                double a = r.nextDouble() * 6.28;
                for (int s = 0; s < 14; s++) { g.setColor(new Color(90, 6, 6, 140 - s * 8)); Util.oval(g, px + Math.cos(a) * s * 6, py + Math.sin(a) * s * 6, 4, 3); }
            }
        }
    }

    static void handprint(Graphics2D g, double x, double y, double angle, Color c) {
        AffineTransform at = g.getTransform();
        g.translate(x, y); g.rotate(angle);
        g.setColor(c);
        Util.oval(g, 0, 0, 4, 4.5);
        g.setStroke(Util.st(1.8f));
        for (int f = 0; f < 4; f++) Util.line(g, -3 + f * 2, -3, -4 + f * 2.6, -9 - (f == 1 || f == 2 ? 1.5 : 0));
        Util.line(g, 3.5, -1, 7, -4);
        g.setColor(Util.alpha(c, c.getAlpha() / 2)); Util.line(g, 0, 4, 0.5, 9);
        g.setTransform(at);
    }

    /** Tagalog messages scrawled in blood (or paint) across the floor. */
    private static void drawGraffiti(GameMap m, Graphics2D g, Random r) {
        String[] words = m.theme.getGraffiti();
        int placed = 0;
        for (int k = 0; k < 400 && placed < 9; k++) {
            int x = 3 + r.nextInt(m.w - 9), y = 3 + r.nextInt(m.h - 5);
            boolean ok = true;
            for (int ox = 0; ox < 5 && ok; ox++) if (m.isSolid(x + ox, y) || Tile.isAnimated(m.getTile(x + ox, y))) ok = false;
            if (!ok) continue;
            String word = words[r.nextInt(words.length)];
            Color c = m.theme == Theme.MALL || m.theme == Theme.MILITARY ? new Color(200, 40, 30, 190) : new Color(130, 8, 8, 210);
            AffineTransform at = g.getTransform();
            g.translate(x * 32 + 4, y * 32 + 24); g.rotate((r.nextDouble() - 0.5) * 0.3);
            g.setFont(new Font("SansSerif", Font.BOLD, 18 + r.nextInt(8)));
            int w = g.getFontMetrics().stringWidth(word);
            if (w > 150) g.scale(150.0 / w, 1);
            g.setColor(c); g.drawString(word, 0, 0);
            for (int d = 0; d < word.length(); d++) if (r.nextInt(3) == 0) { g.setColor(Util.alpha(c, 150)); g.fillRect(4 + d * 12, 0, 2, 4 + r.nextInt(9)); }
            g.setTransform(at);
            placed++;
        }
    }

    private static void drawCandles(Graphics2D g, float cx, float cy, Random r) {
        g.setPaint(new RadialGradientPaint(cx, cy, 22, new float[]{0, 1}, new Color[]{new Color(255, 180, 80, 60), new Color(255, 140, 40, 0)}));
        Util.oval(g, cx, cy, 22, 22);
        int n = 2 + r.nextInt(3);
        for (int k = 0; k < n; k++) {
            float x = cx + r.nextInt(17) - 8, y = cy + r.nextInt(13) - 6;
            g.setColor(new Color(230, 220, 200)); g.fillRoundRect((int) x - 2, (int) y - 1, 4, 6, 2, 2);
            g.setColor(new Color(255, 236, 170)); Util.oval(g, x, y - 2, 1.6, 2.2);
            g.setColor(new Color(255, 160, 60, 160)); Util.oval(g, x, y - 2, 3, 3.5);
        }
        if (r.nextBoolean()) { Color[] fl = {new Color(220, 220, 240), new Color(250, 210, 60), new Color(220, 60, 80)}; for (int k = 0; k < 5; k++) { g.setColor(fl[r.nextInt(3)]); Util.oval(g, cx + r.nextInt(16) - 8, cy + 7 + r.nextInt(4), 1.8, 1.8); } }
    }

    private static void drawFountain(GameMap m, Graphics2D g, int x, int y) {
        if (m.getTile(x - 1, y) == Tile.FOUNTAIN || m.getTile(x, y - 1) == Tile.FOUNTAIN) return;     // drawn by the top-left tile
        float cx = x * 32 + 32, cy = y * 32 + 32;
        g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, cx + 4, cy + 5, 31, 31);
        g.setColor(new Color(170, 166, 158)); Util.oval(g, cx, cy, 31, 31);
        g.setColor(new Color(40, 60, 60)); Util.oval(g, cx, cy, 26, 26);
        g.setPaint(new RadialGradientPaint(cx - 6, cy - 6, 26, new float[]{0, 1}, new Color[]{new Color(70, 110, 100), new Color(30, 50, 50)})); Util.oval(g, cx, cy, 25, 25);
        g.setColor(new Color(120, 20, 20, 120)); Util.oval(g, cx + 6, cy + 4, 9, 6);
        g.setColor(new Color(190, 186, 178)); Util.oval(g, cx, cy, 7, 7);
        g.setColor(new Color(140, 136, 128)); g.setStroke(new BasicStroke(1.5f)); Util.ring(g, cx, cy, 31, 31);
    }

    /** Repaints one tile after its prop was destroyed (exploding gas tank). */
    static void repaintTile(GameMap m, Assets A, int x, int y) {
        Graphics2D g = m.image.createGraphics();
        int gid = m.getTile(x, y);
        if (Tile.isSolid(gid)) gid = m.theme.getGround();
        g.drawImage(A.ground(gid, ((x * 7 + y * 13) ^ (x * y)) & 3), x * 32, y * 32, null);
        g.setPaint(new RadialGradientPaint(x * 32 + 16, y * 32 + 16, 26, new float[]{0, 1}, new Color[]{new Color(10, 8, 6, 200), new Color(10, 8, 6, 0)}));
        g.fillRect(x * 32 - 10, y * 32 - 10, 52, 52);
        g.dispose();
        Color c = Util.shade(A.groundAverage(gid), 0.65);
        int rgb = (220 << 24) | (c.getRGB() & 0xFFFFFF);
        for (int k = 0; k < 4; k++) m.minimap.setRGB(x * 2 + k % 2, y * 2 + k / 2, rgb);
    }

    // ================================================================== walls
    static void drawWall(GameMap m, Graphics2D g, int id, int x, int y, Random r) {
        int px = x * 32, py = y * 32;
        boolean n = isWallAt(m, x, y - 1), s = isWallAt(m, x, y + 1), e = isWallAt(m, x + 1, y), w2 = isWallAt(m, x - 1, y);
        Color top, front;
        switch (id) {
            case Tile.WALL_WHITE: top = new Color(214, 216, 212); front = new Color(160, 166, 168); break;
            case Tile.WALL_STEEL: top = new Color(82, 90, 100); front = new Color(52, 58, 66); break;
            case Tile.WALL_SEWER: top = new Color(80, 74, 62); front = new Color(56, 50, 42); break;
            case Tile.WALL_BURNT: top = new Color(56, 48, 44); front = new Color(36, 30, 28); break;
            case Tile.WALL_SCHOOL: case Tile.WALL_BOARD: top = new Color(222, 210, 164); front = new Color(196, 184, 140); break;
            case Tile.WALL_STONE: top = new Color(112, 106, 96); front = new Color(78, 72, 64); break;
            case Tile.WALL_GLASS: top = new Color(120, 150, 170, 150); front = new Color(70, 100, 120, 140); break;
            case Tile.WALL_NITSO: top = new Color(156, 154, 148); front = new Color(126, 124, 118); break;
            case Tile.WALL_MALL: top = new Color(198, 194, 186); front = new Color(70, 70, 78); break;
            default: top = new Color(104, 74, 62); front = new Color(124, 60, 44);
        }
        int fh = s ? 0 : 12;
        g.setColor(top); g.fillRect(px, py, 32, 32 - fh);
        if (id != Tile.WALL_GLASS) for (int i = 0; i < 12; i++) {
            g.setColor(Util.shade(top, r.nextBoolean() ? 0.9 : 1.08));
            g.fillRect(px + r.nextInt(30), py + r.nextInt(Math.max(1, 30 - fh)), 2, 2);
        }
        switch (id) {
            case Tile.WALL_STEEL:
                g.setColor(Util.shade(top, 0.8)); g.drawLine(px, py + 15, px + 31, py + 15);
                g.setColor(Util.shade(top, 1.3)); g.fillRect(px + 3, py + 3, 2, 2); g.fillRect(px + 27, py + 3, 2, 2);
                break;
            case Tile.WALL_WHITE:
                g.setColor(Util.shade(top, 0.93)); g.drawLine(px + 16, py, px + 16, py + 31 - fh);
                break;
            case Tile.WALL_BURNT:
                g.setColor(new Color(20, 16, 14, 120)); Util.oval(g, px + r.nextInt(32), py + r.nextInt(20), 8, 6);
                break;
            case Tile.WALL_BOARD:
                g.setColor(new Color(110, 80, 50)); g.fillRect(px + 1, py + 3, 30, 22 - Math.min(fh, 10));
                g.setColor(new Color(34, 70, 46)); g.fillRect(px + 3, py + 5, 26, 18 - Math.min(fh, 10));
                g.setColor(new Color(230, 230, 220, 150)); g.setStroke(new BasicStroke(1f));
                for (int k = 0; k < 3; k++) { int lx = px + 5 + r.nextInt(10); Util.line(g, lx, py + 8 + k * 4, lx + 6 + r.nextInt(10), py + 8 + k * 4); }
                if (r.nextInt(3) == 0) { g.setColor(new Color(140, 10, 10, 200)); Util.oval(g, px + 10 + r.nextInt(12), py + 12, 4, 3); g.fillRect(px + 12, py + 12, 2, 8); }
                break;
            case Tile.WALL_STONE:
                g.setColor(Util.shade(top, 0.75)); g.setStroke(new BasicStroke(1f));
                for (int k = 0; k < 3; k++) g.drawLine(px, py + 6 + k * 9, px + 31, py + 6 + k * 9);
                if (r.nextInt(3) == 0) { g.setColor(new Color(60, 90, 50, 120)); Util.oval(g, px + r.nextInt(30), py + r.nextInt(18), 4, 3); }
                break;
            case Tile.WALL_GLASS:
                g.setColor(new Color(220, 240, 255, 90)); g.setStroke(new BasicStroke(1.5f)); Util.line(g, px + 4, py + 24 - fh, px + 14, py + 4);
                g.setColor(new Color(60, 70, 80)); g.fillRect(px, py, 32, 2);
                if (r.nextInt(4) == 0) { g.setColor(new Color(230, 240, 250, 160)); g.setStroke(new BasicStroke(1f)); for (int k = 0; k < 5; k++) Util.line(g, px + 16, py + 10, px + 16 + r.nextInt(30) - 15, py + 10 + r.nextInt(20) - 10); }
                break;
            case Tile.WALL_NITSO:
                g.setColor(Util.shade(top, 0.7)); g.drawRect(px + 1, py + 1, 30, 30 - fh - 2);
                break;
            default: break;
        }
        if (fh > 0) {
            int fy = py + 32 - fh;
            g.setPaint(new GradientPaint(px, fy, front, px, fy + fh, Util.shade(front, 0.65)));
            g.fillRect(px, fy, 32, fh);
            g.setColor(Util.shade(front, 0.55));
            switch (id) {
                case Tile.WALL_BRICK: case Tile.WALL_SEWER: case Tile.WALL_BURNT: case Tile.WALL_STONE:
                    g.drawLine(px, fy + 6, px + 31, fy + 6);
                    for (int bx = 0; bx < 32; bx += 10) { g.drawLine(px + bx, fy, px + bx, fy + 5); g.drawLine(px + bx + 5, fy + 6, px + bx + 5, fy + 11); }
                    break;
                case Tile.WALL_STEEL:
                    g.setColor(new Color(200, 170, 40)); for (int k = 0; k < 32; k += 8) g.fillRect(px + k, fy + 8, 4, 3);
                    break;
                case Tile.WALL_WHITE:
                    g.setColor(new Color(60, 110, 160)); g.fillRect(px, fy + 7, 32, 2);
                    if (x % 3 == 0) { g.setColor(new Color(80, 110, 140)); g.fillRect(px + 8, fy + 1, 16, 5); }
                    break;
                case Tile.WALL_SCHOOL: case Tile.WALL_BOARD:
                    g.setColor(new Color(60, 120, 70)); g.fillRect(px, fy + 8, 32, 4);
                    if (x % 2 == 0) { g.setColor(new Color(40, 50, 60)); g.fillRect(px + 6, fy + 1, 20, 6); g.setColor(new Color(160, 170, 170)); for (int k = 0; k < 3; k++) g.drawLine(px + 6, fy + 2 + k * 2, px + 25, fy + 2 + k * 2); }
                    break;
                case Tile.WALL_GLASS:
                    g.setColor(new Color(200, 230, 255, 70)); g.fillRect(px + 2, fy + 2, 6, fh - 4);
                    break;
                case Tile.WALL_NITSO:
                    for (int k = 0; k < 2; k++) {
                        int nx = px + 2 + k * 15;
                        g.setColor(new Color(214, 210, 200)); g.fillRect(nx, fy + 1, 13, fh - 2);
                        g.setColor(new Color(120, 116, 110)); g.drawLine(nx + 3, fy + 4, nx + 10, fy + 4); g.drawLine(nx + 3, fy + 7, nx + 8, fy + 7);
                        if (r.nextInt(3) == 0) { g.setColor(new Color(220, 60 + r.nextInt(150), 60, 220)); Util.oval(g, nx + 11, fy + 9, 2, 2); }
                    }
                    break;
                case Tile.WALL_MALL: {
                    Color[] signs = {new Color(220, 50, 60), new Color(40, 140, 220), new Color(240, 180, 30), new Color(60, 180, 90), new Color(200, 80, 200)};
                    g.setColor(signs[(x / 5 + y) % signs.length]); g.fillRect(px, fy + 2, 32, 5);
                    g.setColor(new Color(255, 255, 255, 140)); g.fillRect(px + 4 + r.nextInt(8), fy + 3, 3, 3); g.fillRect(px + 16 + r.nextInt(8), fy + 3, 3, 3);
                    break;
                }
                default: break;
            }
            g.setColor(Util.shade(top, 1.25)); g.fillRect(px, fy, 32, 1);
        }
        g.setColor(Util.shade(top, 0.6));
        if (!n) g.fillRect(px, py, 32, 2);
        if (!w2) g.fillRect(px, py, 2, 32 - fh);
        if (!e) g.fillRect(px + 30, py, 2, 32 - fh);
        if (!n) { g.setColor(Util.shade(top, 1.25)); g.fillRect(px + 2, py + 2, 28, 1); }
    }

    // ================================================================== props
    private static void shadow(Graphics2D g, int x, int y, int w, int h) { g.setColor(new Color(0, 0, 0, 90)); g.fillRoundRect(x + 3, y + 4, w, h, 6, 6); }

    static void drawProp(Graphics2D g, int id, int px, int py, Random r, Theme th) {
        float cx = px + 16, cy = py + 16;
        switch (id) {
            case Tile.CRATE: {
                shadow(g, px + 3, py + 3, 26, 26);
                g.setColor(new Color(136, 98, 54)); g.fillRect(px + 3, py + 3, 26, 26);
                g.setColor(new Color(160, 118, 70)); for (int k = 0; k < 4; k++) g.fillRect(px + 4, py + 4 + k * 6, 24, 4);
                g.setColor(new Color(90, 62, 34)); g.setStroke(new BasicStroke(2.5f)); g.drawRect(px + 3, py + 3, 26, 26);
                Util.line(g, px + 4, py + 4, px + 28, py + 28);
                break;
            }
            case Tile.BARREL: {
                Color[] cs = {new Color(160, 40, 32), new Color(40, 80, 140), new Color(70, 110, 60), new Color(130, 90, 50)};
                Color c = cs[r.nextInt(cs.length)];
                g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, cx + 3, cy + 3, 12, 12);
                g.setPaint(new RadialGradientPaint(cx - 4, cy - 4, 16, new float[]{0, 1}, new Color[]{Util.shade(c, 1.3), Util.shade(c, 0.7)}));
                Util.oval(g, cx, cy, 12, 12);
                g.setColor(Util.shade(c, 0.5)); g.setStroke(new BasicStroke(2f)); Util.ring(g, cx, cy, 12, 12); Util.ring(g, cx, cy, 7, 7);
                break;
            }
            case Tile.GAS_TANK: {
                Color c = th == Theme.HOSPITAL ? new Color(40, 140, 70) : th == Theme.LAB ? new Color(220, 190, 40) : new Color(200, 40, 34);
                g.setColor(new Color(0, 0, 0, 100)); Util.oval(g, cx + 3, cy + 4, 11, 11);
                g.setPaint(new RadialGradientPaint(cx - 4, cy - 4, 15, new float[]{0, 1}, new Color[]{Util.shade(c, 1.45), Util.shade(c, 0.65)}));
                Util.oval(g, cx, cy, 11, 11);
                g.setColor(new Color(170, 170, 176)); Util.oval(g, cx, cy, 4.5, 4.5);
                g.setColor(new Color(90, 90, 96)); g.setStroke(new BasicStroke(2f)); Util.ring(g, cx, cy, 6.5, 6.5);
                g.setColor(new Color(250, 220, 40)); g.fillPolygon(new int[]{(int) cx + 5, (int) cx + 11, (int) cx + 8}, new int[]{(int) cy + 8, (int) cy + 8, (int) cy + 3}, 3);
                g.setColor(Color.BLACK); g.fillRect((int) cx + 7, (int) cy + 5, 1, 2);
                break;
            }
            case Tile.TANK: {
                g.setColor(new Color(0, 0, 0, 100)); Util.oval(g, cx + 3, cy + 3, 15, 15);
                g.setColor(new Color(110, 118, 126)); Util.oval(g, cx, cy, 15, 15);
                g.setPaint(new RadialGradientPaint(cx - 3, cy - 3, 14, new float[]{0, 1}, new Color[]{new Color(90, 230, 170, 230), new Color(20, 90, 70, 240)}));
                Util.oval(g, cx, cy, 12, 12);
                g.setColor(new Color(30, 50, 40, 200)); Util.oval(g, cx + 1, cy + 1, 5, 4); Util.oval(g, cx - 3, cy - 2, 3, 4);
                g.setColor(new Color(255, 255, 255, 120)); g.setStroke(new BasicStroke(1.5f)); g.draw(new Arc2D.Double(cx - 9, cy - 9, 18, 18, 100, 70, Arc2D.OPEN));
                break;
            }
            case Tile.ROCK: {
                Path2D p = new Path2D.Double();
                for (int k = 0; k < 9; k++) {
                    double a = k / 9.0 * Math.PI * 2, rr = 10 + r.nextInt(5);
                    if (k == 0) p.moveTo(cx + Math.cos(a) * rr, cy + Math.sin(a) * rr); else p.lineTo(cx + Math.cos(a) * rr, cy + Math.sin(a) * rr);
                }
                p.closePath();
                AffineTransform at = g.getTransform();
                g.translate(3, 4); g.setColor(new Color(0, 0, 0, 90)); g.fill(p); g.setTransform(at);
                g.setPaint(new GradientPaint(cx - 10, cy - 10, new Color(130, 126, 120), cx + 10, cy + 10, new Color(70, 68, 64))); g.fill(p);
                g.setColor(new Color(50, 48, 46)); g.setStroke(new BasicStroke(1.2f)); g.draw(p);
                break;
            }
            case Tile.DESK: {
                shadow(g, px + 2, py + 6, 28, 20);
                g.setColor(new Color(104, 74, 48)); g.fillRect(px + 2, py + 6, 28, 20);
                g.setColor(new Color(70, 48, 30)); g.drawRect(px + 2, py + 6, 28, 20);
                g.setColor(new Color(220, 218, 205)); g.fillRect(px + 6 + r.nextInt(6), py + 9 + r.nextInt(4), 8, 10);
                if (r.nextBoolean()) { g.setColor(new Color(30, 32, 36)); g.fillRect(px + 17, py + 9, 10, 8); g.setColor(new Color(60, 120, 150)); g.fillRect(px + 18, py + 10, 8, 5); }
                break;
            }
            case Tile.FENCE: {
                g.setColor(new Color(150, 150, 150, 160)); g.setStroke(new BasicStroke(1f));
                for (int k = -32; k < 32; k += 6) { Util.line(g, px + k, py, px + k + 32, py + 32); Util.line(g, px + k + 32, py, px + k, py + 32); }
                g.setColor(new Color(90, 90, 92)); g.fillRect(px, py + 14, 32, 4);
                break;
            }
            case Tile.SANDBAG: {
                g.setColor(new Color(0, 0, 0, 90)); g.fillRoundRect(px + 3, py + 5, 30, 28, 8, 8);
                for (int row = 0; row < 3; row++) for (int k = 0; k < 2; k++) {
                    int bx = px + 1 + k * 15 + (row % 2) * 4, by = py + 2 + row * 10;
                    g.setColor(new Color(156, 136, 94)); g.fillRoundRect(bx, by, 15, 10, 7, 7);
                    g.setColor(new Color(110, 94, 62)); g.drawRoundRect(bx, by, 15, 10, 7, 7);
                }
                break;
            }
            case Tile.SCHOOL_CHAIR: {
                AffineTransform at = g.getTransform(); g.rotate((r.nextDouble() - 0.5) * (r.nextInt(5) == 0 ? 2.5 : 0.25), cx, cy);
                g.setColor(new Color(0, 0, 0, 80)); g.fillRoundRect(px + 9, py + 10, 18, 18, 5, 5);
                g.setColor(new Color(60, 60, 64)); g.setStroke(new BasicStroke(2f)); g.drawRect(px + 8, py + 8, 16, 16);
                g.setColor(new Color(150, 104, 60)); g.fillRoundRect(px + 9, py + 9, 14, 14, 4, 4);
                g.setColor(new Color(170, 122, 72)); g.fillRoundRect(px + 18, py + 4, 9, 22, 4, 4);
                g.setColor(new Color(120, 84, 48)); g.fillRect(px + 7, py + 9, 3, 14);
                g.setTransform(at);
                break;
            }
            case Tile.FLAGPOLE: {
                g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, cx + 3, cy + 3, 9, 9);
                g.setColor(new Color(150, 150, 150)); Util.oval(g, cx, cy, 9, 9);
                g.setColor(new Color(200, 200, 205)); Util.oval(g, cx, cy, 3, 3);
                g.setColor(new Color(30, 60, 150)); g.fillRect(px + 18, py - 2, 22, 6);
                g.setColor(new Color(190, 30, 40)); g.fillRect(px + 18, py + 4, 22, 6);
                g.setColor(new Color(240, 240, 240)); g.fillPolygon(new int[]{px + 18, px + 18, px + 27}, new int[]{py - 2, py + 10, py + 4}, 3);
                g.setColor(new Color(250, 210, 40)); Util.oval(g, px + 21, py + 4, 1.6, 1.6);
                break;
            }
            case Tile.HOOP: {
                g.setColor(new Color(0, 0, 0, 90)); g.fillRect(px + 13, py + 2, 8, 30);
                g.setColor(new Color(230, 230, 230)); g.fillRect(px + 12, py + 1, 6, 30);
                g.setColor(new Color(200, 40, 30)); g.drawRect(px + 12, py + 9, 6, 13);
                g.setColor(new Color(240, 110, 30)); g.setStroke(new BasicStroke(2f)); Util.ring(g, px + (px % 64 < 32 ? 26 : 4), cy, 6, 6);
                break;
            }
            case Tile.LOCKER: {
                shadow(g, px + 3, py + 3, 26, 26);
                g.setColor(new Color(70, 96, 120)); g.fillRect(px + 3, py + 3, 26, 26);
                g.setColor(new Color(50, 70, 90)); g.drawLine(px + 16, py + 3, px + 16, py + 28);
                g.setColor(new Color(40, 54, 70)); for (int k = 0; k < 3; k++) { g.fillRect(px + 6, py + 6 + k * 3, 7, 1); g.fillRect(px + 19, py + 6 + k * 3, 7, 1); }
                g.setColor(new Color(200, 200, 200)); g.fillRect(px + 13, py + 16, 2, 4); g.fillRect(px + 18, py + 16, 2, 4);
                if (r.nextInt(3) == 0) { g.setColor(new Color(10, 10, 12)); g.fillRect(px + 17, py + 4, 11, 24); g.setColor(new Color(110, 10, 10, 200)); g.fillRect(px + 18, py + 18, 6, 2); }
                break;
            }
            case Tile.SHELF: {
                shadow(g, px + 2, py + 2, 28, 28);
                g.setColor(new Color(110, 112, 118)); g.fillRect(px + 2, py + 2, 28, 28);
                g.setColor(new Color(80, 82, 88)); g.fillRect(px + 2, py + 15, 28, 2);
                Color[] goods = {new Color(220, 60, 50), new Color(250, 200, 50), new Color(60, 150, 220), new Color(240, 240, 230), new Color(90, 180, 90), new Color(240, 130, 40)};
                for (int k = 0; k < 7; k++) if (r.nextInt(3) > 0) { g.setColor(goods[r.nextInt(goods.length)]); g.fillRect(px + 4 + (k % 4) * 6, py + 4 + (k / 4) * 13, 5, 9); }
                if (r.nextInt(3) == 0) { g.setColor(goods[r.nextInt(goods.length)]); g.fillRect(px + 28 + r.nextInt(4), py + r.nextInt(24), 5, 4); }
                break;
            }
            case Tile.MANNEQUIN: {
                double a = r.nextDouble() * 6.28;
                AffineTransform at = g.getTransform(); g.rotate(a, cx, cy);
                g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, cx + 3, cy + 4, 9, 6);
                Color skin = new Color(226, 214, 200);
                g.setColor(r.nextBoolean() ? new Color(160, 40, 60) : new Color(40, 50, 90)); Util.oval(g, cx, cy, 9, 6);
                g.setColor(skin); Util.oval(g, cx - 8, cy - 6, 2.5, 2.5); Util.oval(g, cx - 8, cy + 6, 2.5, 2.5); Util.oval(g, cx, cy, 4.5, 4.5);
                if (r.nextInt(3) == 0) { g.setColor(new Color(120, 10, 10)); Util.oval(g, cx + 1, cy - 1, 2, 2); }
                g.setTransform(at);
                break;
            }
            case Tile.PLANTER: {
                shadow(g, px + 4, py + 4, 24, 24);
                g.setColor(new Color(160, 150, 136)); g.fillRoundRect(px + 4, py + 4, 24, 24, 6, 6);
                g.setColor(new Color(70, 50, 34)); g.fillRoundRect(px + 7, py + 7, 18, 18, 4, 4);
                boolean dead = th == Theme.CEMETERY || r.nextInt(3) == 0;
                g.setColor(dead ? new Color(110, 90, 50) : new Color(50, 110, 50));
                for (int k = 0; k < 6; k++) { double a = k * 1.05 + r.nextDouble(); Util.oval(g, cx + Math.cos(a) * 6, cy + Math.sin(a) * 6, 4, 4); }
                break;
            }
            case Tile.FOOD_TABLE: {
                Color[] chairs = {new Color(220, 40, 40), new Color(240, 200, 40), new Color(40, 120, 220), new Color(240, 240, 240)};
                Color chair = chairs[r.nextInt(chairs.length)];
                g.setColor(new Color(0, 0, 0, 80)); Util.oval(g, cx + 3, cy + 4, 11, 11);
                for (int k = 0; k < 4; k++) {
                    if (r.nextInt(5) == 0) continue;
                    double a = k * Math.PI / 2 + 0.78 + (r.nextDouble() - 0.5) * 0.6;
                    g.setColor(chair); Util.oval(g, cx + Math.cos(a) * 12, cy + Math.sin(a) * 12, 4.5, 4.5);
                }
                g.setColor(new Color(230, 228, 220)); Util.oval(g, cx, cy, 9, 9);
                g.setColor(new Color(180, 176, 168)); g.setStroke(new BasicStroke(1f)); Util.ring(g, cx, cy, 9, 9);
                if (r.nextBoolean()) { g.setColor(new Color(200, 120, 40)); Util.oval(g, cx - 2, cy + 1, 3, 2.5); }
                break;
            }
            case Tile.KIOSK: {
                shadow(g, px + 1, py + 2, 30, 28);
                g.setColor(new Color(150, 110, 70)); g.fillRect(px + 1, py + 10, 30, 20);
                Color stripe = r.nextBoolean() ? new Color(220, 50, 50) : new Color(40, 140, 200);
                for (int k = 0; k < 4; k++) { g.setColor(k % 2 == 0 ? stripe : new Color(240, 240, 230)); g.fillRect(px + k * 8, py + 1, 8, 10); }
                g.setColor(new Color(240, 220, 120)); g.fillRect(px + 6, py + 16, 6, 5); g.setColor(new Color(220, 120, 60)); g.fillRect(px + 18, py + 15, 7, 6);
                break;
            }
            case Tile.BED: {
                shadow(g, px + 2, py + 2, 28, 28);
                g.setColor(new Color(150, 156, 164)); g.fillRoundRect(px + 2, py + 2, 28, 28, 4, 4);
                g.setColor(new Color(226, 230, 232)); g.fillRoundRect(px + 4, py + 4, 24, 24, 4, 4);
                g.setColor(new Color(250, 250, 250)); g.fillRoundRect(px + 6, py + 5, 20, 7, 4, 4);
                if (r.nextInt(3) == 0) { g.setColor(new Color(180, 186, 196)); Util.oval(g, cx, cy + 5, 7, 9); g.setColor(new Color(130, 10, 10, 200)); Util.oval(g, cx + 2, cy + 4, 5, 4); }
                if (r.nextBoolean()) { Util.splat(g, cx + r.nextInt(10) - 5, cy + r.nextInt(10) - 2, 5, r, new Color(120, 8, 8)); }
                g.setColor(new Color(110, 116, 124)); g.fillRect(px + 2, py + 2, 2, 28); g.fillRect(px + 28, py + 2, 2, 28);
                break;
            }
            case Tile.GURNEY: {
                shadow(g, px + 4, py + 3, 24, 26);
                g.setColor(new Color(160, 166, 172)); g.fillRoundRect(px + 4, py + 3, 24, 26, 4, 4);
                g.setColor(new Color(214, 218, 222)); g.fillRoundRect(px + 6, py + 5, 20, 22, 6, 6);
                g.setColor(new Color(190, 196, 202)); Util.oval(g, cx, cy - 5, 4.5, 4); Util.oval(g, cx, cy + 3, 6, 8);
                g.setColor(new Color(120, 10, 10, 190)); Util.oval(g, cx + r.nextInt(6) - 3, cy + r.nextInt(8) - 2, 4, 3);
                if (r.nextInt(3) == 0) { g.setColor(new Color(150, 160, 130)); Util.oval(g, cx + 9, cy + 6, 2.5, 2); }
                break;
            }
            case Tile.OP_TABLE: {
                g.setColor(new Color(0, 0, 0, 90)); Util.oval(g, cx + 3, cy + 3, 15, 15);
                g.setColor(new Color(130, 140, 150)); g.fillRoundRect(px + 6, py + 2, 20, 28, 6, 6);
                g.setColor(new Color(80, 150, 140)); g.fillRoundRect(px + 8, py + 4, 16, 24, 4, 4);
                g.setColor(new Color(130, 10, 10, 210)); Util.oval(g, cx, cy, 6, 7);
                g.setColor(new Color(230, 230, 210, 90)); Util.oval(g, cx, cy, 15, 15);
                g.setColor(new Color(200, 200, 210)); g.setStroke(new BasicStroke(1.5f)); Util.ring(g, cx, cy, 13, 13);
                break;
            }
            case Tile.CABINET: {
                shadow(g, px + 2, py + 2, 28, 28);
                g.setColor(new Color(150, 156, 160)); g.fillRect(px + 2, py + 2, 28, 28);
                g.setColor(new Color(110, 116, 120));
                for (int k = 0; k < 3; k++) { g.drawRect(px + 4, py + 4 + k * 9, 24, 8); g.fillRect(px + 13, py + 7 + k * 9, 6, 2); }
                if (r.nextInt(4) == 0) { g.setColor(new Color(20, 20, 22)); g.fillRect(px + 5, py + 13, 23, 7); g.setColor(new Color(190, 196, 202)); Util.oval(g, px + 9, py + 16, 3, 2.5); }
                break;
            }
            case Tile.TOMB: {
                shadow(g, px + 4, py + 2, 24, 28);
                Color c = r.nextInt(3) == 0 ? new Color(200, 198, 192) : new Color(140, 138, 130);
                g.setColor(Util.shade(c, 0.8)); g.fillRoundRect(px + 4, py + 2, 24, 28, 4, 4);
                g.setColor(c); g.fillRoundRect(px + 5, py + 3, 22, 26, 4, 4);
                g.setColor(Util.shade(c, 1.15)); g.fillRoundRect(px + 7, py + 3, 18, 8, 8, 8);
                g.setColor(Util.shade(c, 0.6)); g.fillRect(px + 15, py + 13, 2, 10); g.fillRect(px + 12, py + 16, 8, 2);
                if (r.nextInt(3) == 0) { g.setColor(new Color(40, 34, 30)); g.setStroke(new BasicStroke(1.2f)); Util.line(g, px + 6, py + 20, px + 26, py + 27); }
                if (r.nextInt(4) == 0) { g.setColor(new Color(50, 40, 30)); Util.oval(g, cx + r.nextInt(8) - 4, py + 31, 6, 3); }   // disturbed earth
                break;
            }
            case Tile.CROSS: {
                g.setColor(new Color(0, 0, 0, 90)); g.fillRect(px + 15, py + 5, 5, 26); g.fillRect(px + 9, py + 11, 17, 5);
                Color c = r.nextBoolean() ? new Color(110, 80, 50) : new Color(170, 168, 160);
                g.setColor(c); g.fillRect(px + 13, py + 2, 5, 26); g.fillRect(px + 7, py + 8, 17, 5);
                g.setColor(Util.shade(c, 0.7)); g.drawRect(px + 13, py + 2, 5, 26);
                if (r.nextBoolean()) { g.setColor(new Color(230, 230, 240)); Util.oval(g, cx, py + 29, 2, 2); g.setColor(new Color(230, 60, 80)); Util.oval(g, cx + 4, py + 29, 2, 2); }
                break;
            }
            case Tile.PEW: {
                g.setColor(new Color(0, 0, 0, 90)); g.fillRect(px, py + 10, 32, 18);
                g.setColor(new Color(98, 62, 36)); g.fillRect(px, py + 8, 32, 16);
                g.setColor(new Color(70, 42, 22)); g.fillRect(px, py + 20, 32, 4);
                g.setColor(new Color(124, 84, 50)); g.fillRect(px, py + 9, 32, 3);
                if (r.nextInt(8) == 0) { g.setColor(new Color(40, 30, 20)); g.fillRect(px + 10, py + 9, 2, 14); }
                break;
            }
            case Tile.ALTAR: {
                shadow(g, px, py + 4, 32, 24);
                g.setColor(new Color(230, 226, 214)); g.fillRect(px, py + 4, 32, 24);
                g.setColor(new Color(200, 170, 60)); g.fillRect(px, py + 22, 32, 3);
                g.setColor(new Color(120, 10, 10, 160)); Util.oval(g, cx + r.nextInt(10) - 5, cy, 6, 4);
                break;
            }
            case Tile.SEAT: {
                Color c = th == Theme.THEATER ? new Color(150, 20, 30) : th == Theme.HOSPITAL ? new Color(50, 90, 150) : new Color(110, 112, 118);
                g.setColor(new Color(0, 0, 0, 80)); g.fillRect(px + 3, py + 8, 28, 22);
                g.setColor(Util.shade(c, 0.7)); g.fillRoundRect(px + 2, py + 18, 28, 8, 4, 4);
                g.setColor(c); g.fillRoundRect(px + 3, py + 6, 12, 13, 4, 4); g.fillRoundRect(px + 17, py + 6, 12, 13, 4, 4);
                if (r.nextInt(6) == 0) { g.setColor(new Color(20, 20, 20)); g.fillRoundRect(px + 17, py + 6, 12, 13, 4, 4); }
                break;
            }
            case Tile.WHEELCHAIR: {
                g.setColor(new Color(0, 0, 0, 80)); Util.oval(g, cx + 3, cy + 3, 11, 11);
                g.setColor(new Color(40, 40, 44)); g.setStroke(new BasicStroke(3f)); Util.line(g, px + 6, py + 6, px + 26, py + 6); Util.line(g, px + 6, py + 26, px + 26, py + 26);
                g.setColor(new Color(60, 90, 140)); g.fillRoundRect(px + 9, py + 9, 14, 14, 4, 4);
                g.setColor(new Color(170, 170, 176)); g.setStroke(new BasicStroke(1.5f)); Util.line(g, px + 8, py + 9, px + 8, py + 23);
                break;
            }
            case Tile.ESCALATOR: {
                g.setColor(new Color(60, 62, 66)); g.fillRect(px, py, 32, 32);
                g.setColor(new Color(120, 124, 130)); for (int k = 2; k < 32; k += 5) g.fillRect(px + k, py + 3, 3, 26);
                g.setColor(new Color(20, 20, 22)); g.fillRect(px, py, 32, 3); g.fillRect(px, py + 29, 32, 3);
                break;
            }
            case Tile.COUNTER: {
                shadow(g, px, py + 4, 32, 24);
                g.setColor(th == Theme.HOSPITAL ? new Color(210, 214, 218) : new Color(130, 96, 60)); g.fillRect(px, py + 4, 32, 24);
                g.setColor(th == Theme.HOSPITAL ? new Color(60, 110, 160) : new Color(90, 64, 40)); g.fillRect(px, py + 24, 32, 4);
                if (r.nextInt(3) == 0) { g.setColor(new Color(40, 40, 44)); g.fillRect(px + 8, py + 8, 12, 9); g.setColor(new Color(70, 140, 90)); g.fillRect(px + 9, py + 9, 10, 4); }
                if (r.nextInt(3) == 0) { g.setColor(new Color(240, 240, 235)); g.fillRect(px + 22, py + 10, 7, 9); }
                break;
            }
            case Tile.TENT: {
                g.setColor(new Color(0, 0, 0, 90)); g.fillRect(px + 3, py + 4, 30, 28);
                g.setColor(new Color(86, 96, 60)); g.fillRect(px + 1, py + 2, 30, 28);
                g.setColor(new Color(70, 78, 48)); g.fillRect(px + 15, py + 2, 2, 28);
                g.setColor(new Color(104, 114, 74)); g.fillRect(px + 1, py + 2, 14, 28);
                break;
            }
            case Tile.BLEACHER: {
                g.setColor(new Color(0, 0, 0, 80)); g.fillRect(px, py + 8, 32, 24);
                g.setColor(new Color(150, 150, 146)); g.fillRect(px, py + 4, 32, 24);
                g.setColor(new Color(120, 120, 116)); g.fillRect(px, py + 12, 32, 2); g.fillRect(px, py + 20, 32, 2);
                break;
            }
            case Tile.TREE: break;
            default: break;
        }
    }

    static void drawCar(Graphics2D g, CarWreck c, Theme th) {
        boolean horiz = c.horizontal, burnt = c.burnt;
        float cx = c.tx * 32 + (horiz ? 32 : 16), cy = c.ty * 32 + (horiz ? 16 : 32);
        AffineTransform at = g.getTransform();
        g.translate(cx, cy);
        g.rotate((horiz ? 0 : Math.PI / 2) + (c.flipped ? Math.PI : 0));
        Color body = burnt ? new Color(52, 44, 40) : th.carColor(c.colorIndex);
        g.setColor(new Color(0, 0, 0, 100)); g.fill(new RoundRectangle2D.Double(-27, -11, 60, 28, 12, 12));
        g.setColor(new Color(20, 20, 22)); g.fillRect(-21, -15, 10, 4); g.fillRect(12, -15, 10, 4); g.fillRect(-21, 11, 10, 4); g.fillRect(12, 11, 10, 4);
        g.setColor(Util.shade(body, 0.6)); g.fill(new RoundRectangle2D.Double(-30, -14, 60, 28, 12, 12));
        g.setPaint(new GradientPaint(0, -13, Util.shade(body, 1.15), 0, 13, Util.shade(body, 0.8)));
        g.fill(new RoundRectangle2D.Double(-29, -13, 58, 26, 10, 10));
        g.setColor(burnt ? new Color(20, 18, 16) : new Color(36, 52, 68));
        g.fill(new RoundRectangle2D.Double(5, -11, 9, 22, 4, 4));
        g.fill(new RoundRectangle2D.Double(-21, -10, 7, 20, 4, 4));
        g.setColor(Util.shade(body, 1.1)); g.fill(new RoundRectangle2D.Double(-13, -11, 17, 22, 4, 4));
        if (!burnt) {
            g.setColor(new Color(255, 255, 255, 60)); g.fillRect(6, -10, 3, 9);
            g.setColor(new Color(230, 230, 190)); g.fillRect(27, -11, 3, 5); g.fillRect(27, 6, 3, 5);
            g.setColor(new Color(170, 30, 30)); g.fillRect(-30, -11, 2, 5); g.fillRect(-30, 6, 2, 5);
            if (body.getRed() > 200 && body.getGreen() > 200) { g.setColor(new Color(200, 30, 30)); g.fillRect(-8, -3, 8, 6); g.fillRect(-7, -6, 6, 12); }
        } else {
            g.setColor(new Color(90, 40, 20, 160)); Util.oval(g, -5, 2, 9, 5); Util.oval(g, 14, -4, 5, 4);
        }
        g.setColor(Util.shade(body, 0.45)); g.setStroke(new BasicStroke(1.2f)); g.draw(new RoundRectangle2D.Double(-30, -14, 60, 28, 12, 12));
        g.setTransform(at);
    }
}
