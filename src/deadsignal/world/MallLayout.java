package deadsignal.world;

/**
 * Chapter 2 - Gran Plaza Mall. A parking lot, a glass facade, concourses lined with looted
 * stores (clothes, groceries, gadgets, pharmacy), a fountain atrium, escalators and a food court.
 */
final class MallLayout extends MapLayout {
    private static final int WALL = Tile.WALL_MALL, GLASS = Tile.WALL_GLASS;
    private enum Store { CLOTHES, GROCERY, GADGETS, PHARMACY, LOOTED, BOOKS }
    private final java.util.List<int[]> stores = new java.util.ArrayList<>();

    @Override protected void layoutGround() { }

    @Override
    protected void buildStructures() {
        // parking lot + facade
        ground(1, 1, 13, 62, Tile.ROAD);
        decor(DECOR_PARKING, 1, 1, 13, 62);
        for (int y = 3; y < 61; y += 3) for (int x : new int[]{2, 9}) if (r.nextInt(3) > 0) addCar(x, y, true, r.nextInt(th.carColorCount()), r.nextInt(6) == 0);
        for (int y = 1; y <= 62; y++) set(14, y, GLASS);
        for (int y : new int[]{9, 30, 50}) door(14, y, 3, false, Tile.MARBLE);
        // the stores
        storeRow(17, 43, 1, 10, true);
        storeRow(17, 43, 18, 28, true);
        storeRow(17, 43, 35, 45, false);
        storeRow(17, 43, 52, 62, false);
        storeRow(50, 78, 35, 45, false);
        storeRow(50, 78, 52, 62, false);
        foodCourt(50, 1, 78, 28);
        atrium();
        for (int k = 0; k < 6; k++) { int x = ri(18, 76), y = ri(30, 33); if (m.isOpenArea(x, y) && (x < 43 || x > 50)) set(x, y, r.nextBoolean() ? Tile.KIOSK : Tile.PLANTER); }
        for (int y = 3; y < 60; y += 6) { prop(46, y, Tile.PLANTER); }
    }

    /** A row of stores between x0..x1, rows y0..y1. Fronts face up (frontTop) or down. */
    private void storeRow(int x0, int x1, int y0, int y1, boolean frontBottom) {
        int x = x0;
        while (x < x1 - 5) {
            int w = Math.min(x1 - x, 7 + r.nextInt(4));
            if (x1 - (x + w) < 6) w = x1 - x;
            room(x, y0, x + w, y1, WALL, r.nextInt(4) == 0 ? Tile.CARPET : Tile.MARBLE);
            int fy = frontBottom ? y1 : y0;
            for (int k = x + 1; k < x + w; k++) set(k, fy, GLASS);
            int dw = 2 + r.nextInt(2), dx = x + 1 + r.nextInt(Math.max(1, w - dw - 1));
            door(dx, fy, dw, true, get(x + 1, (y0 + y1) / 2));
            furnish(Store.values()[r.nextInt(Store.values().length)], x + 1, y0 + 1, x + w - 1, y1 - 1, frontBottom);
            stores.add(new int[]{x, y0, x + w, y1, frontBottom ? y1 + 1 : y0 - 1});
            x += w;
        }
    }

    private void furnish(Store s, int x0, int y0, int x1, int y1, boolean frontBottom) {
        int back = frontBottom ? y0 : y1, inner0 = frontBottom ? y0 + 2 : y0 + 1, inner1 = frontBottom ? y1 - 1 : y1 - 2;
        switch (s) {
            case CLOTHES:
                scatter(x0 + 1, inner0, x1 - 1, inner1, 0.22, Tile.MANNEQUIN, Tile.SHELF);
                break;
            case GROCERY: case BOOKS:
                for (int x = x0 + 1; x <= x1 - 1; x += 2) for (int y = inner0; y <= inner1 - 1; y++) prop(x, y, Tile.SHELF);
                break;
            case GADGETS:
                for (int x = x0 + 1; x <= x1 - 1; x++) prop(x, back, Tile.SHELF);
                for (int x = x0 + 2; x <= x1 - 2; x++) prop(x, frontBottom ? y0 + 3 : y1 - 3, Tile.COUNTER);
                break;
            case PHARMACY:
                for (int x = x0; x <= x1; x++) prop(x, back, Tile.CABINET);
                for (int x = x0 + 1; x <= x1 - 1; x++) prop(x, frontBottom ? y0 + 2 : y1 - 2, Tile.COUNTER);
                break;
            default:
                scatter(x0, y0, x1, y1, 0.12, Tile.CRATE, Tile.SHELF, Tile.GAS_TANK);
        }
    }

    private void foodCourt(int x0, int y0, int x1, int y1) {
        room(x0, y0, x1, y1, WALL, Tile.WTILE);
        door(x0, 12, 3, false, Tile.WTILE); door(x0 + 10, y1, 4, true, Tile.WTILE); door(x1 - 8, y1, 3, true, Tile.WTILE);
        for (int x = x0 + 2; x < x1 - 1; x += 3) { prop(x, y0 + 1, Tile.KIOSK); }
        for (int x = x0 + 1; x < x1; x += 2) if (r.nextInt(3) == 0) prop(x, y0 + 2, Tile.GAS_TANK);
        for (int y = y0 + 6; y <= y1 - 3; y += 3) for (int x = x0 + 3; x <= x1 - 3; x += 3) if (r.nextInt(6) > 0) prop(x, y, Tile.FOOD_TABLE);
        stores.add(new int[]{x0, y0, x1, y1, y1 + 1});
    }

    private void atrium() {
        ground(43, 28, 50, 35, Tile.MARBLE);
        set(46, 31, Tile.FOUNTAIN); set(47, 31, Tile.FOUNTAIN); set(46, 32, Tile.FOUNTAIN); set(47, 32, Tile.FOUNTAIN);
        for (int x = 22; x <= 27; x++) { set(x, 31, Tile.ESCALATOR); set(x, 32, Tile.ESCALATOR); }
        for (int x = 64; x <= 69; x++) { set(x, 31, Tile.ESCALATOR); set(x, 32, Tile.ESCALATOR); }
        decor(DECOR_RUNNER, 15, 31, 42, 32);
    }

    @Override protected int[] spawnTarget() { return new int[]{6, 5}; }

    @Override
    protected void placeLights() {
        for (int y = 4; y < H - 3; y += 8) { lamp(6, y); light(6, y, 170, flicker(4), 0, false); }
        for (int[] s : stores) {
            int cx = (s[0] + s[2]) / 2, cy = (s[1] + s[3]) / 2;
            light(cx, cy, 120, flicker(2), r.nextInt(4) == 0 ? 7 : 8, true);
            int[] neon = {4, 5, 6};
            if (free(cx, s[4]) && r.nextInt(3) > 0) light(cx, s[4], 70, MapLight.Style.FLICKER, neon[r.nextInt(neon.length)], true);
        }
        for (int x = 18; x < W - 2; x += 8) light(x, 31, 150, flicker(3), 8, false);
        light(46, 31, 120, MapLight.Style.PULSE, 5, true);
    }
}
