package deadsignal.world;

import deadsignal.gfx.Weather;

import java.awt.Color;
import java.util.function.Supplier;

/**
 * Visual / generation settings for one environment. Fields are private and only
 * configured inside this class; everyone else gets read-only getters (encapsulation).
 * Each theme also names the {@link MapLayout} subclass that builds its map (polymorphism).
 */
public final class Theme {
    public static final Theme SCHOOL = new Theme("Colegio de San Isidro"), MALL = new Theme("Gran Plaza Mall"),
            HOSPITAL = new Theme("San Rafael General Hospital"), THEATER = new Theme("Teatro Dalisay"),
            LAB = new Theme("BioGen Laboratories"), MILITARY = new Theme("Kampo Bagwis"),
            CEMETERY = new Theme("Old San Isidro Church & Cemetery");

    private final String name;
    private int ground, ground2, road, side, floor, floor2, wall;
    private boolean lines = true, flashlight, parks, lightning, blackouts;
    private float darkness, fog;
    private Color ambient;
    private int treeKind = 0, lampStyle = 0;
    private Weather.Kind weather = Weather.Kind.NONE;
    private double buildChance = .5, carDensity = .5, treeDensity = .3, propDensity = .3, fire = 0, toxic = 0, rubble = .1;
    private int[] propSet = {Tile.CRATE, Tile.BARREL};
    private Color[] carColors = {new Color(150, 40, 40), new Color(40, 70, 130), new Color(180, 180, 175), new Color(60, 60, 64), new Color(170, 140, 50)};
    private float burntCars = 0.15f;
    private Supplier<MapLayout> layout = GridLayout::new;
    private String[] graffiti = {"TULONG", "TAKBO!"};

    private Theme(String name) { this.name = name; }

