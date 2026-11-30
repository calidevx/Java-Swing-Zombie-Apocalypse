package deadsignal.story;

import deadsignal.entity.boss.BossType;
import deadsignal.entity.item.*;
import deadsignal.entity.zombie.ZombieType;
import deadsignal.mission.*;
import deadsignal.world.Theme;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static deadsignal.story.Speaker.*;

/**
 * The complete storyline: prologue, six chapters, a bonus stage and the epilogue.
 * Set in the fictional San Isidro City. Every chapter has its own map theme.
 */
public final class Campaign {
    private final List<Chapter> chapters = new ArrayList<>();
    private final List<DialogueLine> prologue, epilogue;

    private static DialogueLine L(Speaker s, String t) { return new DialogueLine(s, t); }

    public Campaign() {
        prologue = Arrays.asList(
                L(NARRATOR, "SAN ISIDRO CITY.  Population: 1.8 million."),
                L(NARRATOR, "Seventy-two hours ago, something escaped BioGen Laboratories. The news called it the Lazarus Strain."),
                L(NARRATOR, "The dead stopped staying dead. The city fell in a single night."),
                L(NARRATOR, "Noiram Vidonia, P.E. teacher at Colegio de San Isidro, was locking up the gym when the screaming started."),
                L(NARRATOR, "Three days later, he wakes up in the school clinic. The bell never rang again."));
        epilogue = Arrays.asList(
                L(RADIO, "This is Doctor Quack Kwak. If anyone can hear this... the cure is real. San Isidro is not lost."),
                L(NARRATOR, "Six months later, the first vaccinated survivors walked out of San Isidro City."),
                L(NARRATOR, "Colegio de San Isidro rang its bell again. Noiram's students were there to hear it."),
                L(NARRATOR, "The dead still wander the streets... but the signal never stopped."),
                L(NARRATOR, "THE END."));
        buildChapterOne(); buildChapterTwo(); buildChapterThree(); buildBonusStage(); buildChapterFour(); buildChapterFive(); buildChapterSix();
        int number = 1;
        for (Chapter c : chapters) c.setLabel(c.isBonus() ? "BONUS STAGE" : "CHAPTER " + number++);
    }

    private void buildChapterOne() {
        chapters.add(new Chapter("LAST BELL", "Colegio de San Isidro", Theme.SCHOOL, 1101)
                .spawning(1.5f, 22, 10, new SpawnTable().add(ZombieType.WALKER, 80).add(ZombieType.RUNNER, 20))
                .intro(L(NOIRAM, "...Ugh. How long was I out?"),
                        L(NOIRAM, "The clinic's empty. The power's out. Chairs everywhere... and blood on the blackboard."),
                        L(RADIO, "*kssshh*  ...anyone receiving... this is Doctor Quack Kwak... the Lazarus strain can be... *kssshh*"),
                        L(NOIRAM, "A voice! The guard house by the gate has an emergency radio. I need to answer."))
                .mission(new ItemMission("Find the guard house radio and answer the signal", 1, Radio::new, 14, 30)
                        .radio(L(TIP, "WASD to move, mouse to aim, LEFT CLICK to shoot. Follow the yellow arrow."),
                                L(TIP, "Hold E next to the radio to use it."))
                        .completion(L(KWAK, "Oh thank God - a survivor! Who is this?"),
                                L(NOIRAM, "Noiram Vidonia. I teach P.E. here at Colegio de San Isidro."),
                                L(KWAK, "Listen, Noiram. They hunt by sound, and you just made a lot of it. Clear the quadrangle!")))
                .mission(new KillMission("Clear the school quadrangle", 25)
                        .radio(L(TIP, "R reloads. SPACE does a dodge roll - you can't be hurt mid-roll."),
                                L(BUBOY, "Sir Noiram?! Sir, it's me, Buboy! I'm hiding in the library - please don't leave us!"))
                        .onProgress(12, L(KWAK, "You're doing great. Keep moving - never let them surround you.")))
                .mission(new BossMission("Kill The Censer", BossType.CENSER)
                        .briefing(L(NOIRAM, "Green smoke is pouring out of the school chapel... and something is walking inside it."),
                                L(BUBOY, "That's Padre Anselmo! He was leading the morning mass when he... changed."),
                                L(KWAK, "The strain turned his incense into poison. Stay out of that cloud. And when he charges - dodge sideways!"))
                        .radio(L(TIP, "MIASMA burns and slows you up close. Fight from range while the cloud is up."),
                                L(TIP, "If he charges into a wall he is stunned and takes extra damage. Punish him!")))
                .mission(new ReachMission("Get the kids to the school bus", "SCHOOL BUS")
                        .radio(L(KWAK, "There's a school service bus by the gate. Get everyone on board. Go!")))
                .outro(L(BUBOY, "Sir, everyone's on the bus! Mang Tomas the guard left his keys in the ignition."),
                        L(KWAK, "Good. Drive north. I'm hiding in San Rafael General Hospital, past Gran Plaza Mall."),
                        L(NOIRAM, "Hold on, Doc. Class is dismissed."),
                        L(TIP, "STAGE CLEARED: choose a new weapon from the armory!"))
                .reward(new SupplyReward(1, 1, "SCHOOL CLINIC SUPPLIES  -  +1 grenade, +1 medkit")));
    }

