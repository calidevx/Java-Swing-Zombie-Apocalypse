package deadsignal.weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * The catalogue of weapons a player can pick after clearing a stage.
 * Factories are kept private; callers get fresh weapon instances only (encapsulation).
 */
public final class Armory {
    private static final List<Supplier<Weapon>> CATALOGUE = Collections.unmodifiableList(Arrays.asList(
            Shotgun::new, SubmachineGun::new, AssaultRifle::new, Flamethrower::new, TeslaRifle::new, MarksmanRifle::new, GrenadeLauncher::new));

    private Armory() { }

    /** A new instance of every weapon that can be chosen as a stage reward. */
    public static List<Weapon> allChoices() {
        List<Weapon> list = new ArrayList<>();
        for (Supplier<Weapon> f : CATALOGUE) list.add(f.get());
        return list;
    }
}
