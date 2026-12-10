package core;

import building.Building;
import building.ClockTower;
import building.Enclosure;
import building.MagicSchool;
import building.Playground;
import building.Workshop;
import character.Character;
import character.creature.LivingSnowman;
import character.creature.Lycanthrope;
import character.creature.Reindeers;
import character.humanoid.ChristmasFairy;
import character.humanoid.Elf;
import character.humanoid.PostalElf;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Événements aléatoires rendus déterministes par un générateur qui renvoie des valeurs imposées. */
class RandomEventsTest {

    /** nextDouble() renvoie toujours {@code probability} ; nextInt(n) renvoie min(pick, n - 1). */
    private static final class FixedRandom extends Random {
        private final double probability;
        private final int pick;

        FixedRandom(double probability, int pick) {
            this.probability = probability;
            this.pick = pick;
        }

        @Override
        public double nextDouble() {
            return probability;
        }

        @Override
        public int nextInt(int bound) {
            return Math.min(pick, bound - 1);
        }
    }

    private static final Random ALWAYS = new FixedRandom(0.0, 0);
    private static final Random NEVER = new FixedRandom(0.99, 0);

    private static void place(Building building, Character... characters) throws Exception {
        for (Character character : characters) {
            building.moveTo(character);
        }
    }

    @Test
    void snowmanMeltsOnlyInClosedBuildingsAfterTooManyTurns() throws Exception {
        MagicSchool school = new MagicSchool("École", 10, 2);
        Playground yard = new Playground("Cour", 10, 2);
        LivingSnowman indoor = new LivingSnowman("Dedans", null, 4);
        LivingSnowman outdoor = new LivingSnowman("Dehors", null, 4);
        place(school, indoor);
        place(yard, outdoor);
        RandomEvents events = new RandomEvents(List.of(school, yard), NEVER);

        for (int turn = 1; turn < LivingSnowman.MAX_TURNS_INDOORS; turn++) {
            events.meltSnowmen();
            assertFalse(indoor.isMelted());
        }
        events.meltSnowmen();

        assertTrue(indoor.isMelted());
        assertFalse(outdoor.isMelted());
    }

    @Test
    void meltedSnowmanNoLongerActs() throws Exception {
        MagicSchool school = new MagicSchool("École", 10, 1);
        LivingSnowman snowman = new LivingSnowman("Flocon", null, 4);
        place(school, snowman);
        RandomEvents events = new RandomEvents(List.of(school), NEVER);
        for (int turn = 0; turn < LivingSnowman.MAX_TURNS_INDOORS; turn++) {
            events.meltSnowmen();
        }

        events.performAutomaticActivities();
        events.increaseHunger();

        assertEquals(0, snowman.getChristmasMagic());
        assertEquals(0, snowman.getHunger());
    }

