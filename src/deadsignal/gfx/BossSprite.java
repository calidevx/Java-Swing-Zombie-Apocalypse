package deadsignal.gfx;

/**
 * Which boss body to draw. FACTORY ENUM: each constant builds its own {@link BossPainter} subclass
 * (constant-specific method bodies = polymorphism inside an enum).
 */
public enum BossSprite {
    CENSER { @Override public BossPainter createPainter() { return new CenserPainter(); } },
    TANK { @Override public BossPainter createPainter() { return new TankPainter(); } },
    BROODMOTHER { @Override public BossPainter createPainter() { return new BroodmotherPainter(); } },
    SUBJECT13 { @Override public BossPainter createPainter() { return new Subject13Painter(); } },
    ABOMINATION { @Override public BossPainter createPainter() { return new AbominationPainter(); } },
    SHEPHERD { @Override public BossPainter createPainter() { return new ShepherdPainter(); } },
    MAESTRO { @Override public BossPainter createPainter() { return new MaestroPainter(); } };

    /** A fresh painter for this boss's body. */
    public abstract BossPainter createPainter();
}
