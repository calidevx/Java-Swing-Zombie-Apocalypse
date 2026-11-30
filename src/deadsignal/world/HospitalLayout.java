package deadsignal.world;

import java.util.ArrayList;
import java.util.List;

/**
 * Chapter 3 - San Rafael General Hospital. A grid of long corridors with wards, ICU, operating
 * rooms, the morgue, a chapel, nurse stations and the ER waiting area beside the ambulance bay.
 */
final class HospitalLayout extends MapLayout {
    private static final int WALL = Tile.WALL_WHITE;
    private static final int[] CORRIDOR_Y = {14, 31, 48}, CORRIDOR_X = {13, 38, 62};
    private enum Room { WARD, WARD2, ICU, OPERATING, MORGUE, WAITING, NURSES, CHAPEL, STORAGE }
    private final List<int[]> rooms = new ArrayList<>();
    private final List<int[]> doors = new ArrayList<>();

    @Override protected void layoutGround() { }

    private static boolean corridorRow(int y) { for (int c : CORRIDOR_Y) if (y >= c && y <= c + 2) return true; return false; }
    private static boolean corridorCol(int x) { for (int c : CORRIDOR_X) if (x >= c && x <= c + 2) return true; return false; }

    @Override
    protected void buildStructures() {
        int[][] xr = {{1, 12}, {16, 37}, {41, 61}, {65, 78}}, yr = {{1, 13}, {17, 30}, {34, 47}, {51, 62}};
        List<Room> plan = new ArrayList<>();
        plan.add(Room.MORGUE); plan.add(Room.OPERATING); plan.add(Room.CHAPEL); plan.add(Room.ICU); plan.add(Room.NURSES); plan.add(Room.STORAGE);
        Room[] common = {Room.WARD, Room.WARD2, Room.WARD, Room.ICU, Room.STORAGE, Room.NURSES, Room.OPERATING};
        while (plan.size() < 40) plan.add(common[r.nextInt(common.length)]);
        java.util.Collections.shuffle(plan.subList(0, 20), r);
        int next = 0;
        for (int[] bx : xr) for (int[] by : yr) {
            if (bx[0] == 1 && by[0] == 51) { ambulanceBay(bx[0], by[0], bx[1], by[1]); continue; }
            if (bx[0] == 16 && by[0] == 51) { makeRoom(Room.WAITING, bx[0], by[0], bx[1], by[1]); continue; }
            int w = bx[1] - bx[0];
            int parts = w >= 24 ? 3 : w >= 16 ? 2 : 1;
            int x = bx[0];
            for (int p = 0; p < parts; p++) {
                int x1 = p == parts - 1 ? bx[1] : x + w / parts;
                makeRoom(plan.get(next++ % plan.size()), x, by[0], x1, by[1]);
                x = x1;
            }
        }
        // corridor clutter and blood trails
        for (int k = 0, placed = 0; k < 600 && placed < 22; k++) {
            int x = ri(2, W - 3), y = ri(2, H - 3);
            if ((corridorRow(y) || corridorCol(x)) && m.isOpenArea(x, y) && !(corridorRow(y) && corridorCol(x))) {
                int[] clutter = {Tile.WHEELCHAIR, Tile.GURNEY, Tile.GURNEY, Tile.GAS_TANK, Tile.CABINET};
                set(x, y, clutter[r.nextInt(clutter.length)]);
                placed++;
            }
        }
        for (int k = 0; k < 6; k++) {
            int c = CORRIDOR_Y[r.nextInt(3)] + 1, x0 = ri(2, 50);
            decor(DECOR_TRAIL, x0, c, x0 + ri(6, 16), c);
        }
    }

    private void ambulanceBay(int x0, int y0, int x1, int y1) {
        ground(x0, y0, x1, y1, Tile.ROAD);
        decor(DECOR_ZEBRA, x0 + 1, y0 + 1, x1 - 1, y0 + 2);
        addCar(x0 + 2, y0 + 5, true, 0, false);
        addCar(x0 + 7, y0 + 9, true, 1, r.nextBoolean());
    }

    private void makeRoom(Room type, int x0, int y0, int x1, int y1) {
        int floor = type == Room.MORGUE || type == Room.OPERATING ? Tile.METAL : type == Room.CHAPEL ? Tile.WOOD : Tile.WTILE;
        room(x0, y0, x1, y1, WALL, floor);
        doors.clear();
        int cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
        if (corridorRow(y1 + 1)) addDoor(cx - 1, y1, true, floor);
        if (corridorRow(y0 - 1)) addDoor(cx, y0, true, floor);
        if (doors.isEmpty() && corridorCol(x1 + 1)) addDoor(x1, cy, false, floor);
        if (doors.isEmpty() && corridorCol(x0 - 1)) addDoor(x0, cy, false, floor);
        if (doors.isEmpty()) addDoor(x1, cy, false, floor);
        furnish(type, x0 + 1, y0 + 1, x1 - 1, y1 - 1);
        rooms.add(new int[]{x0, y0, x1, y1, type.ordinal()});
    }

