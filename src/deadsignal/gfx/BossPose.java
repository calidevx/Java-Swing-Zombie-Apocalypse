package deadsignal.gfx;

/**
 * The live pose of a boss body: how far into its walk cycle it is, whether its arms are raised,
 * crouching, roaring, glowing... Bosses change these numbers every frame and a {@link BossPainter}
 * turns them into a drawing. Fields are private; changes go through small setters (encapsulation).
 */
public final class BossPose {
    private float walk, stride, raise, punch, crouch, lean, mouth, glow, spin, lift, time, custom, custom2;
    private int legs = 6;

    public float getWalk() { return walk; }
    public float getStride() { return stride; }
    public float getRaise() { return raise; }
    public float getPunch() { return punch; }
    public float getCrouch() { return crouch; }
    public float getLean() { return lean; }
    public float getMouth() { return mouth; }
    public float getGlow() { return glow; }
    public float getSpin() { return spin; }
    public float getLift() { return lift; }
    public float getTime() { return time; }
    public float getCustom() { return custom; }
    public float getCustom2() { return custom2; }
    public int getLegs() { return legs; }

    public void advanceWalk(float radians) { walk += radians; }
    public void setStride(float v) { stride = v; }
    public void setRaise(float v) { raise = clamp(v, 0, 1); }
    public void setPunch(float v) { punch = clamp(v, -1, 1); }
    public void setCrouch(float v) { crouch = clamp(v, -0.5f, 1); }
    public void setLean(float v) { lean = clamp(v, -1, 1); }
    public void setMouth(float v) { mouth = clamp(v, 0, 1); }
    public void setGlow(float v) { glow = clamp(v, 0, 1); }
    public void setSpin(float v) { spin = v; }
    public void setLift(float v) { lift = clamp(v, 0, 1); }
    public void advanceTime(float dt) { time += dt; }
    public void setCustom(float v) { custom = v; }
    public void setCustom2(float v) { custom2 = v; }
    public void setLegs(int n) { legs = n; }

    /** Eases every action channel back toward rest (called each frame before the current action applies). */
    public void relax(float dt) {
        float k = Math.min(1, dt * 7);
        raise += (0 - raise) * k; punch += (0 - punch) * k; crouch += (0 - crouch) * k; lean += (0 - lean) * k;
        mouth += (0 - mouth) * k; glow += (0 - glow) * k * 0.6f; lift += (0 - lift) * k;
        spin *= 1 - k;
    }

    private static float clamp(float v, float lo, float hi) { return v < lo ? lo : v > hi ? hi : v; }
}
