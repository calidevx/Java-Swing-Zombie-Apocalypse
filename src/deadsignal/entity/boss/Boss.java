package deadsignal.entity.boss;

import deadsignal.core.Util;
import deadsignal.entity.Creature;
import deadsignal.entity.DamageType;
import deadsignal.entity.Player;
import deadsignal.entity.zombie.ZombieType;
import deadsignal.game.GameWorld;
import deadsignal.gfx.Assets;
import deadsignal.gfx.BossPainter;
import deadsignal.gfx.BossPose;
import deadsignal.gfx.BossSprite;
import deadsignal.gfx.ParticleType;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACT boss. Handles everything bosses share: dying sequence, contact damage, line-of-sight,
 * chasing, summoning, rendering. Each boss subclass only implements {@link #think} - its unique AI.
 */
public abstract class Boss extends Creature {
    private final String name, subtitle;
    private final BossPainter painter;
    private final BossPose pose = new BossPose();
    private final float collisionRadius, contactDamage;
    private float angle, attackAnim, alpha = 1, contactCooldown, dyingTimer, losTimer;
    private boolean lineOfSight;
    private String activeAbility;
    private float abilityTimer, staggerTimer;
    private BossAction action;
    private float actionTime, actionDuration, lastX, lastY, stepPhase;
    private BufferedImage body;
    private final List<Afterimage> afterimages = new ArrayList<>();

    /** A faded copy of the body left behind when dashing or blinking. */
    private static final class Afterimage {
        final BufferedImage image; final float x, y, angle; float life = 1;
        Afterimage(BufferedImage image, float x, float y, float angle) { this.image = image; this.x = x; this.y = y; this.angle = angle; }
    }

    protected Boss(String name, String subtitle, BossSprite sprite, float x, float y, float radius, float health, float contactDamage) {
        super(x, y, radius, health);
        this.name = name; this.subtitle = subtitle; this.painter = sprite.createPainter();
        this.lastX = x; this.lastY = y;
        this.collisionRadius = Math.min(radius, 25);
        this.contactDamage = contactDamage;
    }

    /** The unique brain of each boss (POLYMORPHISM: six different implementations). */
    protected abstract void think(GameWorld w, float dt, float dx, float dy, float dist);

    @Override
    public final void update(GameWorld w, float dt) {
        tickFlash(dt);
        attackAnim -= dt; contactCooldown -= dt; losTimer -= dt; abilityTimer -= dt;
        for (int i = afterimages.size() - 1; i >= 0; i--) { Afterimage gh = afterimages.get(i); gh.life -= dt * 3; if (gh.life <= 0) afterimages.remove(i); }
        animate(w, dt);
        if (isDying()) { updateDying(w, dt); return; }
        if (staggerTimer > 0) { staggerTimer -= dt; pose.setCrouch(0.35f); pose.setSpin((float) Math.sin(pose.getTime() * 30) * 0.08f); return; }
        Player p = w.getPlayer();
        float dx = p.getX() - getX(), dy = p.getY() - getY(), d = Math.max(1, Util.len(dx, dy));
        if (losTimer <= 0) { losTimer = 0.2f; lineOfSight = w.getMap().hasLineOfSight(getX(), getY(), p.getX(), p.getY()); }
        if (p.isDead()) return;
        think(w, dt, dx, dy, d);
        if (d < getRadius() * 0.85f + p.getRadius() && contactCooldown <= 0 && alpha > 0.5f) {
            p.hurt(getContactDamage(), getX(), getY(), DamageType.MELEE, w);
            contactCooldown = 0.9f;
        }
    }

    private void updateDying(GameWorld w, float dt) {
        dyingTimer -= dt;
        pose.setCrouch(0.4f + 0.3f * (float) Math.sin(pose.getTime() * 20)); pose.setMouth(1); pose.setSpin((float) Math.sin(pose.getTime() * 25) * 0.12f);
        if (Util.rf() < dt * 12) w.explosionEffect(getX() + Util.rf(-getRadius(), getRadius()), getY() + Util.rf(-getRadius(), getRadius()));
        if (dyingTimer <= 0) { onDefeated(w); w.onBossDefeated(this); remove(); }
    }

    // ------------------------------------------------------------------ animation
    /** Drives the walk cycle from real movement, plays the current action and makes footstep dust. */
    private void animate(GameWorld w, float dt) {
        pose.advanceTime(dt);
        pose.relax(dt);
        float moved = Util.dist(lastX, lastY, getX(), getY());
        lastX = getX(); lastY = getY();
        if (moved > 60) moved = 0;                                    // teleports don't count as steps
        float speed = dt > 0 ? moved / dt : 0;
        pose.setStride(pose.getStride() + (Math.min(1, speed / 45f) - pose.getStride()) * Math.min(1, dt * 8));
        float strideLength = Math.max(18, painter.getSize() * 0.16f);
        pose.advanceWalk(moved / strideLength * (float) Math.PI);
        float phase = (float) Math.floor(pose.getWalk() / Math.PI);
        if (phase != stepPhase) { stepPhase = phase; if (pose.getStride() > 0.3f && alpha > 0.5f) footstep(w, ((int) phase & 1) == 0 ? 1 : -1); }
        if (attackAnim > 0) { pose.setPunch(Math.max(pose.getPunch(), 0.7f)); pose.setGlow(Math.max(pose.getGlow(), 0.3f)); }
        if (action != null) {
            float prev = actionTime / actionDuration;
            actionTime += dt;
            float t = Math.min(1, actionTime / actionDuration);
            action.apply(pose, t);
            action.emit(w, this, t, prev, getEnergyColor());
            if (actionTime >= actionDuration) action = null;
        }
    }

    private void footstep(GameWorld w, int side) {
        float weight = painter.getFootstepWeight(), spread = painter.getFootSpread();
        float fx = getX() - (float) Math.sin(angle) * spread * side, fy = getY() + (float) Math.cos(angle) * spread * side;
        int n = (int) (2 + weight * 5);
        for (int i = 0; i < n; i++) w.particles().spawn(ParticleType.SMOKE, fx + Util.rf(-6, 6), fy + Util.rf(-6, 6), Util.rf(-40, 40), Util.rf(-40, 40), 0.5f, 4 + weight * 5, new Color(110, 100, 88, 120));
        if (weight >= 0.8f && w.camera().isVisible(getX(), getY(), 0)) w.shake(weight * 2.5f);
    }

    /** Plays a body animation for a special skill (POLYMORPHISM: each BossAction moves the body its own way). */
    protected final void perform(BossAction a, float seconds) { action = a; actionTime = 0; actionDuration = Math.max(0.05f, seconds); }
    protected final boolean isPerforming() { return action != null; }
    /** The live pose, for bosses that drive extra parts (spinning barrels, legs left, a swinging censer...). */
    protected final BossPose pose() { return pose; }
    /** Hook: colour of this boss's energy effects. */
    protected Color getEnergyColor() { return new Color(255, 170, 90); }

    // ------------------------------------------------------------------ Creature hooks
    @Override protected float modifyIncomingDamage(float amount, DamageType type, GameWorld w) {
        return amount * (type == DamageType.FIRE ? 0.6f : 1f) * damageMultiplier();
    }
    /** Hook: e.g. a stunned Censer takes extra damage. */
    protected float damageMultiplier() { return 1f; }
    @Override protected void onHurt(float dmg, DamageType type, GameWorld w) {
        if (Util.rf() < 0.35f) w.addText(String.valueOf((int) dmg), getX() + Util.rf(-20, 20), getY() - getRadius(), new Color(255, 240, 200), 12);
    }
    @Override protected void onDeath(GameWorld w, DamageType type) {
        dyingTimer = 2.4f;
        w.onBossDying(this);
    }
    /** Hook: extra effect when the boss finally dies. */
    protected void onDefeated(GameWorld w) { }
    @Override public boolean isTargetable() { return !isDead() && alpha > 0.3f; }

    // ------------------------------------------------------------------ helpers for subclasses
    protected final int chase(GameWorld w, float speed, float dt, float dx, float dy, float d) {
        float tx, ty;
        float[] f = (lineOfSight || d < 120) ? null : w.getMap().flowDirection(getX(), getY());
        if (f != null) { tx = f[0]; ty = f[1]; } else { tx = dx / d; ty = dy / d; }
        int bl = moveWithCollision(w.getMap(), tx * speed * dt, ty * speed * dt, collisionRadius);
        if (bl == 3) { float[] g = w.getMap().flowDirection(getX(), getY()); if (g != null) moveWithCollision(w.getMap(), g[0] * speed * dt, g[1] * speed * dt, collisionRadius); }
        angle = Util.turn(angle, (float) Math.atan2(ty, tx), 4 * dt);
        return bl;
    }
    protected final int moveBody(GameWorld w, float dx, float dy) { return moveWithCollision(w.getMap(), dx, dy, collisionRadius); }
    protected final void floatTo(GameWorld w, float nx, float ny) {
        setPosition(Util.clamp(nx, 64, w.getMap().getPixelWidth() - 64), Util.clamp(ny, 64, w.getMap().getPixelHeight() - 64));
    }
    protected final void teleport(float nx, float ny) { setPosition(nx, ny); }
    protected final void summon(GameWorld w, int count, ZombieType type) {
        for (int k = 0; k < count; k++) for (int t = 0; t < 8; t++) {
            float a = Util.rf(0, 6.28f), dd = Util.rf(60, 130), x = getX() + (float) Math.cos(a) * dd, y = getY() + (float) Math.sin(a) * dd;
            if (!w.getMap().collides(x, y, 12) && w.getMap().isReachableNow(x, y)) {
                w.spawnZombie(type, x, y);
                for (int i = 0; i < 6; i++) w.particles().spawn(ParticleType.SMOKE, x, y, Util.rf(-40, 40), Util.rf(-40, 40), 0.7f, 8, new Color(60, 30, 60, 150));
                break;
            }
        }
    }
    /** Shows the ability name over the boss and on the HUD (the "cast bar"). */
    protected final void announce(GameWorld w, String ability, Color color) {
        activeAbility = ability;
        abilityTimer = 2.2f;
        w.addText(ability + "!", getX(), getY() - getRadius() - 18, color, 16);
    }
    /** Announces an ability and plays its body animation. */
    protected final void announce(GameWorld w, String ability, Color color, BossAction a, float seconds) { announce(w, ability, color); perform(a, seconds); }
    protected final void faceToward(float target, float rate) { angle = Util.turn(angle, target, rate); }
    protected final void setAngle(float a) { angle = a; }
    protected final float getAngle() { return angle; }
    /** Kept for subclasses: the walk cycle now follows real movement, so this only nudges the breathing clock. */
    protected final void advanceAnim(float amount) { pose.advanceTime(amount * 0.01f); }
    protected final void attackPose(float seconds) { attackAnim = seconds; }
    protected final void setAlpha(float a) { alpha = a; }
    protected final boolean canSeePlayer() { return lineOfSight; }
    protected final void leaveAfterimage() {
        if (body == null || afterimages.size() > 12) return;
        BufferedImage copy = new BufferedImage(body.getWidth(), body.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = copy.createGraphics(); cg.drawImage(body, 0, 0, null); cg.dispose();
        afterimages.add(new Afterimage(copy, getX(), getY(), angle + pose.getSpin()));
    }
    protected final float getCollisionRadius() { return collisionRadius; }

    // ------------------------------------------------------------------ rendering
    @Override
    public final void render(Graphics2D g, Assets a) {
        renderTelegraph(g);
        float lift = pose.getLift(), al = isDying() ? Math.max(0.1f, dyingTimer / 2.4f) : alpha;
        float sr = painter.getShadowRadius() * (1 - lift * 0.35f) * bodyScale();
        g.setColor(new Color(0, 0, 0, (int) (110 * (1 - lift * 0.5f) * Util.clamp(al, 0, 1))));
        Util.oval(g, getX() + 4, getY() + 6, sr * 1.1f, sr * 0.85f);
        for (Afterimage gh : afterimages) {
            Composite oc = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0, gh.life * 0.35f)));
            Util.drawRotated(g, gh.image, gh.x, gh.y, gh.angle, bodyScale());
            g.setComposite(oc);
        }
        renderAura(g);
        paintBody();
        Composite oc = g.getComposite();
        if (al < 1) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Util.clamp(al, 0, 1)));
        Util.drawRotated(g, body, getX(), getY() - lift * 34, angle + pose.getSpin(), bodyScale() * (1 + lift * 0.3f));
        g.setComposite(oc);
        renderOverlay(g);
        if (staggerTimer > 0) {
            float t = pose.getTime();
            for (int k = 0; k < 3; k++) { float an = t * 6 + k * 2.09f; Util.drawStar(g, getX() + (float) Math.cos(an) * 22, getY() - getRadius() - 10 + (float) Math.sin(an) * 5, 5, new Color(170, 230, 255)); }
        }
    }

    /** Paints the current pose into this boss's own buffer (flash = white overlay on the body only). */
    private void paintBody() {
        int s = painter.getSize();
        if (body == null) body = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D bg = body.createGraphics();
        bg.setComposite(AlphaComposite.Clear); bg.fillRect(0, 0, s, s);
        bg.setComposite(AlphaComposite.SrcOver);
        Util.hq(bg);
        bg.translate(s / 2.0, s / 2.0);
        painter.paint(bg, pose);
        if (isFlashing()) {
            bg.setTransform(new java.awt.geom.AffineTransform());
            bg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 0.75f));
            bg.setColor(Color.WHITE); bg.fillRect(0, 0, s, s);
        }
        bg.dispose();
    }

    /** Hook: warning shapes drawn under the boss (charge lanes, slam circles). */
    protected void renderTelegraph(Graphics2D g) { }
    /** Hook: glow or effects under the body (the ground shadow is drawn for every boss). */
    protected void renderAura(Graphics2D g) { }
    /** Hook: effects above the body. */
    protected void renderOverlay(Graphics2D g) { }
    protected float bodyScale() { return 1f; }

    /** Developer/test shortcut: ends the fight immediately, skipping extra lives. */
    public void forceDefeat(GameWorld w) { kill(w, DamageType.PURGE); }
    /** Briefly interrupts the boss (Shockwave skill). */
    public void stagger(float seconds) { if (!isDead()) staggerTimer = Math.max(staggerTimer, seconds); }
    public boolean isStaggered() { return staggerTimer > 0; }
    /** Hook: damage dealt by touching the boss (Abomination hits harder while enraged). */
    protected float getContactDamage() { return contactDamage; }
    /** Hook: health bars shown on the HUD. Default: one bar. Abomination adds RAGE, the Shepherd shows two lives. */
    public java.util.List<BossBar> getHudBars() {
        return java.util.Collections.singletonList(new BossBar(name, getHealthFraction(), new Color(240, 60, 60), new Color(120, 10, 20)));
    }
    /** Hook: which music loop plays during this fight (the Maestro overrides it). */
    public String getMusicTrack() { return "boss"; }
    /** Name of the ability being used right now, or null. */
    public String getActiveAbility() { return abilityTimer > 0 ? activeAbility : null; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public boolean isDying() { return isDead() && dyingTimer > 0; }
}
