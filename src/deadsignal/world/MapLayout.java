package deadsignal.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * ABSTRACT map builder (Template Method). {@link #build} runs the same pipeline for every theme -
 * ground, structures, hazards, decoration, border, spawn, connectivity check, lights - while each
 * subclass (school, mall, hospital, cemetery...) decides what its buildings look like.
 */
abstract class MapLayout {
    static final int WIDTH = 80, HEIGHT = 64;
    /** Decoration ids drawn by {@link MapRenderer}. */
    static final int DECOR_COURT = 1, DECOR_PARKING = 2, DECOR_STAGE = 3, DECOR_RUNNER = 4, DECOR_HELIPAD = 5, DECOR_TRAIL = 6, DECOR_ZEBRA = 7;

    protected GameMap m;
    protected Random r;
    protected Theme th;
    protected int W, H;

    // ------------------------------------------------------------------ template method
    final GameMap build(Theme theme, long seed, boolean force) {
        th = theme; r = new Random(seed);
        m = new GameMap(WIDTH, HEIGHT, theme); W = m.w; H = m.h;
        Arrays.fill(m.tiles, th.getGround());
        layoutGround();
        buildStructures();
        placeHazards();
        decorate();
        border();
        int[] sp = spawnTarget();
        if (!chooseSpawn(sp[0], sp[1])) return null;
        connectRegions();
        m.bfs(m.spawnTx, m.spawnTy);
        int walk = 0, reach = 0;
        for (int i = 0; i < W * H; i++) {
            if (!Tile.isSolid(m.tiles[i])) walk++;
            m.reach[i] = m.dist[i] >= 0;
            if (m.reach[i]) reach++;
        }
        if (!force && reach < walk * 0.8) return null;
        placeLights();
        collectAmbushSpots();
        return m;
    }

    /** Hook: ground variation before any building goes up. */
    protected void layoutGround() {
        for (int k = 0; k < 40; k++) {
            int cx = r.nextInt(W), cy = r.nextInt(H), rad = 2 + r.nextInt(4);
            for (int dy = -rad; dy <= rad; dy++) for (int dx = -rad; dx <= rad; dx++) {
                int x = cx + dx, y = cy + dy;
                if (x > 0 && y > 0 && x < W - 1 && y < H - 1 && dx * dx + dy * dy <= rad * rad && r.nextInt(4) != 0) m.tiles[y * W + x] = th.getGround2();
            }
        }
    }
    /** The buildings, rooms and furniture that make this map what it is. */
    protected abstract void buildStructures();
    /** Hook: extra dressing after the structures (trees, cars...). */
    protected void decorate() { }
    /** Where the player should start (tile coordinates); the nearest open tile is used. */
    protected abstract int[] spawnTarget();
    /** Lamps and light sources. */
    protected abstract void placeLights();

    // ------------------------------------------------------------------ shared steps
    private void border() {
        for (int x = 0; x < W; x++) { force(x, 0, th.getWall()); force(x, H - 1, th.getWall()); }
        for (int y = 0; y < H; y++) { force(0, y, th.getWall()); force(W - 1, y, th.getWall()); }
    }

    private boolean chooseSpawn(int tx, int ty) {
        int bestD = Integer.MAX_VALUE;
        for (int y = 2; y < H - 2; y++) for (int x = 2; x < W - 2; x++) {
            int tt = m.getTile(x, y);
            if (Tile.isSolid(tt) || Tile.isHazard(tt) || !m.isOpenArea(x, y)) continue;
            int d = (x - tx) * (x - tx) + (y - ty) * (y - ty);
            if (d < bestD) { bestD = d; m.spawnTx = x; m.spawnTy = y; }
        }
        return bestD != Integer.MAX_VALUE;
    }

    /**
     * Knocks a doorway through any single wall/prop tile that separates the reachable area from an
     * unreachable pocket, so every room ends up connected.
     */
    private void connectRegions() {
        for (int pass = 0; pass < 60; pass++) {
            m.bfs(m.spawnTx, m.spawnTy);
            boolean changed = false;
            for (int y = 2; y < H - 2 && !changed; y++) for (int x = 2; x < W - 2 && !changed; x++) {
                if (!Tile.isSolid(m.getTile(x, y))) continue;
                int[][] pairs = {{x - 1, y, x + 1, y}, {x, y - 1, x, y + 1}};
                for (int[] p : pairs) {
                    boolean a = reachable(p[0], p[1]), b = reachable(p[2], p[3]);
                    boolean aw = !m.isSolid(p[0], p[1]), bw = !m.isSolid(p[2], p[3]);
                    if (aw && bw && a != b) { openTile(x, y); changed = true; break; }
                }
            }
            if (!changed) return;
        }
    }
    private boolean reachable(int x, int y) { return m.stepsAt(x, y) >= 0; }
    private void openTile(int x, int y) {
        int i = y * W + x;
        int fl = m.under[i];
        m.tiles[i] = Tile.isSolid(fl) || Tile.isHazard(fl) ? th.getFloor() : fl;
    }

    private void placeHazards() {
        int[][] specs = {{(int) (20 * th.getFireDensity()), Tile.FIRE}, {(int) (16 * th.getToxicDensity()), Tile.TOXIC}};
        for (int[] spec : specs) for (int k = 0; k < spec[0]; k++) {
            int cx = 3 + r.nextInt(W - 6), cy = 3 + r.nextInt(H - 6), rad = 1 + r.nextInt(2);
            boolean any = false;
            for (int dy = -rad; dy <= rad; dy++) for (int dx = -rad; dx <= rad; dx++) {
                int x = cx + dx, y = cy + dy;
                if (!m.isSolid(x, y) && dx * dx + dy * dy <= rad * rad && r.nextInt(3) != 0) { m.tiles[y * W + x] = spec[1]; any = true; }
            }
            if (any) {
                boolean fire = spec[1] == Tile.FIRE;
                m.lights.add(new MapLight(cx * 32 + 16, cy * 32 + 16, fire ? 170 : 110, fire ? MapLight.Style.PULSE : MapLight.Style.STEADY, fire ? 1 : 2, true));
            }
        }
    }

    /** Hiding places next to lockers, cabinets, shelves and graves: walking past may trigger an ambush. */
    protected void collectAmbushSpots() {
        List<int[]> spots = new ArrayList<>();
        for (int y = 2; y < H - 2; y++) for (int x = 2; x < W - 2; x++) {
            int t = m.getTile(x, y);
            if (t != Tile.LOCKER && t != Tile.CABINET && t != Tile.SHELF && t != Tile.TOMB && t != Tile.WALL_NITSO && t != Tile.MANNEQUIN) continue;
            int[][] n = {{x + 1, y}, {x - 1, y}, {x, y + 1}, {x, y - 1}};
            for (int[] c : n) if (m.isReachableTile(c[0], c[1]) && !m.isSolid(c[0], c[1])) { spots.add(c); break; }
        }
        java.util.Collections.shuffle(spots, r);
        List<int[]> chosen = new ArrayList<>();
        for (int[] s : spots) {
            boolean far = Math.abs(s[0] - m.spawnTx) + Math.abs(s[1] - m.spawnTy) > 14;
            for (int[] c : chosen) if (Math.abs(c[0] - s[0]) + Math.abs(c[1] - s[1]) < 9) far = false;
            if (far) chosen.add(s);
            if (chosen.size() >= 14) break;
        }
        for (int[] c : chosen) m.ambush.add(new float[]{c[0] * 32 + 16, c[1] * 32 + 16});
    }

    // ------------------------------------------------------------------ building helpers for subclasses
    protected final boolean inside(int x, int y) { return x > 0 && y > 0 && x < W - 1 && y < H - 1; }
    /** Places any tile, remembering the ground under solids. */
    protected final void set(int x, int y, int v) {
        if (!inside(x, y)) return;
        int i = y * W + x;
        if (Tile.isSolid(v) && !Tile.isSolid(m.tiles[i])) m.under[i] = m.tiles[i];
        m.tiles[i] = v;
    }
    private void force(int x, int y, int v) {
        int i = y * W + x;
        if (!Tile.isSolid(m.tiles[i])) m.under[i] = m.tiles[i];
        m.tiles[i] = v;
    }
    protected final int get(int x, int y) { return m.getTile(x, y); }
    protected final boolean free(int x, int y) { return inside(x, y) && !Tile.isSolid(m.getTile(x, y)); }
    /** Fills a rectangle with a ground tile (removes anything solid). */
    protected final void ground(int x0, int y0, int x1, int y1, int tile) {
        for (int y = Math.max(1, y0); y <= Math.min(H - 2, y1); y++) for (int x = Math.max(1, x0); x <= Math.min(W - 2, x1); x++) m.tiles[y * W + x] = tile;
    }
    /** A walled room: walls on the outline, floor inside. Walls already present are kept. */
    protected final void room(int x0, int y0, int x1, int y1, int wall, int floor) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            if (!inside(x, y)) continue;
            if (x == x0 || x == x1 || y == y0 || y == y1) set(x, y, wall); else m.tiles[y * W + x] = floor;
        }
    }
    /** Opens a door of the given length in a wall, starting at (x,y), running horizontally or vertically. */
    protected final void door(int x, int y, int len, boolean horizontal, int floor) {
        for (int k = 0; k < len; k++) {
            int dx = horizontal ? x + k : x, dy = horizontal ? y : y + k;
            if (inside(dx, dy)) m.tiles[dy * W + dx] = floor;
        }
    }
    /** Places a prop only on free ground. */
    protected final boolean prop(int x, int y, int t) { if (!free(x, y)) return false; set(x, y, t); return true; }
    /** Randomly scatters props over a rectangle, keeping every prop surrounded by walkable tiles. */
    protected final void scatter(int x0, int y0, int x1, int y1, double chance, int... props) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++)
            if (r.nextDouble() < chance && inside(x, y) && m.isOpenArea(x, y)) set(x, y, props[r.nextInt(props.length)]);
    }
    protected final void addTree(int x, int y, int kind) {
        if (!free(x, y)) return;
        set(x, y, Tile.TREE);
        m.trees.add(new Tree(x * 32 + 16, y * 32 + 16, kind, r.nextInt(2), 0.85f + r.nextFloat() * 0.35f));
    }
    protected final boolean addCar(int x, int y, boolean horizontal, int color, boolean burnt) {
        int x2 = horizontal ? x + 1 : x, y2 = horizontal ? y : y + 1;
        if (!free(x, y) || !free(x2, y2)) return false;
        set(x, y, Tile.CAR); set(x2, y2, Tile.CAR);
        m.cars.add(new CarWreck(x, y, horizontal, color, burnt, r.nextBoolean()));
        return true;
    }
    protected final void light(int tx, int ty, float radius, MapLight.Style style, int color, boolean glow) {
        m.lights.add(new MapLight(tx * 32 + 16, ty * 32 + 16, radius, style, color, glow));
    }
    protected final void lamp(int tx, int ty) { m.lamps.add(new int[]{tx, ty}); }
    protected final void decor(int type, int x0, int y0, int x1, int y1) { m.decor.add(new int[]{type, x0, y0, x1, y1}); }
    protected final void candle(int tx, int ty) {
        m.candles.add(new int[]{tx, ty});
        if (r.nextInt(2) == 0) light(tx, ty, 70 + r.nextInt(30), MapLight.Style.FLICKER, 1, true);
    }
    protected final MapLight.Style flicker(int oneIn) { return r.nextInt(oneIn) == 0 ? MapLight.Style.FLICKER : MapLight.Style.STEADY; }
    protected final int ri(int lo, int hi) { return lo + r.nextInt(Math.max(1, hi - lo + 1)); }
}