    @Test
    void hungerIncreasesWithinConfiguredBoundsOrNotAtAll() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 1);
        Elf elf = new Elf("Pim", null, 100);
        place(workshop, elf);

        new RandomEvents(List.of(workshop), NEVER).increaseHunger();
        assertEquals(0, elf.getHunger());

        new RandomEvents(List.of(workshop), new FixedRandom(0.0, 0)).increaseHunger();
        assertEquals(RandomEvents.HUNGER_MIN, elf.getHunger());
    }

    @Test
    void starvingCharactersLoseMagicAndFedOnesDoNot() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        Elf starving = new Elf("Pim", null, 100);
        Elf fed = new Elf("Tilda", null, 90);
        place(workshop, starving, fed);
        starving.increaseHunger(RandomEvents.STARVING_THRESHOLD);

        new RandomEvents(List.of(workshop), NEVER).penalizeStarving();

        assertEquals(-RandomEvents.STARVING_MAGIC_LOSS, starving.getChristmasMagic());
        assertEquals(0, fed.getChristmasMagic());
    }

    @Test
    void prankChangesMagicOfIdleHumanoidsAndCreaturesButNotOfWorkers() throws Exception {
        Playground playground = new Playground("Jeux", 10, 4);
        Elf prankster = new Elf("Pim", null, 100);
        PostalElf idle = new PostalElf("Poe", null, 80);
        Reindeers reindeer = new Reindeers("Comète", null, 5);
        place(playground, prankster, idle, reindeer);

        new RandomEvents(List.of(playground), ALWAYS).runPranks();

        assertTrue(prankster.isPrankster());
        assertEquals(RandomEvents.PRANK_MAGIC, idle.getChristmasMagic());
        assertEquals(-RandomEvents.PRANK_MAGIC, reindeer.getChristmasMagic());
        assertEquals(0, prankster.getChristmasMagic());

        Workshop workshop = new Workshop("Atelier", 10, 2);
        Elf joker = new Elf("Alba", null, 200);
        ChristmasFairy worker = new ChristmasFairy("Faé", null, 300);
        place(workshop, joker, worker);
        worker.restOrActivate(); // au travail : active dans un lieu de travail

        new RandomEvents(List.of(workshop), ALWAYS).runPranks();

        assertEquals(0, worker.getChristmasMagic());
    }

    @Test
    void pranksterIsTemporary() throws Exception {
        Playground playground = new Playground("Jeux", 10, 1);
        Elf elf = new Elf("Pim", null, 100);
        place(playground, elf);
        RandomEvents events = new RandomEvents(List.of(playground), ALWAYS);

        for (int turn = 0; turn < RandomEvents.PRANKSTER_TURNS; turn++) {
            events.runPranks();
        }

        assertFalse(elf.isPrankster());
    }

    @Test
    void funeralEncounterDevoursAHumanoidAndShocksTheOtherHumanoids() throws Exception {
        Playground playground = new Playground("Jeux", 10, 4);
        Lycanthrope wolf = new Lycanthrope("Fenrir", null, 40);
        Elf victim = new Elf("Pim", null, 100);
        PostalElf witness = new PostalElf("Poe", null, 80);
        place(playground, victim, witness, wolf);

        new RandomEvents(List.of(playground), ALWAYS).funeralEncounter();

        assertFalse(playground.getPresentCharacters().contains(victim));
        assertNull(victim.getCurrentBuilding());
        assertEquals(-RandomEvents.FUNERAL_MAGIC_LOSS, witness.getChristmasMagic());
        assertEquals(0, wolf.getChristmasMagic());
    }

    @Test
    void lycanthropeJoinsHumanoidsWhenTheBuildingAcceptsIt() throws Exception {
        Enclosure pen = new Enclosure("Enclos", 10, 1, true);
        Playground playground = new Playground("Jeux", 10, 4);
        Lycanthrope wolf = new Lycanthrope("Fenrir", null, 40);
        place(pen, wolf);
        place(playground, new Elf("Pim", null, 100), new PostalElf("Poe", null, 80));

        new RandomEvents(List.of(pen, playground), ALWAYS).funeralEncounter();

        assertSame(playground, wolf.getCurrentBuilding());
        assertEquals(2, playground.getPresentCharactersNumber()); // 1 humanoïde dévoré + le loup en plus
    }

    @Test
    void lycanthropeCannotReachBuildingsForbiddenToCreatures() throws Exception {
        Enclosure pen = new Enclosure("Enclos", 10, 1, true);
        Workshop workshop = new Workshop("Atelier", 10, 2);
        Lycanthrope wolf = new Lycanthrope("Fenrir", null, 40);
        Elf elf = new Elf("Pim", null, 100);
        place(pen, wolf);
        place(workshop, elf);

        new RandomEvents(List.of(pen, workshop), ALWAYS).funeralEncounter();

        assertSame(pen, wolf.getCurrentBuilding());
        assertSame(workshop, elf.getCurrentBuilding());
        assertEquals(0, elf.getChristmasMagic());
    }

    @Test
    void noFuneralEncounterWhenTheDrawFails() throws Exception {
        Playground playground = new Playground("Jeux", 10, 3);
        Elf elf = new Elf("Pim", null, 100);
        place(playground, elf, new Lycanthrope("Fenrir", null, 40));

        new RandomEvents(List.of(playground), NEVER).funeralEncounter();

        assertSame(playground, elf.getCurrentBuilding());
        assertEquals(0, elf.getChristmasMagic());
    }

    @Test
    void advanceTimeLeavesAConsistentVillage() throws Exception {
        Playground playground = new Playground("Jeux", 10, 5);
        Workshop workshop = new Workshop("Atelier", 10, 3);
        ClockTower tower = new ClockTower("Tour", 10);
        place(playground, new Lycanthrope("Fenrir", null, 40), new PostalElf("Poe", null, 80));
        place(workshop, new Elf("Pim", null, 100), new ChristmasFairy("Faé", null, 300));
        List<Building> buildings = List.of(playground, workshop, tower);
        RandomEvents events = new RandomEvents(buildings, new Random(42));

        for (int turn = 0; turn < 30; turn++) {
            events.advanceTime();
        }

        for (Building building : buildings) {
            assertTrue(building.getPresentCharactersNumber() <= building.getCapacity() + 1); // +1 : loup venu en visite
            for (Character character : building.getPresentCharacters()) {
                assertSame(building, character.getCurrentBuilding());
                assertTrue(character.getHunger() >= 0 && character.getHunger() <= Character.MAX_HUNGER);
            }
        }
    }
}