    private void buildChapterTwo() {
        chapters.add(new Chapter("CLOSING TIME", "Gran Plaza Mall", Theme.MALL, 2202)
                .spawning(1.15f, 30, 14, new SpawnTable().add(ZombieType.WALKER, 55).add(ZombieType.RUNNER, 25).add(ZombieType.BRUTE, 8).add(ZombieType.EXPLODER, 12))
                .intro(L(NARRATOR, "The school bus coughs and dies in the parking lot of Gran Plaza Mall."),
                        L(NOIRAM, "Out of gas. Of course."),
                        L(TOMAS, "Psst! Up here! I'm Tomas, mall security. The kids can hide in the cinema with me."),
                        L(KWAK, "The skybridge to the hospital is behind fire shutters. The mall generator can open them - but it needs fuel."),
                        L(COLONEL, "Attention, civilians. This is Colonel Ramon Dimaculangan. Evacuation is underway at Kampo Bagwis. Remain indoors."),
                        L(KWAK, "Don't listen to him, Noiram. Kampo Bagwis stopped answering my calls two days ago."))
                .mission(new ItemMission("Collect fuel canisters around the mall", 4, FuelCanister::new, 12, 48)
                        .radio(L(TIP, "Bloated orange infected EXPLODE. Kill them at range - or near their friends."),
                                L(TIP, "Red LPG tanks explode when shot. Lure the dead next to them!"))
                        .onProgress(2, L(TOMAS, "Two down! Careful by the food court - something big was smashing the stalls.")))
                .mission(new SurviveMission("The generator is loud - survive the horde!", 45)
                        .briefing(L(KWAK, "The generator's too loud! Every infected in the mall heard it. Hold them off while it warms up!"))
                        .onProgress(25, L(KWAK, "Generator at sixty percent! Hang on!")))
                .mission(new BossMission("Kill The Tank", BossType.TANK)
                        .briefing(L(TOMAS, "Diyos ko... that's Big Benjie, the mall's strongman mascot. He used to lift kids for photos."),
                                L(NOIRAM, "He's not lifting kids anymore. He's lifting escalators."),
                                L(KWAK, "A Tank! It hurls debris and slams the ground. Watch the red warning circles!"))
                        .radio(L(TIP, "THUMPER PACK: stone imps stomp every second - they stun and slow you. Get out of the circle!")))
                .mission(new ReachMission("Cross the skybridge", "SKYBRIDGE")
                        .radio(L(KWAK, "The shutters are open! Cross the skybridge into the hospital.")))
                .outro(L(TOMAS, "I'll keep the kids safe in the cinema. Go find your doctor, Sir."),
                        L(KWAK, "Basement level. Watch your step... the hospital is worse."),
                        L(TIP, "STAGE CLEARED: choose a new weapon from the armory!"))
                .reward(new CashReward(300)));
    }

