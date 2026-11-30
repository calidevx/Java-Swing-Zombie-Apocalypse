package deadsignal.world;

/**
 * Bonus stage - Teatro Dalisay. A grand auditorium (stage, dance floor, rows of seats), the lobby
 * with the box office, dressing rooms on one side and prop storage on the other, backstage above.
 */
final class TheaterLayout extends MapLayout {
    private static final int WALL = Tile.WALL_BRICK;

    @Override protected void layoutGround() { }

    @Override
    protected void buildStructures() {
        ground(15, 1, 17, 62, Tile.WOOD); ground(62, 1, 64, 62, Tile.WOOD);
        // lobby
        room(18, 53, 61, 62, WALL, Tile.CARPET);
        for (int x = 24; x <= 28; x++) set(x, 58, Tile.COUNTER);
        for (int x = 50; x <= 55; x++) set(x, 58, Tile.COUNTER);
        set(33, 56, Tile.PLANTER); set(46, 56, Tile.PLANTER); set(33, 60, Tile.PLANTER); set(46, 60, Tile.PLANTER);
        decor(DECOR_RUNNER, 39, 54, 40, 61);
        door(18, 57, 2, false, Tile.CARPET); door(61, 57, 2, false, Tile.CARPET);
        // backstage
        room(18, 1, 61, 13, WALL, Tile.WOOD);
        scatter(20, 3, 59, 10, 0.08, Tile.CRATE, Tile.LOCKER, Tile.CRATE, Tile.GAS_TANK);
        door(18, 6, 2, false, Tile.WOOD); door(61, 6, 2, false, Tile.WOOD);
        // auditorium
        room(18, 13, 61, 53, WALL, Tile.CARPET);
        ground(19, 14, 60, 21, Tile.WOOD);
        decor(DECOR_STAGE, 19, 14, 60, 21);
        for (int y = 31; y <= 51; y += 2) for (int x = 20; x <= 59; x++)
            if (!(x >= 27 && x <= 28) && !(x >= 39 && x <= 40) && !(x >= 51 && x <= 52)) set(x, y, Tile.SEAT);
        door(23, 53, 3, true, Tile.CARPET); door(38, 53, 4, true, Tile.CARPET); door(54, 53, 3, true, Tile.CARPET);
        door(18, 26, 2, false, Tile.CARPET); door(18, 45, 2, false, Tile.CARPET);
        door(61, 26, 2, false, Tile.CARPET); door(61, 45, 2, false, Tile.CARPET);
        door(21, 13, 2, true, Tile.WOOD); door(57, 13, 2, true, Tile.WOOD);
        // wings
        int[] ys = {1, 13, 26, 38, 51, 62};
        for (int k = 0; k + 1 < ys.length; k++) {
            int y0 = ys[k], y1 = ys[k + 1];
            room(1, y0, 14, y1, WALL, Tile.WOOD);
            door(14, (y0 + y1) / 2, 2, false, Tile.WOOD);
            for (int y = y0 + 1; y < y1; y += 2) prop(2, y, Tile.DESK);
            scatter(5, y0 + 1, 12, y1 - 1, 0.12, Tile.MANNEQUIN, Tile.LOCKER);
            room(65, y0, 78, y1, WALL, Tile.CONC);
            door(65, (y0 + y1) / 2, 2, false, Tile.CONC);
            scatter(67, y0 + 1, 77, y1 - 1, 0.18, Tile.CRATE, Tile.SHELF, Tile.CRATE, Tile.MANNEQUIN, Tile.GAS_TANK);
        }
    }

    @Override protected int[] spawnTarget() { return new int[]{22, 59}; }

    @Override
    protected void placeLights() {
        int[] palette = {4, 5, 6, 4, 5};
        for (int x = 22; x <= 58; x += 6) light(x, 17, 150, r.nextBoolean() ? MapLight.Style.PULSE : MapLight.Style.STEADY, palette[r.nextInt(palette.length)], true);
        for (int y = 24; y <= 50; y += 6) for (int x : new int[]{27, 39, 51}) light(x, y, 80, flicker(3), 1, true);
        light(30, 58, 160, MapLight.Style.STEADY, 0, true); light(48, 58, 160, flicker(2), 0, true);
        for (int y = 6; y < 60; y += 12) { light(7, y, 100, flicker(2), 6, true); light(71, y, 90, flicker(2), 8, true); }
        for (int x = 25; x <= 55; x += 10) light(x, 7, 90, flicker(2), 8, true);
    }
}
