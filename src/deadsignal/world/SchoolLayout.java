package deadsignal.world;

/**
 * Chapter 1 - Colegio de San Isidro. Classroom wings with open-air corridors, a quadrangle with a
 * basketball court and flagpole, a library, a science lab, a canteen, the chapel and the bus lot.
 */
final class SchoolLayout extends MapLayout {
    private static final int WALL = Tile.WALL_SCHOOL;
    private final java.util.List<int[]> rooms = new java.util.ArrayList<>();

    @Override
    protected void buildStructures() {
        // walkways
        ground(2, 16, 77, 17, Tile.CONC); ground(2, 46, 77, 47, Tile.CONC);
        ground(22, 2, 23, 61, Tile.CONC); ground(55, 2, 56, 61, Tile.CONC);
        buildingA();
        buildingB();
        library();
        scienceLab();
        quadrangle();
        chapel();
        canteen();
        busLot();
    }

    /** West wing: the clinic (where the story starts) and four classrooms, corridor on the east side. */
    private void buildingA() {
        int[] ys = {2, 10, 18, 26, 35, 44};
        ground(18, 2, 20, 44, Tile.CONC);
        for (int k = 0; k + 1 < ys.length; k++) {
            int y0 = ys[k], y1 = ys[k + 1];
            room(2, y0, 17, y1, WALL, Tile.CLASSROOM);
            door(17, (y0 + y1) / 2, 2, false, Tile.CLASSROOM);
            if (k == 0) clinic(2, y0, 17, y1); else classroomFacingNorth(2, y0, 17, y1);
            rooms.add(new int[]{2, y0, 17, y1});
        }
        for (int y = 3; y < 44; y += 4) if (y != 16 && y != 17) set(20, y, WALL);       // corridor pillars
    }

    private void clinic(int x0, int y0, int x1, int y1) {
        for (int y = y0 + 2; y < y1 - 1; y += 2) prop(x0 + 2, y, Tile.BED);
        prop(x1 - 2, y0 + 1, Tile.CABINET); prop(x1 - 4, y0 + 1, Tile.CABINET);
        prop(x0 + 7, y0 + 4, Tile.DESK);
        prop(x0 + 10, y1 - 2, Tile.WHEELCHAIR);
    }

    private void classroomFacingNorth(int x0, int y0, int x1, int y1) {
        for (int x = x0 + 4; x <= x0 + 10; x++) if (get(x, y0) == WALL) set(x, y0, Tile.WALL_BOARD);
        prop(x0 + 7, y0 + 2, Tile.DESK);
        for (int y = y0 + 4; y <= y1 - 2; y += 2) for (int x = x0 + 2; x <= x1 - 3; x += 2)
            if (x != x0 + 8 && r.nextInt(9) > 0) prop(x, y, Tile.SCHOOL_CHAIR);
        if (r.nextBoolean()) prop(x1 - 1, y1 - 1, Tile.LOCKER);
    }

    /** North wing: classrooms + faculty room, corridor on the south side. */
    private void buildingB() {
        int[] xs = {25, 34, 44, 53};
        ground(25, 12, 53, 14, Tile.CONC);
        for (int k = 0; k + 1 < xs.length; k++) {
            int x0 = xs[k], x1 = xs[k + 1];
            room(x0, 2, x1, 11, WALL, Tile.CLASSROOM);
            door((x0 + x1) / 2, 11, 2, true, Tile.CLASSROOM);
            if (k == 1) {                                   // faculty room
                for (int x = x0 + 2; x <= x1 - 2; x += 3) { prop(x, 4, Tile.DESK); prop(x, 7, Tile.DESK); }
                for (int x = x0 + 1; x < x1; x += 2) prop(x, 3, Tile.LOCKER);
            } else {
                for (int y = 4; y <= 8; y++) if (get(x0, y) == WALL) set(x0, y, Tile.WALL_BOARD);
                prop(x0 + 2, 6, Tile.DESK);
                for (int x = x0 + 4; x <= x1 - 2; x += 2) for (int y = 3; y <= 9; y += 2) if (r.nextInt(8) > 0) prop(x, y, Tile.SCHOOL_CHAIR);
            }
            rooms.add(new int[]{x0, 2, x1, 11});
        }
        for (int x = 26; x < 53; x += 4) set(x, 14, WALL);
    }

    private void library() {
        room(58, 2, 77, 18, WALL, Tile.WOOD);
        door(58, 8, 2, false, Tile.WOOD); door(66, 18, 2, true, Tile.WOOD);
        for (int x = 61; x <= 74; x += 3) for (int y = 4; y <= 13; y++) if (y != 9) prop(x, y, Tile.SHELF);
        for (int x = 62; x <= 72; x += 5) prop(x, 16, Tile.DESK);
        rooms.add(new int[]{58, 2, 77, 18});
    }

