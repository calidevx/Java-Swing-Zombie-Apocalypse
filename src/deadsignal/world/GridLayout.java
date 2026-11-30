package deadsignal.world;

import deadsignal.core.Util;

import java.util.ArrayList;
import java.util.List;

/**
 * City-block layout: a grid of roads with buildings, yards and props between them.
 * Used for BioGen Laboratories (wings and spills) and Kampo Bagwis (barracks, sandbags, helipads).
 */
class GridLayout extends MapLayout {
    private int[] rows, cols;

    @Override
    protected void buildStructures() {
        rows = new int[]{8 + r.nextInt(3), 29 + r.nextInt(4), 50 + r.nextInt(4)};
        cols = new int[]{9 + r.nextInt(3), 29 + r.nextInt(3), 49 + r.nextInt(3), 68 + r.nextInt(3)};
        boolean[] isRoad = new boolean[W * H];
        for (int y0 : rows) for (int x = 1; x < W - 1; x++) for (int k = -1; k <= 3; k++) {
            int i = (y0 + k) * W + x;
            if (k == -1 || k == 3) { if (!isRoad[i]) m.tiles[i] = th.getSide(); } else { m.tiles[i] = th.getRoad(); isRoad[i] = true; }
        }
        for (int x0 : cols) for (int y = 1; y < H - 1; y++) for (int k = -1; k <= 3; k++) {
            int i = y * W + x0 + k;
            if (k == -1 || k == 3) { if (!isRoad[i]) m.tiles[i] = th.getSide(); } else { m.tiles[i] = th.getRoad(); isRoad[i] = true; }
        }
        List<int[]> xr = new ArrayList<>(), yr = new ArrayList<>();
        int s = 1;
        for (int c : cols) { xr.add(new int[]{s, c - 2}); s = c + 4; }
        xr.add(new int[]{s, W - 2});
        s = 1;
        for (int c : rows) { yr.add(new int[]{s, c - 2}); s = c + 4; }
        yr.add(new int[]{s, H - 2});
        for (int[] bx : xr) for (int[] by : yr) fillBlock(bx[0], by[0], bx[1], by[1]);
        if (th.getTreeKind() >= 0) for (int y = 2; y < H - 2; y++) for (int x = 2; x < W - 2; x++) {
            int tt = m.tiles[y * W + x];
            if ((tt == Tile.GRASS || tt == Tile.ASH || tt == Tile.DIRT) && r.nextDouble() < 0.012 * th.getTreeDensity() && m.isOpenArea(x, y)) addTree(x, y, th.getTreeKind());
        }
        placeCars();
        for (int i = 0; i < W * H; i++)
            if ((m.tiles[i] == th.getGround() || m.tiles[i] == th.getGround2()) && i % W > 0 && r.nextDouble() < th.getRubbleDensity() * 0.02) m.tiles[i] = Tile.RUBBLE;
        if (th == Theme.MILITARY) placeHelipads();
    }

    private void fillBlock(int bx0, int by0, int bx1, int by1) {
        int bw = bx1 - bx0 + 1, bh = by1 - by0 + 1;
        if (bw < 4 || bh < 4) return;
        double roll = r.nextDouble();
        if (roll < th.getBuildChance() && bw >= 9 && bh >= 8) {
            building(bx0 + r.nextInt(2), by0 + r.nextInt(2), bx1 - r.nextInt(2), by1 - r.nextInt(2));
        } else {
            scatter(bx0 + 1, by0 + 1, bx1 - 1, by1 - 1, 0.035 * th.getPropDensity(), th.randomProp(r), th.randomProp(r));
            if (th == Theme.MILITARY && bw > 10 && bh > 8) sandbagRing(bx0 + bw / 2, by0 + bh / 2);
        }
    }

    private void sandbagRing(int cx, int cy) {
        for (int x = cx - 2; x <= cx + 2; x++) if (r.nextInt(5) > 0 && m.isOpenArea(x, cy - 2)) set(x, cy - 2, Tile.SANDBAG);
        for (int y = cy - 1; y <= cy + 1; y++) if (m.isOpenArea(cx - 3, y)) set(cx - 3, y, Tile.SANDBAG);
    }