    private void buildChapterThree() {
        chapters.add(new Chapter("CODE BLACK", "San Rafael General Hospital", Theme.HOSPITAL, 3303)
                .spawning(1.05f, 32, 14, new SpawnTable().add(ZombieType.WALKER, 40).add(ZombieType.RUNNER, 10).add(ZombieType.SPITTER, 15).add(ZombieType.CRAWLER, 35))
                .intro(L(NOIRAM, "The lights keep flickering. Every bed is empty... but the sheets are still warm."),
                        L(NENA, "Iho! Over here! I'm Nena, head nurse. There are still patients locked in the wards."),
                        L(KWAK, "Please, Noiram - bring them to the chapel on this floor. And the backup generators are dead. Without power I can't open my lab."))
                .mission(new ItemMission("Rescue the trapped patients", 4, Survivor::new, 12, 48)
                        .radio(L(TIP, "Hold E next to a survivor to rescue them. Spitters lob acid - keep moving."))
                        .onProgress(1, L(SURVIVOR, "You're... real? Salamat po! Thank you!"))
                        .onProgress(3, L(NENA, "The morgue in the basement... we heard something with too many legs down there.")))
                .mission(new ItemMission("Restart the backup generators", 3, Generator::new, 12, 48)
                        .onProgress(2, L(KWAK, "Power's flickering back... one more!")))
                .mission(new BossMission("Kill The Broodmother", BossType.BROODMOTHER)
                        .briefing(L(KWAK, "Noiram... Nena was right. That sound from the morgue... it's a nest."),
                                L(NOIRAM, "Oh, that is NOT okay."),
                                L(KWAK, "The Broodmother. Every leg she has left means more spiderlings. Cut them off - and stay out of the acid!"))
                        .radio(L(TIP, "BLOOD RITE: when a red rune circle appears under you, MOVE. It erupts and jams your guns.")))
                .mission(new ReachMission("Reach Doc Kwak's lab", "KWAK'S LAB"))
                .outro(L(KWAK, "Noiram! You're real. I was starting to think I'd been talking to a ghost."),
                        L(NOIRAM, "Close enough. So you're the famous Doctor Quack Kwak."),
                        L(KWAK, "Yes, yes, everyone laughs at the name. I was on the Lazarus team at BioGen. Dr. Villacorta's research holds the antigen sequence - on three drives in the lab."),
                        L(NOIRAM, "So we walk into the place where all of this started."),
                        L(TIP, "STAGE CLEARED: choose a new weapon from the armory!"))
                .reward(new SupplyReward(2, 2, "HOSPITAL PHARMACY  -  +2 grenades, +2 medkits")));
    }

    private void buildBonusStage() {
        chapters.add(new Chapter("DEAD MAN'S GROOVE", "Teatro Dalisay", Theme.THEATER, 3707).bonus()
                .spawning(1.0f, 30, 14, new SpawnTable().add(ZombieType.WALKER, 50).add(ZombieType.RUNNER, 30).add(ZombieType.BRUTE, 8).add(ZombieType.EXPLODER, 12))
                .intro(L(NARRATOR, "On the road to BioGen, a sound drifts out of the dead city... a brass band playing a kundiman."),
                        L(NOIRAM, "That's coming from the old Teatro Dalisay."),
                        L(KWAK, "Every infected in the district is shuffling toward it. Something in there is calling them."),
                        L(KWAK, "The theater's box office still has a safe. If anything valuable survived, it's in there."),
                        L(NOIRAM, "One quick detour. What could possibly go wrong?"))
                .mission(new KillMission("Clear the theater lobby", 20)
                        .radio(L(TIP, "BONUS STAGE: a side trip - clearing it unlocks SPECIAL SKILLS in the shop.")))
                .mission(new BossMission("Defeat The Maestro", BossType.MAESTRO)
                        .briefing(L(NOIRAM, "The curtain's going up... and there's a conductor on stage. A dead one."),
                                L(KWAK, "That's Maestro Celso Bautista! He's leading them with his baton. When they dance, shoot. When the music stops - RUN."))
                        .radio(L(TIP, "DEAD MAN'S GROOVE: zombies freeze and dance - free shots! Then CRESCENDO: they all charge at double speed."),
                                L(TIP, "The Maestro takes half damage while he conducts the dance. Clear the dance floor first.")))
                .mission(new ReachMission("Raid the box office safe", "BOX OFFICE")
                        .radio(L(KWAK, "The box office is by the entrance. Grab whatever's in there!")))
                .outro(L(NOIRAM, "Doc, the safe was full of cash... and old military training manuals."),
                        L(KWAK, "Read them. Every trick you learn might keep you alive at BioGen."),
                        L(TIP, "BONUS CLEARED: SPECIAL SKILLS are now in the shop. Choose a new weapon from the armory!"))
                .reward(new CashReward(500)));
    }