    private void scienceLab() {
        room(58, 18, 77, 30, WALL, Tile.WTILE);
        door(58, 24, 2, false, Tile.WTILE); door(66, 18, 2, true, Tile.WOOD);
        for (int y = 21; y <= 27; y += 3) for (int x = 61; x <= 72; x++) if (x != 66 && x != 67) prop(x, y, Tile.DESK);
        for (int y = 20; y <= 28; y += 2) prop(76, y, Tile.CABINET);
        prop(60, 29, Tile.GAS_TANK); prop(75, 29, Tile.GAS_TANK);
        rooms.add(new int[]{58, 18, 77, 30});
    }

    private void quadrangle() {
        ground(25, 19, 53, 44, Tile.CONC);
        ground(29, 26, 49, 37, Tile.COURT);
        decor(DECOR_COURT, 29, 26, 49, 37);
        set(29, 31, Tile.HOOP); set(49, 31, Tile.HOOP);
        set(39, 21, Tile.FLAGPOLE); set(37, 21, Tile.PLANTER); set(41, 21, Tile.PLANTER);
        for (int x = 31; x <= 47; x++) if (x < 38 || x > 40) { set(x, 24, Tile.BLEACHER); set(x, 40, Tile.BLEACHER); }
        for (int x = 27; x <= 51; x += 6) { set(x, 43, Tile.SEAT); }
    }

    private void chapel() {
        room(58, 34, 77, 58, Tile.WALL_STONE, Tile.STONE);
        door(58, 50, 2, false, Tile.STONE); door(66, 58, 3, true, Tile.STONE); door(58, 40, 2, false, Tile.STONE);
        decor(DECOR_RUNNER, 67, 39, 68, 57);
        for (int y = 42; y <= 54; y += 2) { for (int x = 61; x <= 65; x++) set(x, y, Tile.PEW); for (int x = 70; x <= 74; x++) set(x, y, Tile.PEW); }
        set(67, 37, Tile.ALTAR); set(68, 37, Tile.ALTAR);
        candle(65, 36); candle(70, 36); candle(66, 38); candle(69, 38);
        rooms.add(new int[]{58, 34, 77, 58});
    }

    private void canteen() {
        room(2, 48, 20, 61, WALL, Tile.WTILE);
        door(8, 48, 3, true, Tile.WTILE); door(20, 53, 2, false, Tile.WTILE);
        for (int y = 51; y <= 59; y += 3) for (int x = 4; x <= 14; x += 3) prop(x, y, Tile.FOOD_TABLE);
        for (int y = 50; y <= 59; y++) if (y != 53 && y != 54) prop(17, y, Tile.COUNTER);
        prop(19, 50, Tile.GAS_TANK); prop(19, 59, Tile.GAS_TANK);
        rooms.add(new int[]{2, 48, 20, 61});
    }

    private void busLot() {
        ground(25, 50, 53, 61, Tile.ROAD);
        decor(DECOR_PARKING, 25, 50, 53, 61);
        for (int x = 27; x <= 49; x += 4) if (r.nextInt(4) > 0) addCar(x, 51, false, r.nextInt(th.carColorCount()), r.nextInt(5) == 0);
        for (int x = 27; x <= 49; x += 4) if (r.nextInt(3) == 0) addCar(x, 58, false, r.nextInt(th.carColorCount()), r.nextInt(4) == 0);
    }

    @Override
    protected void decorate() {
        for (int y = 2; y < H - 2; y++) for (int x = 2; x < W - 2; x++) {
            int t = get(x, y);
            if ((t == Tile.GRASS || t == Tile.DIRT) && r.nextDouble() < 0.045 && m.isOpenArea(x, y)) addTree(x, y, 0);
        }
        int extra = 0;
        for (int k = 0; k < 200 && extra < 6; k++) {
            int x = ri(25, 53), y = ri(19, 44);
            if (get(x, y) == Tile.CONC && m.isOpenArea(x, y)) { set(x, y, r.nextBoolean() ? Tile.SCHOOL_CHAIR : Tile.CRATE); extra++; }
        }
    }

    @Override protected int[] spawnTarget() { return new int[]{9, 6}; }

    @Override
    protected void placeLights() {
        for (int x = 4; x < W - 3; x += 7) for (int y : new int[]{15, 18, 45, 48}) if (free(x, y)) { lamp(x, y); light(x, y, 150, flicker(5), 0, false); }
        for (int[] rm : rooms) {
            int cx = (rm[0] + rm[2]) / 2, cy = (rm[1] + rm[3]) / 2;
            light(cx, cy, 125, flicker(2), 8, true);
        }
        light(33, 31, 200, MapLight.Style.STEADY, 8, false); light(45, 31, 200, flicker(3), 8, false);
        light(39, 22, 90, MapLight.Style.PULSE, 7, true);
    }
}
