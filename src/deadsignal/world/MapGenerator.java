package deadsignal.world;

/** Facade: asks the theme for its layout and retries with new seeds until a well-connected map comes out. */
final class MapGenerator {
    private MapGenerator() { }

    static GameMap generate(Theme th, long seed) {
        for (int a = 0; a < 14; a++) {
            GameMap m = th.createLayout().build(th, seed + a * 7919L, a == 13);
            if (m != null) return m;
        }
        throw new IllegalStateException("map generation failed");
    }
}
