package core;

import building.Building;
import character.Character;
import character.creature.Creature;
import character.creature.LivingSnowman;
import character.creature.Lycanthrope;
import character.creature.NorthSpirit;
import character.creature.Reindeers;
import character.humanoid.Elf;
import character.humanoid.Humanoid;
import enumeration.Prank;
import exception.AccessDeniedException;
import exception.CapacityExceededException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * « Aspect temporel » du village : tout ce qui arrive à la fin d'un tour, de façon aléatoire.
 * Toutes les probabilités et amplitudes ci-dessous sont des hypothèses de simulation (le TD n'en fixe aucune).
 * Le {@link Random} est injecté pour pouvoir rejouer ou tester une partie.
 */
final class RandomEvents {

    static final double HUNGER_PROBABILITY = 0.6;
    static final int HUNGER_MIN = 5;
    static final int HUNGER_MAX = 15;
    static final double FATIGUE_PROBABILITY = 0.1;
    static final double NOISE_PROBABILITY = 0.25;
    static final double PRANKSTER_PROBABILITY = 0.15;
    static final int PRANKSTER_TURNS = 2;
    /** Variation « légère » de magie due à une farce perçue. */
    static final int PRANK_MAGIC = 2;
    static final double FUNERAL_PROBABILITY = 0.25;
    /** Baisse « drastique » de magie des humanoïdes qui assistent à une rencontre funèbre. */
    static final int FUNERAL_MAGIC_LOSS = 30;
    static final int STARVING_THRESHOLD = 50;
    static final int STARVING_MAGIC_LOSS = 10;

    private final List<Building> buildings;
    private final Random random;
    private final Set<Character> noisyThisTurn = new HashSet<>();
    private final Map<Elf, Integer> prankTurnsLeft = new HashMap<>();

    RandomEvents(List<Building> buildings, Random random) {
        if (buildings == null || random == null) {
            throw new IllegalArgumentException("Les bâtiments et le générateur aléatoire sont obligatoires.");
        }
        this.buildings = List.copyOf(buildings);
        this.random = random;
    }

    /** Enchaîne tous les événements d'un tour. */
    void advanceTime() {
        noisyThisTurn.clear();
        performAutomaticActivities();
        increaseHunger();
        tireCharacters();
        makeNoises();
        meltSnowmen();
        runPranks();
        funeralEncounter();
        penalizeStarving();
    }

    // ------------------------------------------------------------------ événements

    /** Tant qu'un personnage est dans un bâtiment, il y effectue ses activités (magie, repas, repos...). */
    void performAutomaticActivities() {
        for (Building building : buildings) {
            for (Character character : List.copyOf(building.getPresentCharacters())) {
                if (!isInert(character)) {
                    building.performActivity(character);
                }
            }
        }
    }

    void increaseHunger() {
        for (Character character : activeCharacters()) {
            if (random.nextDouble() < HUNGER_PROBABILITY) {
                character.increaseHunger(HUNGER_MIN + random.nextInt(HUNGER_MAX - HUNGER_MIN + 1));
            }
        }
    }

    void tireCharacters() {
        for (Character character : activeCharacters()) {
            if (!character.isResting() && random.nextDouble() < FATIGUE_PROBABILITY) {
                character.restOrActivate();
                System.out.println(character.getName() + " est fatigué et se repose.");
            }
        }
    }

    void makeNoises() {
        for (Character character : activeCharacters()) {
            if (random.nextDouble() < NOISE_PROBABILITY) {
                character.makeNoise(character.getName() + " : " + soundOf(character));
                noisyThisTurn.add(character);
            }
        }
    }

    /** Un bonhomme de neige vivant qui reste trop longtemps en intérieur (bâtiment fermé) fond. */
    void meltSnowmen() {
        for (Building building : buildings) {
            for (Character character : List.copyOf(building.getPresentCharacters())) {
                if (character instanceof LivingSnowman && !isInert(character)) {
                    LivingSnowman snowman = (LivingSnowman) character;
                    snowman.spendTurn(!building.isOpen());
                    if (snowman.isMelted()) {
                        System.out.println(snowman.getName() + " a fondu : trop longtemps à l'intérieur de "
                                + building.getName() + " !");
                    }
                }
            }
        }
    }

    /** Certains lutins deviennent temporairement farceurs ; leurs farces sont perçues par les occupants du lieu. */
    void runPranks() {
        for (Building building : buildings) {
            for (Character character : List.copyOf(building.getPresentCharacters())) {
                if (character instanceof Elf) {
                    updatePrankster((Elf) character, building);
                }
            }
        }
    }

    private void updatePrankster(Elf elf, Building building) {
        Integer turnsLeft = prankTurnsLeft.get(elf);
        if (turnsLeft == null) {
            if (elf.isPrankster()) {
                turnsLeft = PRANKSTER_TURNS; // déjà farceur avant la simulation
            } else if (random.nextDouble() < PRANKSTER_PROBABILITY) {
                elf.pranksterOrNot();
                turnsLeft = PRANKSTER_TURNS;
                System.out.println(elf.getName() + " se transforme en lutin farceur !");
            } else {
                return;
            }
        }
        playPrank(elf, building);
        if (turnsLeft <= 1) {
            prankTurnsLeft.remove(elf);
            if (elf.isPrankster()) {
                elf.pranksterOrNot();
            }
            System.out.println(elf.getName() + " n'est plus farceur.");
        } else {
            prankTurnsLeft.put(elf, turnsLeft - 1);
        }
    }

    private void playPrank(Elf prankster, Building building) {
        Prank prank = Prank.values()[random.nextInt(Prank.values().length)];
        System.out.println(prankster.getName() + " fait une farce (" + prank.getDescription() + ") dans "
                + building.getName() + ".");
        for (Character witness : building.getPresentCharacters()) {
            if (witness == prankster || isInert(witness)) {
                continue;
            }
            if (witness instanceof Humanoid && !isWorking(witness, building)) {
                witness.updateMagic(PRANK_MAGIC);
            } else if (witness instanceof Creature) {
                witness.updateMagic(-PRANK_MAGIC);
            }
        }
    }

    /**
     * Rencontre funèbre : une créature (surtout un lycanthrope, qui peut se rendre là où sont les humanoïdes si
     * le bâtiment l'accepte) dévore un humanoïde, de préférence au repos ou bruyant. L'humanoïde dévoré quitte
     * le village ; les humanoïdes présents perdent beaucoup de magie.
     */
    void funeralEncounter() {
        if (random.nextDouble() >= FUNERAL_PROBABILITY) {
            return;
        }
        Lycanthrope wolf = randomLycanthrope();
        if (wolf != null) {
            joinHumanoids(wolf);
        }
        List<Building> scenes = new ArrayList<>();
        for (Building building : buildings) {
            if (!humanoidsIn(building).isEmpty() && !predatorsIn(building).isEmpty()) {
                scenes.add(building);
            }
        }
        if (scenes.isEmpty()) {
            return;
        }
        Building scene = scenes.get(random.nextInt(scenes.size()));
        Character predator = pickWeighted(predatorsIn(scene), c -> c instanceof Lycanthrope ? 3 : 1);
        List<Character> attendees = humanoidsIn(scene);
        Character victim = pickWeighted(attendees,
                c -> 1 + (c.isResting() ? 2 : 0) + (noisyThisTurn.contains(c) ? 1 : 0));

        System.out.println("Rencontre funèbre dans " + scene.getName() + " : " + predator.getName()
                + " dévore " + victim.getName() + " !");
        scene.withdraw(victim);
        victim.setCurrentBuilding(null);
        for (Character attendee : attendees) {
            if (attendee != victim) {
                attendee.updateMagic(-FUNERAL_MAGIC_LOSS);
            }
        }
    }

    private void joinHumanoids(Lycanthrope wolf) {
        List<Building> candidates = new ArrayList<>();
        for (Building building : buildings) {
            if (building != wolf.getCurrentBuilding() && !humanoidsIn(building).isEmpty()) {
                candidates.add(building);
            }
        }
        Collections.shuffle(candidates, random);
        for (Building building : candidates) {
            try {
                building.moveTo(wolf);
                System.out.println(wolf.getName() + " se rend dans " + building.getName() + ".");
                return;
            } catch (AccessDeniedException | CapacityExceededException e) {
                // condition non remplie (accès ou capacité) : on essaie un autre bâtiment
            }
        }
    }

    /** Les personnages très affamés perdent un peu de magie. */
    void penalizeStarving() {
        int starving = 0;
        for (Character character : activeCharacters()) {
            if (character.getHunger() >= STARVING_THRESHOLD) {
                character.updateMagic(-STARVING_MAGIC_LOSS);
                starving++;
            }
        }
        if (starving > 0) {
            System.out.println(starving + " personnage(s) affamé(s) perdent de la magie de Noël.");
        }
    }

    // ------------------------------------------------------------------ utilitaires

    boolean isNoisy(Character character) {
        return noisyThisTurn.contains(character);
    }

    /** Un bonhomme de neige fondu n'est plus un personnage actif de la simulation. */
    static boolean isInert(Character character) {
        return character instanceof LivingSnowman && ((LivingSnowman) character).isMelted();
    }

    /** « Au travail » : actif dans un lieu de travail. */
    private static boolean isWorking(Character character, Building building) {
        return building.isWorkplace() && !character.isResting();
    }

    private List<Character> activeCharacters() {
        List<Character> result = new ArrayList<>();
        for (Building building : buildings) {
            for (Character character : building.getPresentCharacters()) {
                if (!isInert(character)) {
                    result.add(character);
                }
            }
        }
        return result;
    }

    private static List<Character> humanoidsIn(Building building) {
        List<Character> result = new ArrayList<>();
        for (Character character : building.getPresentCharacters()) {
            if (character instanceof Humanoid) {
                result.add(character);
            }
        }
        return result;
    }

    private static List<Character> predatorsIn(Building building) {
        List<Character> result = new ArrayList<>();
        for (Character character : building.getPresentCharacters()) {
            if (character instanceof Creature && !isInert(character)) {
                result.add(character);
            }
        }
        return result;
    }

    private Lycanthrope randomLycanthrope() {
        List<Character> wolves = new ArrayList<>();
        for (Character character : activeCharacters()) {
            if (character instanceof Lycanthrope) {
                wolves.add(character);
            }
        }
        return wolves.isEmpty() ? null : (Lycanthrope) wolves.get(random.nextInt(wolves.size()));
    }

    private <T> T pickWeighted(List<T> items, ToIntFunction<T> weight) {
        int total = 0;
        for (T item : items) {
            total += weight.applyAsInt(item);
        }
        int roll = random.nextInt(total);
        for (T item : items) {
            roll -= weight.applyAsInt(item);
            if (roll < 0) {
                return item;
            }
        }
        return items.get(items.size() - 1);
    }

    private static String soundOf(Character character) {
        if (character instanceof Reindeers) {
            return "drelin-drelin (grelots) !";
        }
        if (character instanceof Lycanthrope) {
            return "Aouuuuh !";
        }
        if (character instanceof LivingSnowman) {
            return "crouic-crouic !";
        }
        if (character instanceof NorthSpirit) {
            return "whouuuu...";
        }
        if (character instanceof Elf) {
            return "hihi !";
        }
        return "oh là là !";
    }
}