    private void building(int x0, int y0, int x1, int y1) {
        int fl = r.nextBoolean() ? th.getFloor() : th.getFloor2();
        room(x0, y0, x1, y1, th.getWall(), fl);
        int bw = x1 - x0, bh = y1 - y0, xm = -99, ym = -99;
        if (bh >= 10) ym = y0 + bh / 2 + r.nextInt(3) - 1;
        if (bw >= 12) xm = x0 + bw / 2 + r.nextInt(3) - 1;
        if (xm > 0) for (int y = y0 + 1; y < y1; y++) set(xm, y, th.getWall());
        if (ym > 0) for (int x = x0 + 1; x < x1; x++) set(x, ym, th.getWall());
        if (xm > 0) { if (ym > 0) { gapV(xm, y0 + 1, ym - 2, fl); gapV(xm, ym + 1, y1 - 2, fl); } else gapV(xm, y0 + 1, y1 - 2, fl); }
        if (ym > 0) { if (xm > 0) { gapH(ym, x0 + 1, xm - 2, fl); gapH(ym, xm + 1, x1 - 2, fl); } else gapH(ym, x0 + 1, x1 - 2, fl); }
        int[] sides = {0, 1, 2, 3};
        for (int i = 3; i > 0; i--) { int j = r.nextInt(i + 1); int t = sides[i]; sides[i] = sides[j]; sides[j] = t; }
        int doors = 2 + r.nextInt(2);
        for (int d = 0; d < doors; d++) {
            int side = sides[d];
            for (int tries = 0; tries < 20; tries++) {
                if (side < 2) {
                    int x = Util.ri(x0 + 2, Math.max(x0 + 2, x1 - 3));
                    if (Math.abs(x - xm) <= 1 || Math.abs(x + 1 - xm) <= 1) continue;
                    door(x, side == 0 ? y0 : y1, 2, true, fl);
                } else {
                    int y = Util.ri(y0 + 2, Math.max(y0 + 2, y1 - 3));
                    if (Math.abs(y - ym) <= 1 || Math.abs(y + 1 - ym) <= 1) continue;
                    door(side == 2 ? x0 : x1, y, 2, false, fl);
                }
                break;
            }
        }
        scatter(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0.09 * th.getPropDensity(), th.randomProp(r), th.randomProp(r), th.randomProp(r));
    }
    private void gapV(int x, int ya, int yb, int fl) { door(x, Util.ri(ya, Math.max(ya, yb)), 2, false, fl); }
    private void gapH(int y, int xa, int xb, int fl) { door(Util.ri(xa, Math.max(xa, xb)), y, 2, true, fl); }

    private boolean roadish(int t) { return t == Tile.ROAD || t == Tile.LINE_H || t == Tile.LINE_V || t == th.getRoad(); }
    private static boolean inBand(int v, int[] bands) { for (int b : bands) if (v >= b && v <= b + 2) return true; return false; }

    private void placeCars() {
        int ncar = (int) (th.getCarDensity() * 40);
        for (int i = 0, placed = 0; i < ncar * 6 && placed < ncar; i++) {
            boolean horiz = r.nextBoolean();
            int x, y;
            if (horiz) { y = rows[r.nextInt(rows.length)] + r.nextInt(3); x = 2 + r.nextInt(W - 5); }
            else { x = cols[r.nextInt(cols.length)] + r.nextInt(3); y = 2 + r.nextInt(H - 5); }
            int x2 = horiz ? x + 1 : x, y2 = horiz ? y : y + 1;
            if (!roadish(m.getTile(x, y)) || !roadish(m.getTile(x2, y2))) continue;
            if (horiz ? (inBand(x, cols) || inBand(x2, cols)) : (inBand(y, rows) || inBand(y2, rows))) continue;
            if (m.isSolid(x - 1, y) || m.isSolid(x2 + 1, y2) || m.isSolid(x, y - 1) || m.isSolid(x2, y2 + 1)) continue;
            if (addCar(x, y, horiz, r.nextInt(th.carColorCount()), r.nextFloat() < th.getBurntCarChance())) placed++;
        }
    }

    private void placeHelipads() {
        for (int k = 0, n = 0; k < 40 && n < 3; k++) {
            int x = 6 + r.nextInt(W - 12), y = 6 + r.nextInt(H - 12);
            boolean ok = true;
            for (int oy = -2; oy <= 2 && ok; oy++) for (int ox = -2; ox <= 2 && ok; ox++) if (m.isSolid(x + ox, y + oy)) ok = false;
            if (ok) { decor(DECOR_HELIPAD, x, y, x, y); n++; }
        }
    }

    @Override protected int[] spawnTarget() { return new int[]{6, 6}; }

    @Override
    protected void placeLights() {
        switch (th.getLampStyle()) {
            case 1:
                for (int k = 0; k < 600 && m.lights.size() < 60; k++) {
                    int x = 2 + r.nextInt(W - 4), y = 2 + r.nextInt(H - 4), tt = m.getTile(x, y);
                    if (tt == th.getFloor() || tt == th.getFloor2()) light(x, y, 130, flicker(3), r.nextInt(5) == 0 ? 7 : 3, true);
                }
                break;
            case 3:
                for (int k = 0; k < 400 && m.lamps.size() < 16; k++) {
                    int x = 2 + r.nextInt(W - 4), y = 2 + r.nextInt(H - 4);
                    if (!m.isSolid(x, y) && m.isOpenArea(x, y)) { lamp(x, y); light(x, y, 240, flicker(5), 0, false); }
                }
                break;
            default:
                for (int y0 : rows) for (int x = 3; x < W - 3; x += 7) for (int yy : new int[]{y0 - 1, y0 + 3})
                    if (!m.isSolid(x, yy) && m.getTile(x, yy) == th.getSide()) { lamp(x, yy); light(x, yy, 170, flicker(6), 0, false); }
        }
    }
}
