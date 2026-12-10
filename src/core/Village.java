package core;

import building.Building;
import building.ClockTower;
import building.Confectionery;
import building.DormitoryChalet;
import building.Enclosure;
import building.MagicSchool;
import building.Playground;
import building.PostOffice;
import building.Reserve;
import building.SantaClausHouse;
import building.ToyShop;
import building.Workshop;
import character.Character;
import character.creature.Creature;
import character.creature.LivingSnowman;
import character.creature.Lycanthrope;
import character.creature.Reindeers;
import character.humanoid.ChristmasFairy;
import character.humanoid.Elf;
import character.humanoid.Humanoid;
import character.humanoid.PostalElf;
import character.humanoid.VisitorChild;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import enumeration.Prank;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import food.Food;
import food.FoodType;
import pack.Colony;
import pack.Pack;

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
 * Le village : contient le Père Noël et les bâtiments, et pilote la simulation.
 *
 * <p>Chaque tour (un jour), le village évolue tout seul ({@link #nextTurn()}) puis le Père Noël reçoit ses
 * actions. Événements simulés : activités automatiques, faim et fatigue, fonte des bonshommes de neige,
 * lutins farceurs et farces, saleté des bâtiments, stocks des réserves, bruits, lycanthropes qui se rendent
 * auprès des humanoïdes, rencontres funèbres et anniversaires au changement d'année.</p>
 *
 * <p>Les probabilités et amplitudes sont des hypothèses de simulation (le TD n'en fixe aucune).
 * Le {@link Random} peut être imposé pour rejouer une partie.</p>
 */
public class Village {
    private static final int SANTA_ACTIONS_PER_TURN = 5;
    private static final int WINNING_MAGIC = 500;
    private static final int LOSING_MAGIC = -100;

    private static final int STARVING_THRESHOLD = 50;
    private static final int STARVING_MAGIC_LOSS = 10;
    private static final double PRANKSTER_CHANCE = 0.12;
    private static final int PRANKSTER_TURNS = 2;
    /** Variation « légère » de magie due à une farce perçue. */
    private static final int PRANK_MAGIC = 2;
    private static final double LYCANTHROPE_WANDER_CHANCE = 0.3;
    /** Baisse « drastique » de magie des humanoïdes qui assistent à une rencontre funèbre. */
    private static final int FUNERAL_MAGIC_LOSS = 30;

    private final double maxSurface;
    private final int maxCapacity;
    private final List<Building> buildings;
    private final SantaClaus santa = SantaClaus.getInstance();   // relation « has »
    private final GameClock clock = GameClock.getInstance();
    private final Random random;
    private final Map<Elf, Integer> prankTurnsLeft = new HashMap<>();
    private final Colony colony = new Colony(new ArrayList<>());
    private int turn = 0;
    private int actionsLeft = 0;

    public Village(double maxSurface, int maxCapacity, List<Building> buildings) {
        this(maxSurface, maxCapacity, buildings, new Random());
    }

    /** Comme le constructeur précédent, avec un générateur aléatoire imposé (parties rejouables). */
    public Village(double maxSurface, int maxCapacity, List<Building> buildings, Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Le générateur aléatoire est obligatoire.");
        }
        double totalArea = 0;
        int totalCapacity = 0;
        for (Building b : buildings) {
            totalArea += b.getArea();
            totalCapacity += b.getCapacity();
        }
        if (totalArea > maxSurface) {
            throw new IllegalArgumentException("Les bâtiments dépassent la superficie maximale du village.");
        }
        if (totalCapacity > maxCapacity) {
            throw new IllegalArgumentException("Les bâtiments dépassent la capacité d'accueil maximale du village.");
        }
        this.maxSurface = maxSurface;
        this.maxCapacity = maxCapacity;
        this.buildings = new ArrayList<>(buildings);
        this.random = random;
    }

    // ------------------------------------------------------------------ Affichage

    /** Tous les personnages présents dans le village. */
    public List<Character> getAllCharacters() {
        List<Character> all = new ArrayList<>();
        for (Building b : buildings) {
            all.addAll(b.getPresentCharacters());
        }
        return all;
    }

    /** Nombre de personnages présents dans le village. */
    public int getCharacterCount() {
        int count = 0;
        for (Building b : buildings) {
            count += b.getPresentCharactersNumber();
        }
        return count;
    }

    public void displayCharacterCount() {
        System.out.println("Personnages présents au village : " + getCharacterCount());
    }

    /** Affiche les personnages de tous les bâtiments. */
    public void displayAllCharacters() {
        for (Building b : buildings) {
            System.out.println("== " + b.getName());
            for (Character c : b.getPresentCharacters()) {
                System.out.println("   - " + c.getName() + " (" + c.getClass().getSimpleName()
                        + ") faim=" + c.getHunger() + " repos=" + c.isResting()
                        + " magie=" + c.getChristmasMagic() + statusOf(c));
            }
        }
    }

    /** Affiche l'état général du village. */
    public void displayVillageStatus() {
        System.out.println("Village - surface max : " + maxSurface + " - capacité max : " + maxCapacity);
        System.out.println("Date : " + clock);
        displayCharacterCount();
        System.out.println("Magie de Noël totale : " + getTotalMagic());
        displayAllCharacters();
    }

    /** Mention éventuelle (farceur, fondu) à ajouter à la description d'un personnage. */
    public static String statusOf(Character c) {
        if (c instanceof Elf elf && elf.isPrankster()) {
            return " [farceur]";
        }
        if (c instanceof LivingSnowman snowman && snowman.isMelted()) {
            return " [FONDU]";
        }
        return "";
    }

    /** Magie totale, calculée par la tour de l'horloge si elle existe. */
    public int getTotalMagic() {
        for (Building b : buildings) {
            if (b instanceof ClockTower tower) {
                return tower.computeTotalChristmasMagic(getAllCharacters());
            }
        }
        int total = 0;
        for (Character c : getAllCharacters()) {
            total += c.getChristmasMagic();
        }
        return total;
    }

    // ------------------------------------------------------------------ Actions du Père Noël

    /**
     * Transfère un personnage par l'intermédiaire du Père Noël.
     * L'accès et la capacité sont contrôlés ici, avant tout changement : en cas de refus, rien ne bouge.
     */
    public void transfer(Character character, Building destination)
            throws AccessDeniedException, CapacityExceededException {
        if (character == null || destination == null) {
            throw new IllegalArgumentException("Le personnage et la destination sont obligatoires.");
        }
        if (character.getCurrentBuilding() != destination) {
            destination.checkAccess(character);
            if (destination.getPresentCharactersNumber() >= destination.getCapacity()) {
                throw new CapacityExceededException(destination.getName() + " est complet.");
            }
        }
        santa.transferCharacter(character, destination);
        if (character.getCurrentBuilding() != destination) {
            throw new IllegalStateException("Le déplacement de " + character.getName() + " n'a pas abouti.");
        }
    }

    /**
     * Place un personnage dans un bâtiment (accès et capacité contrôlés, puis retrait de l'ancien bâtiment).
     * Sans effet s'il y est déjà ; rien ne change en cas d'exception.
     */
    void place(Building destination, Character character)
            throws AccessDeniedException, CapacityExceededException {
        if (character.getCurrentBuilding() == destination) {
            return;
        }
        destination.welcomed(character);
        Building previous = character.getCurrentBuilding();
        if (previous != null) {
            previous.withdraw(character);
        }
        character.setCurrentBuilding(destination);
    }

    // ------------------------------------------------------------------ Simulation

    /**
     * Joue un tour : le temps avance d'un jour, le village évolue tout seul,
     * puis le Père Noël récupère ses actions pour ce tour.
     */
    public void playTurn() {
        int yearBefore = clock.getYear();
        if (turn > 0) {
            clock.advance();
        }
        turn++;
        System.out.println("========== TOUR " + turn + " - " + clock + " ==========");
        if (clock.getYear() > yearBefore) {
            celebrateNewYear();
        }
        if (clock.isMatingSeasonStarting()) {
            System.out.println("La saison des amours des lycanthropes commence !");
        }
        nextTurn();
        actionsLeft = SANTA_ACTIONS_PER_TURN;
        System.out.println("Magie de Noël totale : " + getTotalMagic());
        if (isWon()) {
            System.out.println("La magie de Noël est au maximum : la tournée du Père Noël commence. GAGNÉ !");
        } else if (isLost()) {
            System.out.println("La magie de Noël s'est éteinte... PERDU.");
        }
    }

    public boolean isWon() {
        return getTotalMagic() >= WINNING_MAGIC;
    }

    public boolean isLost() {
        return getTotalMagic() <= LOSING_MAGIC;
    }

    public boolean isGameOver() {
        return isWon() || isLost();
    }

    /** Vrai s'il reste au moins une action au Père Noël pour ce tour. */
    public boolean hasActionsLeft() {
        return actionsLeft > 0;
    }

    /** Consomme une action du Père Noël (à appeler seulement après une action réussie). */
    public void useAction() {
        if (actionsLeft > 0) {
            actionsLeft--;
        }
    }

    /** Événements automatiques d'un tour. */
    private void nextTurn() {
        performActivities();
        randomizeCharacters();
        meltSnowmen();
        playPranks();
        randomizeCleanliness();
        refillReserves();
        Set<Character> noisy = randomNoises();
        lycanthropesWander();
        funeralEncounters(noisy);
        colony.nextTurn(getLycanthropes(), clock);
    }

    /** Tous les lycanthropes présents dans le village. */
    public List<Lycanthrope> getLycanthropes() {
        List<Lycanthrope> wolves = new ArrayList<>();
        for (Character c : getAllCharacters()) {
            if (c instanceof Lycanthrope wolf) {
                wolves.add(wolf);
            }
        }
        return wolves;
    }

    public Colony getColony() {
        return colony;
    }

    /** Un bonhomme de neige fondu n'est plus un personnage actif de la simulation. */
    private static boolean isActive(Character c) {
        return !(c instanceof LivingSnowman snowman && snowman.isMelted());
    }

    /** « Au travail » : actif dans un lieu de travail. */
    private static boolean isWorking(Character c, Building b) {
        return (b instanceof Workshop || b instanceof PostOffice) && !c.isResting();
    }

    /** Chaque personnage fait automatiquement l'activité de son bâtiment. */
    private void performActivities() {
        for (Building b : buildings) {
            for (Character c : new ArrayList<>(b.getPresentCharacters())) {
                if (!isActive(c)) {
                    continue;
                }
                b.performActivity(c);
                // Les enfants visiteurs se divertissent partout où ils vont (ToyShop et Playground le font déjà).
                if (c instanceof VisitorChild child && !(b instanceof ToyShop || b instanceof Playground)) {
                    child.haveFun();
                }
            }
        }
    }

    /** Affame et fatigue aléatoirement certains personnages. */
    private void randomizeCharacters() {
        for (Character c : getAllCharacters()) {
            if (!isActive(c)) {
                continue;
            }
            if (random.nextInt(3) == 0) {
                c.increaseHunger(10 + random.nextInt(20));
            }
            if (!c.isResting() && random.nextInt(4) == 0) {
                c.restOrActivate();   // le personnage est fatigué et se met au repos
            }
            if (c.getHunger() > STARVING_THRESHOLD) {
                c.updateMagic(-STARVING_MAGIC_LOSS);    // un personnage affamé perd de la magie
            }
        }
    }

    /** Un bonhomme de neige vivant qui reste trop longtemps dans un bâtiment fermé fond. */
    void meltSnowmen() {
        for (Building b : buildings) {
            for (Character c : new ArrayList<>(b.getPresentCharacters())) {
                if (c instanceof LivingSnowman snowman && !snowman.isMelted()) {
                    snowman.spendTurn(!b.isOpen());
                    if (snowman.isMelted()) {
                        System.out.println(snowman.getName() + " a fondu : trop longtemps à l'intérieur de "
                                + b.getName() + " !");
                    }
                }
            }
        }
    }

    /** Certains lutins deviennent temporairement farceurs ; leurs farces sont perçues par les occupants du lieu. */
    void playPranks() {
        for (Building b : buildings) {
            for (Character c : new ArrayList<>(b.getPresentCharacters())) {
                if (c instanceof Elf elf) {
                    updatePrankster(elf, b);
                }
            }
        }
    }

    private void updatePrankster(Elf elf, Building building) {
        Integer turnsLeft = prankTurnsLeft.get(elf);
        if (turnsLeft == null) {
            if (elf.isPrankster()) {
                turnsLeft = PRANKSTER_TURNS;       // déjà farceur avant la simulation
            } else if (random.nextDouble() < PRANKSTER_CHANCE) {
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

    /** Les farces perçues augmentent un peu la magie des humanoïdes qui ne travaillent pas, et baissent celle des créatures. */
    private void playPrank(Elf prankster, Building building) {
        Prank prank = Prank.values()[random.nextInt(Prank.values().length)];
        System.out.println(prankster.getName() + " fait une farce (" + prank.getDescription() + ") dans "
                + building.getName() + ".");
        for (Character witness : building.getPresentCharacters()) {
            if (witness == prankster || !isActive(witness)) {
                continue;
            }
            if (witness instanceof Humanoid && !isWorking(witness, building)) {
                witness.updateMagic(PRANK_MAGIC);
            } else if (witness instanceof Creature) {
                witness.updateMagic(-PRANK_MAGIC);
            }
        }
    }

    /** Salit aléatoirement certains bâtiments. */
    private void randomizeCleanliness() {
        for (Building b : buildings) {
            if (b instanceof Reserve || random.nextInt(4) != 0) {
                continue;
            }
            if (b.getCleanlinessLevel() == CleanlinessLevel.GOOD) {
                b.setCleanlinessLevel(CleanlinessLevel.AVERAGE);
            } else if (b.getCleanlinessLevel() == CleanlinessLevel.AVERAGE) {
                b.setCleanlinessLevel(CleanlinessLevel.BAD);
            }
        }
    }

    /** Augmente aléatoirement la nourriture des réserves. */
    private void refillReserves() {
        for (Building b : buildings) {
            if (b instanceof Reserve reserve && random.nextBoolean()) {
                String food = FoodType.values()[random.nextInt(FoodType.values().length)].getLabel();
                int stored = reserve.store(food, 1 + random.nextInt(10));
                System.out.println(reserve.getName() + " reçoit " + stored + " " + food + ".");
            }
        }
    }

    /** Certains personnages font du bruit. */
    private Set<Character> randomNoises() {
        Set<Character> noisy = new HashSet<>();
        for (Character c : getAllCharacters()) {
            if (isActive(c) && random.nextInt(5) == 0) {
                c.makeNoise(c.getName() + " fait du bruit !");
                noisy.add(c);
            }
        }
        return noisy;
    }

    /**
     * Les lycanthropes sans meute peuvent se rendre là où se trouvent des humanoïdes, à condition que le
     * bâtiment les accepte (accès et capacité). Les membres d'une meute ne bougent qu'avec leur meute.
     */
    void lycanthropesWander() {
        List<Lycanthrope> wolves = new ArrayList<>();
        for (Character c : getAllCharacters()) {
            if (c instanceof Lycanthrope wolf && wolf.getPack() == null && !wolf.isHuman()) {
                wolves.add(wolf);
            }
        }
        for (Lycanthrope wolf : wolves) {
            if (random.nextDouble() >= LYCANTHROPE_WANDER_CHANCE) {
                continue;
            }
            List<Building> targets = new ArrayList<>();
            for (Building b : buildings) {
                if (b != wolf.getCurrentBuilding() && containsHumanoid(b)) {
                    targets.add(b);
                }
            }
            Collections.shuffle(targets, random);
            for (Building target : targets) {
                try {
                    place(target, wolf);
                    System.out.println(wolf.getName() + " se rend dans " + target.getName() + ".");
                    break;
                } catch (AccessDeniedException | CapacityExceededException e) {
                    // condition non remplie : on essaie un autre bâtiment
                }
            }
        }
    }

    private static boolean containsHumanoid(Building b) {
        for (Character c : b.getPresentCharacters()) {
            if (c instanceof Humanoid) {
                return true;
            }
        }
        return false;
    }

    /**
     * Rencontres funèbres : dans un bâtiment où se trouvent créatures et humanoïdes,
     * une créature peut dévorer un humanoïde (surtout s'il se repose, ou s'il est bruyant,
     * et surtout s'il y a un lycanthrope). Les humanoïdes témoins perdent beaucoup de magie.
     */
    void funeralEncounters(Set<Character> noisy) {
        for (Building b : buildings) {
            List<Character> humanoids = new ArrayList<>();
            List<Character> predators = new ArrayList<>();
            for (Character c : b.getPresentCharacters()) {
                if (c instanceof Humanoid) {
                    humanoids.add(c);
                } else if (c instanceof Creature && isActive(c) && !(c instanceof Lycanthrope wolf && wolf.isHuman())) {
                    predators.add(c);
                }
            }
            if (predators.isEmpty() || humanoids.isEmpty()) {
                continue;
            }

            Character victim = pickWeighted(humanoids,
                    h -> 1 + (h.isResting() ? 2 : 0) + (noisy.contains(h) ? 1 : 0));
            double chance = 0.05;
            if (victim.isResting()) {
                chance += 0.15;
            } else if (noisy.contains(victim)) {
                chance += 0.05;
            }
            boolean hasLycanthrope = false;
            for (Character predator : predators) {
                hasLycanthrope |= predator instanceof Lycanthrope;
            }
            if (hasLycanthrope) {
                chance += 0.10;
            }
            if (random.nextDouble() >= chance) {
                continue;
            }

            Character predator = pickWeighted(predators, p -> p instanceof Lycanthrope ? 3 : 1);
            b.withdraw(victim);
            victim.setCurrentBuilding(null);
            System.out.println("Rencontre funèbre dans " + b.getName() + " : " + predator.getName()
                    + " dévore " + victim.getName() + " !");
            for (Character witness : b.getPresentCharacters()) {
                if (witness instanceof Humanoid) {
                    witness.updateMagic(-FUNERAL_MAGIC_LOSS);
                }
            }
        }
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

    /** Au changement d'année, tout le monde a un an de plus. */
    void celebrateNewYear() {
        System.out.println("Bonne année ! Tout le monde a un an de plus.");
        for (Character c : getAllCharacters()) {
            c.birthday();
        }
    }

    // ------------------------------------------------------------------ Accesseurs

    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    public SantaClaus getSanta() {
        return santa;
    }

    public GameClock getClock() {
        return clock;
    }

    public int getTurn() {
        return turn;
    }

    public int getActionsLeft() {
        return actionsLeft;
    }

    // ------------------------------------------------------------------ Village de départ

    /** Crée le village de départ de la partie. */
    public static Village createDefault() {
        return createDefault(new Random());
    }

    /** Village de départ avec un générateur aléatoire imposé. */
    public static Village createDefault(Random random) {
        Workshop workshop = new Workshop("Atelier", 150, 10);
        PostOffice postOffice = new PostOffice("Bureau de poste", 60, 5);
        ToyShop toyShop = new ToyShop("Boutique de jouets", 70, 10);
        Enclosure enclosure = new Enclosure("Enclos des rennes", 300, 10, true);
        Confectionery confectionery = new Confectionery("Confiserie", 80, 15, new Food(FoodType.BISCUIT));
        Playground playground = new Playground("Aire de jeux", 200, 20);
        MagicSchool magicSchool = new MagicSchool("École de magie", 120, 10);
        Enclosure wolfEnclosure = new Enclosure("Enclos des loups", 300, 20, false);

        List<Building> buildings = List.of(
                new SantaClausHouse("Maison du Père Noël", 200),
                new ClockTower("Tour de l'horloge", 50),
                new DormitoryChalet("Chalet dortoir", 100, 10),
                enclosure, wolfEnclosure, confectionery, workshop, postOffice, magicSchool, toyShop, playground,
                new Reserve("Réserve", 50, 100));

        Village village = new Village(5000, 250, buildings, random);
        try {
            village.place(workshop, new Elf("Pip", Gender.MALE, 120));
            village.place(workshop, new ChristmasFairy("Clochette", Gender.FEMALE, 300));
            village.place(postOffice, new PostalElf("Hermès", Gender.MALE, 90));
            village.place(toyShop, new VisitorChild("Léo", Gender.MALE, 8));
            village.place(enclosure, new Reindeers("Tornade", Gender.FEMALE, 6));
            village.place(playground, new VisitorChild("Inès", Gender.FEMALE, 7));
            village.place(playground, new LivingSnowman("Olaf", Gender.MALE, 1));
            village.place(confectionery, new Elf("Bilbo", Gender.MALE, 200));
            village.place(confectionery, new Lycanthrope("Fenrir", Gender.MALE, 40, false));
            village.place(magicSchool, new ChristmasFairy("Aurore", Gender.FEMALE, 150));
            village.place(magicSchool, new Lycanthrope("Luna", Gender.FEMALE, 30, false));

            List<Lycanthrope> wolves = List.of(
                    new Lycanthrope("Akela", Gender.MALE, 35, false),
                    new Lycanthrope("Raksha", Gender.FEMALE, 30, false),
                    new Lycanthrope("Grisou", Gender.MALE, 25, false),
                    new Lycanthrope("Nymeria", Gender.FEMALE, 22, false),
                    new Lycanthrope("Vieux Loup", Gender.MALE, 65, false));
            for (Lycanthrope wolf : wolves) {
                village.place(wolfEnclosure, wolf);
            }
            village.colony.addPack(new Pack(new ArrayList<>(wolves)));
        } catch (AccessDeniedException | CapacityExceededException e) {
            throw new IllegalStateException("Village de départ invalide : " + e.getMessage(), e);
        }
        return village;
    }
}