    private void addDoor(int x, int y, boolean horizontal, int floor) {
        door(x, y, 2, horizontal, floor);
        doors.add(new int[]{x, y}); doors.add(new int[]{horizontal ? x + 1 : x, horizontal ? y : y + 1});
    }

    private boolean nearDoor(int x, int y) {
        for (int[] d : doors) if (Math.abs(d[0] - x) <= 1 && Math.abs(d[1] - y) <= 1) return true;
        return false;
    }

    private void put(int x, int y, int t) { if (!nearDoor(x, y)) prop(x, y, t); }

    private void furnish(Room type, int x0, int y0, int x1, int y1) {
        switch (type) {
            case WARD:
                for (int y = y0 + 1; y <= y1 - 1; y += 2) { put(x0, y, Tile.BED); put(x1, y, Tile.BED); if (r.nextInt(3) == 0) put(x0 + 1, y, Tile.CABINET); }
                if (r.nextBoolean()) put((x0 + x1) / 2, (y0 + y1) / 2, Tile.GURNEY);
                break;
            case WARD2:
                for (int y = y0 + 1; y <= y1 - 1; y += 3) for (int x = x0 + 1; x <= x1 - 1; x += 3) put(x, y, Tile.BED);
                put(x1, y0, Tile.CABINET);
                break;
            case ICU:
                for (int x = x0 + 1; x <= x1 - 1; x += 3) { put(x, (y0 + y1) / 2, Tile.BED); put(x, y0, Tile.CABINET); }
                put(x1, y1, Tile.GAS_TANK);
                break;
            case OPERATING: {
                int cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
                put(cx, cy, Tile.OP_TABLE);
                put(x0, y0, Tile.CABINET); put(x1, y0, Tile.CABINET); put(x0, y1, Tile.GAS_TANK); put(x1, y1, Tile.CABINET);
                put(cx + 2, cy, Tile.GURNEY);
                break;
            }
            case MORGUE:
                for (int y = y0; y <= y1; y++) { put(x0, y, Tile.CABINET); put(x1, y, Tile.CABINET); }
                for (int y = y0 + 2; y <= y1 - 2; y += 3) for (int x = x0 + 2; x <= x1 - 2; x += 3) put(x, y, Tile.GURNEY);
                break;
            case WAITING:
                for (int y = y0 + 2; y <= y1 - 2; y += 2) for (int x = x0 + 2; x <= x1 - 2; x++) if ((x - x0) % 6 != 0) put(x, y, Tile.SEAT);
                put(x0 + 1, y0, Tile.COUNTER); put(x0 + 2, y0, Tile.COUNTER); put(x0 + 3, y0, Tile.COUNTER);
                break;
            case NURSES:
                for (int x = x0 + 2; x <= x1 - 2; x++) put(x, (y0 + y1) / 2, Tile.COUNTER);
                for (int x = x0; x <= x1; x += 2) put(x, y0, Tile.CABINET);
                break;
            case CHAPEL: {
                int cx = (x0 + x1) / 2;
                put(cx, y0, Tile.ALTAR);
                candle(cx - 1, y0); candle(cx + 1, y0);
                for (int y = y0 + 3; y <= y1 - 1; y += 2) for (int x = x0 + 1; x <= x1 - 1; x++) if (Math.abs(x - cx) > 1) put(x, y, Tile.PEW);
                break;
            }
            default:
                for (int x = x0 + 1; x <= x1 - 1; x += 2) for (int y = y0; y <= y1 - 2; y++) put(x, y, Tile.SHELF);
                put(x1, y1, Tile.GAS_TANK);
        }
    }

    @Override protected int[] spawnTarget() { return new int[]{6, 55}; }

    @Override
    protected void placeLights() {
        for (int c : CORRIDOR_Y) for (int x = 4; x < W - 2; x += 6) light(x, c + 1, 115, flicker(2), 8, true);
        for (int c : CORRIDOR_X) for (int y = 4; y < H - 2; y += 6) if (!corridorRow(y)) light(c + 1, y, 115, flicker(2), 8, true);
        for (int cx : CORRIDOR_X) for (int cy : CORRIDOR_Y) light(cx + 1, cy + 1, 80, MapLight.Style.PULSE, 7, true);
        for (int[] rm : rooms) {
            if (r.nextInt(3) == 0) continue;                  // some rooms stay pitch black
            Room t = Room.values()[rm[4]];
            int color = t == Room.MORGUE ? 5 : t == Room.CHAPEL ? 1 : t == Room.OPERATING ? 3 : 8;
            light((rm[0] + rm[2]) / 2, (rm[1] + rm[3]) / 2, t == Room.OPERATING ? 150 : 105, t == Room.CHAPEL ? MapLight.Style.PULSE : flicker(2), color, true);
        }
        lamp(4, 53); light(4, 53, 160, MapLight.Style.STEADY, 0, false);
        light(9, 60, 120, MapLight.Style.PULSE, 7, true);
    }
}