    private void buildChapterFour() {
        chapters.add(new Chapter("LAZARUS", "BioGen Laboratories", Theme.LAB, 4404)
                .spawning(0.95f, 34, 16, new SpawnTable().add(ZombieType.WALKER, 30).add(ZombieType.RUNNER, 30).add(ZombieType.BRUTE, 10).add(ZombieType.SPITTER, 15).add(ZombieType.EXPLODER, 15))
                .intro(L(NARRATOR, "BioGen Laboratories. Where the dead first woke up."),
                        L(KWAK, "Three research drives. Villacorta kept them in separate wings."),
                        L(KWAK, "And Noiram - stay out of the green spills. That's concentrated strain."))
                .mission(new ItemMission("Download the research drives", 3, ResearchDrive::new, 12, 48)
                        .onProgress(1, L(KWAK, "Decrypting... these are Dr. Villacorta's personal logs."))
                        .onProgress(2, L(KWAK, "Diyos ko. Villacorta injected HIMSELF with the strain. He calls himself 'the Shepherd'. He thinks he can LEAD them."))
                        .onProgress(3, L(KWAK, "...And Colonel Dimaculangan knew. The military funded all of it. They're not evacuating anyone, Noiram. They're covering it up.")))
                .mission(new KillMission("Fight through the containment wing", 35))
                .mission(new BossMission("Kill Subject 13", BossType.SUBJECT13)
                        .briefing(L(SYSTEM, "CONTAINMENT BREACH - WING C - SUBJECT 13 RELEASED"),
                                L(KWAK, "Subject 13... their 'perfect soldier'. It's faster than anything you've seen. Dodge, Noiram. Keep dodging!"))
                        .radio(L(TIP, "FAULT LINE: it rips the floor open in a line - the rocks stun you and block your path and bullets. Roll aside!")))
                .mission(new ReachMission("Escape to the loading dock", "LOADING DOCK"))
                .outro(L(NOIRAM, "We've got the data. What now?"),
                        L(KWAK, "To finish the cure I need a sample of the ORIGINAL strain. That means Villacorta himself."),
                        L(COLONEL, "To all units: Operation Malinis begins at dawn. Incendiary payloads are authorized over San Isidro City."),
                        L(NOIRAM, "He's going to burn the whole city. With everyone still in it. Buboy, Mang Tomas, the kids..."),
                        L(KWAK, "The bombers take coordinates from uplink transmitters at Kampo Bagwis. We stop them there."),
                        L(TIP, "STAGE CLEARED: choose a new weapon from the armory!"))
                .reward(new CashReward(400)));
    }