    static {
        Theme t = SCHOOL;
        t.ground = Tile.GRASS; t.ground2 = Tile.DIRT; t.road = Tile.ROAD; t.side = Tile.CONC; t.floor = Tile.CLASSROOM; t.floor2 = Tile.CONC; t.wall = Tile.WALL_SCHOOL;
        t.darkness = .66f; t.ambient = new Color(6, 10, 30); t.weather = Weather.Kind.RAIN; t.lightning = true; t.treeKind = 0; t.treeDensity = .8;
        t.carColors = new Color[]{new Color(230, 190, 40), new Color(220, 180, 30), new Color(60, 60, 64)};
        t.layout = SchoolLayout::new;
        t.graffiti = new String[]{"TULONG", "WALANG KLASE", "NASA LIBRARY KAMI", "WAG KAYONG LALABAS", "PATAWAD PO"};

        t = MALL;
        t.ground = Tile.MARBLE; t.ground2 = Tile.MARBLE; t.road = Tile.ROAD; t.side = Tile.WALK; t.floor = Tile.MARBLE; t.floor2 = Tile.CARPET; t.wall = Tile.WALL_MALL;
        t.lines = false; t.darkness = .74f; t.ambient = new Color(8, 4, 20); t.blackouts = true; t.weather = Weather.Kind.DUST;
        t.layout = MallLayout::new;
        t.graffiti = new String[]{"SARADO NA", "NANDITO SILA", "SALE 50% OFF", "TULONG", "HUWAG BUKSAN"};

        t = HOSPITAL;
        t.ground = Tile.WTILE; t.ground2 = Tile.WTILE; t.road = Tile.ROAD; t.side = Tile.WALK; t.floor = Tile.WTILE; t.floor2 = Tile.METAL; t.wall = Tile.WALL_WHITE;
        t.lines = false; t.darkness = .86f; t.ambient = new Color(0, 8, 10); t.flashlight = true; t.blackouts = true; t.fog = 0.35f; t.weather = Weather.Kind.FOG;
        t.layout = HospitalLayout::new;
        t.carColors = new Color[]{new Color(230, 230, 225), new Color(220, 220, 215)};
        t.graffiti = new String[]{"BAWAL PUMASOK", "MORGUE", "BUHAY PA SILA", "TULONG", "PATAY NA SILA"};

        t = THEATER;
        t.ground = Tile.CARPET; t.ground2 = Tile.WOOD; t.road = Tile.WOOD; t.side = Tile.CARPET; t.floor = Tile.WOOD; t.floor2 = Tile.CARPET; t.wall = Tile.WALL_BRICK;
        t.lines = false; t.darkness = .74f; t.ambient = new Color(18, 4, 26); t.lampStyle = 5; t.weather = Weather.Kind.CONFETTI;
        t.layout = TheaterLayout::new;
        t.graffiti = new String[]{"ENCORE", "SAYAW", "WALANG TAKAS", "TULONG"};

        t = LAB;
        t.ground = Tile.METAL; t.ground2 = Tile.CONC; t.road = Tile.METAL; t.side = Tile.METAL; t.floor = Tile.WTILE; t.floor2 = Tile.METAL; t.wall = Tile.WALL_STEEL;
        t.lines = false; t.darkness = .62f; t.ambient = new Color(0, 10, 24); t.buildChance = .95; t.carDensity = 0; t.treeDensity = 0; t.treeKind = -1;
        t.lampStyle = 1; t.toxic = 1; t.blackouts = true; t.propSet = new int[]{Tile.TANK, Tile.DESK, Tile.CRATE, Tile.GAS_TANK, Tile.CABINET, Tile.GURNEY}; t.propDensity = .6;
        t.graffiti = new String[]{"SUBJECT 13", "BIOHAZARD", "KASALANAN NI VILLACORTA", "TULONG"};

        t = MILITARY;
        t.ground = Tile.DIRT; t.ground2 = Tile.GRASS; t.road = Tile.CONC; t.side = Tile.DIRT; t.floor = Tile.CONC; t.floor2 = Tile.METAL; t.wall = Tile.WALL_STEEL;
        t.lines = false; t.darkness = .55f; t.ambient = new Color(30, 12, 4); t.buildChance = .45; t.carDensity = .35; t.treeDensity = .4; t.treeKind = 1;
        t.lampStyle = 3; t.weather = Weather.Kind.DUST; t.propSet = new int[]{Tile.SANDBAG, Tile.CRATE, Tile.GAS_TANK, Tile.SANDBAG, Tile.TENT}; t.propDensity = .7; t.fire = .3;
        t.carColors = new Color[]{new Color(78, 88, 56), new Color(70, 78, 50), new Color(96, 92, 66)};
        t.graffiti = new String[]{"OPERATION MALINIS", "KAMPO BAGWIS", "WALANG MATITIRA", "TULONG"};

        t = CEMETERY;
        t.ground = Tile.SOIL; t.ground2 = Tile.DIRT; t.road = Tile.GRAVEL; t.side = Tile.GRAVEL; t.floor = Tile.STONE; t.floor2 = Tile.STONE; t.wall = Tile.WALL_STONE;
        t.lines = false; t.darkness = .8f; t.ambient = new Color(14, 0, 10); t.treeKind = 2; t.treeDensity = .6; t.lightning = true; t.fog = 0.6f;
        t.weather = Weather.Kind.FOG; t.fire = .35; t.flashlight = true;
        t.layout = CemeteryLayout::new;
        t.graffiti = new String[]{"PAHINGA NA", "BUMALIK SILA", "ANG PASTOL", "PATAWAD", "TULONG"};
    }

    public String getName() { return name; }
    public int getGround() { return ground; }
    public int getGround2() { return ground2; }
    public int getRoad() { return road; }
    public int getSide() { return side; }
    public int getFloor() { return floor; }
    public int getFloor2() { return floor2; }
    public int getWall() { return wall; }
    public boolean hasRoadLines() { return lines; }
    public boolean hasFlashlight() { return flashlight; }
    public boolean hasParks() { return parks; }
    public boolean hasLightning() { return lightning; }
    public boolean hasBlackouts() { return blackouts; }
    public float getDarkness() { return darkness; }
    public float getFog() { return fog; }
    public Color getAmbient() { return ambient; }
    public int getTreeKind() { return treeKind; }
    public int getLampStyle() { return lampStyle; }
    public Weather.Kind getWeather() { return weather; }
    public double getBuildChance() { return buildChance; }
    public double getCarDensity() { return carDensity; }
    public double getTreeDensity() { return treeDensity; }
    public double getPropDensity() { return propDensity; }
    public double getFireDensity() { return fire; }
    public double getToxicDensity() { return toxic; }
    public double getRubbleDensity() { return rubble; }
    public int randomProp(java.util.Random r) { return propSet[r.nextInt(propSet.length)]; }
    public Color carColor(int i) { return carColors[i % carColors.length]; }
    public int carColorCount() { return carColors.length; }
    public float getBurntCarChance() { return burntCars; }
    /** Tagalog messages scrawled on this map's walls and floors. */
    public String[] getGraffiti() { return graffiti.clone(); }
    MapLayout createLayout() { return layout.get(); }
}
