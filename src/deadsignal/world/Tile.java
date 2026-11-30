package deadsignal.world;

/**
 * Tile ids. Ground tiles are below {@link #GROUND_COUNT}; everything from 40 up is solid.
 * "Low" props (chairs, tombs, beds...) block walking but bullets fly over them.
 */
public final class Tile {
    // ground
    public static final int GRASS = 0, DIRT = 1, ROAD = 2, LINE_H = 3, LINE_V = 4, WALK = 5, WOOD = 6, WTILE = 7, METAL = 8, CONC = 9,
            SEWER = 10, WATER = 11, ASH = 12, FIRE = 13, TOXIC = 14, RUBBLE = 15, CARPET = 16, COURT = 17, MARBLE = 18, SOIL = 19,
            GRAVEL = 20, CLASSROOM = 21, STONE = 22, GROUND_COUNT = 23;
    // walls
    public static final int WALL_BRICK = 40, WALL_WHITE = 41, WALL_STEEL = 42, WALL_SEWER = 43, WALL_BURNT = 49,
            WALL_SCHOOL = 54, WALL_STONE = 55, WALL_GLASS = 56, WALL_NITSO = 57, WALL_MALL = 58, WALL_BOARD = 59;
    // props
    public static final int SANDBAG = 44, FENCE = 45, CRATE = 46, BARREL = 47, TANK = 48, TREE = 50, CAR = 51, ROCK = 52, DESK = 53,
            SCHOOL_CHAIR = 60, FLAGPOLE = 61, HOOP = 62, LOCKER = 63, SHELF = 64, MANNEQUIN = 65, PLANTER = 66, FOUNTAIN = 67,
            FOOD_TABLE = 68, KIOSK = 69, BED = 70, GURNEY = 71, OP_TABLE = 72, CABINET = 73, TOMB = 74, CROSS = 75, PEW = 76,
            ALTAR = 77, SEAT = 78, GAS_TANK = 79, WHEELCHAIR = 80, ESCALATOR = 81, COUNTER = 82, TENT = 83, BLEACHER = 84;

    private Tile() { }

    public static boolean isSolid(int t) { return t >= 40; }
    public static boolean isWall(int t) {
        return t == WALL_BRICK || t == WALL_WHITE || t == WALL_STEEL || t == WALL_SEWER || t == WALL_BURNT
                || t == WALL_SCHOOL || t == WALL_STONE || t == WALL_GLASS || t == WALL_NITSO || t == WALL_MALL || t == WALL_BOARD;
    }
    /** Low furniture and graves: they block movement, but shots and line of sight pass over them. */
    public static boolean isLow(int t) {
        switch (t) {
            case FENCE: case DESK: case SCHOOL_CHAIR: case FOOD_TABLE: case BED: case GURNEY: case OP_TABLE: case TOMB: case PEW:
            case SEAT: case WHEELCHAIR: case COUNTER: case PLANTER: case FOUNTAIN: case BLEACHER: case SANDBAG:
                return true;
            default:
                return false;
        }
    }
    public static boolean blocksShots(int t) { return isSolid(t) && !isLow(t); }
    /** Gas tanks explode when shot. */
    public static boolean isExplosive(int t) { return t == GAS_TANK; }
    public static boolean isAnimated(int t) { return t == WATER || t == FIRE || t == TOXIC; }
    public static boolean isHazard(int t) { return t == FIRE || t == TOXIC; }
}