    private void buildChapterFive() {
        chapters.add(new Chapter("SCORCHED EARTH", "Kampo Bagwis Military Camp", Theme.MILITARY, 5505)
                .spawning(0.85f, 38, 16, new SpawnTable().add(ZombieType.WALKER, 10).add(ZombieType.RUNNER, 27).add(ZombieType.BRUTE, 7)
                        .add(ZombieType.SPITTER, 10).add(ZombieType.EXPLODER, 8).add(ZombieType.SOLDIER, 48))
                .intro(L(NARRATOR, "Kampo Bagwis. The last line of defense."),
                        L(NOIRAM, "No soldiers. Just... them. Still in uniform."),
                        L(KWAK, "Three uplink transmitters. Sabotage them and the bombers stay grounded."))
                .mission(new ItemMission("Sabotage the uplink transmitters", 3, Transmitter::new, 12, 48)
                        .onProgress(2, L(COLONEL, "Someone is in my camp. Whoever you are - you are making a terrible mistake.")))
                .mission(new SurviveMission("Hold out while Doc Kwak jams the signal", 60)
                        .briefing(L(KWAK, "The last transmitter is rebooting itself! I need sixty seconds to jam it - keep them off you!"))
                        .onProgress(30, L(KWAK, "Jamming at fifty percent... keep going!")))
                .mission(new BossMission("Defeat Colonel Dimaculangan", BossType.ABOMINATION)
                        .briefing(L(COLONEL, "You should have stayed indoors, teacher."),
                                L(NOIRAM, "Colonel... you've been bitten."),
                                L(COLONEL, "I've been ENLIGHTENED. Villacorta showed me. There is no cure. There is only the Flock... and the Shepherd!"))
                        .radio(L(TIP, "TOXIN SENTRIES poison and slow you - shoot them down. When his RAGE bar fills, roll out of his landing circle!")))
                .mission(new ReachMission("Reach the helipad", "HELIPAD"))
                .outro(L(KWAK, "The bombers are grounded. The city has time - not much, but some."),
                        L(NOIRAM, "The colonel said the Shepherd waits at the old San Isidro Church."),
                        L(KWAK, "The church... and the cemetery behind it. Of course. Then that's where this ends."),
                        L(TIP, "STAGE CLEARED: choose your final weapon from the armory!"))
                .reward(new SupplyReward(3, 2, "MILITARY CACHE  -  +3 grenades, +2 medkits")));
    }

    private void buildChapterSix() {
        chapters.add(new Chapter("DEAD SIGNAL", "Old San Isidro Church & Cemetery", Theme.CEMETERY, 6606)
                .spawning(0.8f, 40, 18, new SpawnTable().add(ZombieType.WALKER, 25).add(ZombieType.RUNNER, 25).add(ZombieType.BRUTE, 12)
                        .add(ZombieType.SPITTER, 12).add(ZombieType.EXPLODER, 12).add(ZombieType.CRAWLER, 14))
                .intro(L(NARRATOR, "Midnight. Thick fog rolls between the tombs. Candles still burn from the last Undas."),
                        L(SHEPHERD, "Noiram Vidonia. The teacher. You've spent your life guiding children... So have I. I guided them past death itself."),
                        L(NOIRAM, "You turned them into monsters."),
                        L(SHEPHERD, "I made them a flock. And every flock needs its Shepherd."),
                        L(KWAK, "Noiram, those pulsing growths between the graves are hive nodes. They're feeding him. Destroy them!"))
                .mission(new HiveMission("Destroy the hive nodes", 4)
                        .onProgress(2, L(SHEPHERD, "You're hurting my children, Noiram."))
                        .onProgress(4, L(KWAK, "That's the last one! He's exposed!")))
                .mission(new BossMission("Defeat The Shepherd", BossType.SHEPHERD)
                        .briefing(L(SHEPHERD, "Enough. Let me show you what eternity looks like."))
                        .radio(L(TIP, "Keep your FLAMETHROWER, LAUNCHER and GRENADES ready. Some things bullets cannot touch.")))
                .mission(new SampleMission("Collect the Shepherd's blood sample")
                        .radio(L(KWAK, "Noiram... is he dead? Get the sample. Quickly!")))
                .outro(L(KWAK, "I have it. The original strain. With Villacorta's sequence... I can make the cure."),
                        L(NOIRAM, "Then let's tell the world."),
                        L(KWAK, "Every radio from here to Batanes. All frequencies."))
                .reward(new StoryReward("THE CURE  -  San Isidro City has a future")));
    }

    public int size() { return chapters.size(); }
    public Chapter get(int index) { return chapters.get(index); }
    public List<DialogueLine> getPrologue() { return Collections.unmodifiableList(prologue); }
    public List<DialogueLine> getEpilogue() { return Collections.unmodifiableList(epilogue); }
}
