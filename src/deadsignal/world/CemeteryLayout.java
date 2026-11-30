package deadsignal.world;

/**
 * Final chapter - the old San Isidro church and the cemetery behind it: pews and altar, rows of
 * tombs and crosses, mausoleums, walls of apartment-style "nitso" tombs, dead trees and candles
 * left burning from the last Undas.
 */
final class CemeteryLayout extends MapLayout {
    private static final int STONE_WALL = Tile.WALL_STONE;

    @Override
    protected void buildStructures() {
        // gravel paths
        ground(1, 30, 78, 32, Tile.GRAVEL); ground(38, 23, 41, 62, Tile.GRAVEL);
        ground(1, 59, 78, 60, Tile.GRAVEL); ground(3, 25, 4, 60, Tile.GRAVEL); ground(74, 25, 75, 60, Tile.GRAVEL);
        church();
        tombField(4, 3, 21, 27);
        tombField(58, 3, 76, 27);
        tombField(6, 35, 35, 56);
        mausoleum(9, 40); mausoleum(24, 47); mausoleum(62, 6);
        nitsoWalls(44, 35, 72, 56);
    }

    private void church() {
        room(24, 1, 55, 23, STONE_WALL, Tile.STONE);
        door(38, 23, 4, true, Tile.STONE); door(24, 16, 2, false, Tile.STONE); door(55, 16, 2, false, Tile.STONE);
        decor(DECOR_RUNNER, 39, 4, 40, 22);
        for (int x = 38; x <= 41; x++) set(x, 3, Tile.ALTAR);
        candle(37, 3); candle(42, 3); candle(36, 5); candle(43, 5); candle(39, 5);
        for (int y = 8; y <= 20; y += 2) { for (int x = 27; x <= 36; x++) set(x, y, Tile.PEW); for (int x = 43; x <= 52; x++) set(x, y, Tile.PEW); }
        set(26, 3, Tile.CABINET); set(53, 3, Tile.CABINET);
    }

    private void tombField(int x0, int y0, int x1, int y1) {
        for (int y = y0 + 1; y <= y1 - 1; y += 3) for (int x = x0 + 1; x <= x1 - 1; x += 2) {
            if (r.nextInt(7) == 0 || !free(x, y)) continue;
            set(x, y, r.nextInt(6) == 0 ? Tile.CROSS : Tile.TOMB);
            if (r.nextInt(5) == 0 && free(x, y + 1)) candle(x, y + 1);
        }
    }

    private void mausoleum(int x, int y) {
        room(x, y, x + 5, y + 4, STONE_WALL, Tile.STONE);
        door(x + 2, y + 4, 2, true, Tile.STONE);
        set(x + 2, y + 1, Tile.TOMB); set(x + 3, y + 1, Tile.TOMB);
        candle(x + 1, y + 2);
    }

    private void nitsoWalls(int x0, int y0, int x1, int y1) {
        for (int y = y0 + 1; y <= y1; y += 5) for (int x = x0; x <= x1; x++) {
            if ((x - x0) % 8 >= 6) continue;                        // gaps to walk through
            set(x, y, Tile.WALL_NITSO);
            if (r.nextInt(6) == 0 && free(x, y + 1)) candle(x, y + 1);
        }
    }

    @Override
    protected void decorate() {
        for (int y = 2; y < H - 2; y++) for (int x = 2; x < W - 2; x++) {
            int t = get(x, y);
            if ((t == Tile.SOIL || t == Tile.GRASS) && r.nextDouble() < 0.02 && m.isOpenArea(x, y)) addTree(x, y, 2);
        }
    }

    @Override protected int[] spawnTarget() { return new int[]{6, 60}; }

    @Override
    protected void placeLights() {
        for (int x = 8; x < W - 4; x += 12) { lamp(x, 29); light(x, 29, 150, flicker(2), 0, false); }
        int[] glass = {4, 5, 6, 7};
        for (int y = 6; y <= 20; y += 7) { light(25, y, 90, MapLight.Style.PULSE, glass[r.nextInt(4)], true); light(54, y, 90, MapLight.Style.PULSE, glass[r.nextInt(4)], true); }
        light(39, 6, 130, MapLight.Style.PULSE, 1, true);
    }
}
