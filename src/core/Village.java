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
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import food.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Le village : contient le Père Noël et les bâtiments, et pilote la simulation. */
public class Village {
    private static final int SANTA_ACTIONS_PER_TURN = 5;
    private static final int WINNING_MAGIC = 500;
    private static final int LOSING_MAGIC = -100;
    private static final String[] FOODS = {
            "biscuit", "chocolat chaud", "guimauve", "gruau d'avoine", "sucre d'orge", "bonbon"
    };

    private final double maxSurface;
    private final int maxCapacity;
    private final List<Building> buildings;
    private final SantaClaus santa = SantaClaus.getInstance();   // relation « has »
    private final GameClock clock = GameClock.getInstance();
    private final Random random = new Random();
    private int turn = 0;
    private int actionsLeft = 0;

    public Village(double maxSurface, int maxCapacity, List<Building> buildings) {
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
                        + " magie=" + c.getChristmasMagic());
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

    // ------------------------------------------------------------------ Simulation

    /**
     * Joue un tour : le temps avance d'un jour, le village évolue tout seul,
     * puis le Père Noël récupère ses actions pour ce tour.
     */
    public void playTurn() {
        if (turn > 0) {
            clock.advance();
        }
        turn++;
        System.out.println("========== TOUR " + turn + " - " + clock + " ==========");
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
        randomizeCleanliness();
        refillReserves();
        Set<Character> noisy = randomNoises();
        funeralEncounters(noisy);
    }

    /** Chaque personnage fait automatiquement l'activité de son bâtiment. */
    private void performActivities() {
        for (Building b : buildings) {
            for (Character c : new ArrayList<>(b.getPresentCharacters())) {
                b.performActivity(c);
            }
        }
        // Les enfants visiteurs se divertissent partout où ils vont.
        for (Character c : getAllCharacters()) {
            if (c instanceof VisitorChild child) {
                child.haveFun();
            }
        }
    }

    /** Affame et fatigue aléatoirement certains personnages. */
    private void randomizeCharacters() {
        for (Character c : getAllCharacters()) {
            if (random.nextInt(3) == 0) {
                c.increaseHunger(10 + random.nextInt(20));
            }
            if (!c.isResting() && random.nextInt(4) == 0) {
                c.restOrActivate();   // le personnage est fatigué et se met au repos
            }
            if (c.getHunger() > 50) {
                c.updateMagic(-5);    // un personnage affamé perd de la magie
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
                String food = FOODS[random.nextInt(FOODS.length)];
                int stored = reserve.store(food, 1 + random.nextInt(10));
                System.out.println(reserve.getName() + " reçoit " + stored + " " + food + ".");
            }
        }
    }

    /** Certains personnages font du bruit. */
    private Set<Character> randomNoises() {
        Set<Character> noisy = new HashSet<>();
        for (Character c : getAllCharacters()) {
            if (random.nextInt(5) == 0) {
                c.makeNoise(c.getName() + " fait du bruit !");
                noisy.add(c);
            }
        }
        return noisy;
    }

    /**
     * Rencontres funèbres : dans un bâtiment où se trouvent créatures et humanoïdes,
     * une créature peut dévorer un humanoïde (surtout s'il se repose, ou s'il est bruyant,
     * et surtout s'il y a un lycanthrope). Les humanoïdes témoins perdent beaucoup de magie.
     */
    private void funeralEncounters(Set<Character> noisy) {
        for (Building b : buildings) {
            List<Humanoid> humanoids = new ArrayList<>();
            boolean hasCreature = false;
            boolean hasLycanthrope = false;
            for (Character c : b.getPresentCharacters()) {
                if (c instanceof Humanoid h) {
                    humanoids.add(h);
                } else if (c instanceof Creature) {
                    hasCreature = true;
                    hasLycanthrope |= c instanceof Lycanthrope;
                }
            }
            if (!hasCreature || humanoids.isEmpty()) {
                continue;
            }

            Humanoid victim = chooseVictim(humanoids, noisy);
            double chance = 0.05;
            if (victim.isResting()) {
                chance += 0.15;
            } else if (noisy.contains(victim)) {
                chance += 0.05;
            }
            if (hasLycanthrope) {
                chance += 0.10;
            }
            if (random.nextDouble() >= chance) {
                continue;
            }

            b.withdraw(victim);
            victim.setCurrentBuilding(null);
            System.out.println("Rencontre funèbre dans " + b.getName() + " : " + victim.getName() + " a été dévoré !");
            for (Character witness : b.getPresentCharacters()) {
                if (witness instanceof Humanoid) {
                    witness.updateMagic(-30);
                }
            }
        }
    }

    /** Priorité aux humanoïdes au repos, puis aux bruyants, sinon au hasard. */
    private Humanoid chooseVictim(List<Humanoid> humanoids, Set<Character> noisy) {
        for (Humanoid h : humanoids) {
            if (h.isResting()) {
                return h;
            }
        }
        for (Humanoid h : humanoids) {
            if (noisy.contains(h)) {
                return h;
            }
        }
        return humanoids.get(random.nextInt(humanoids.size()));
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
        Workshop workshop = new Workshop("Atelier", 150, 10);
        PostOffice postOffice = new PostOffice("Bureau de poste", 60, 5);
        ToyShop toyShop = new ToyShop("Boutique de jouets", 70, 10);
        Enclosure enclosure = new Enclosure("Enclos des rennes", 300, 10, true);
        Confectionery confectionery = new Confectionery("Confiserie", 80, 15, new Food("biscuit", 10));
        Playground playground = new Playground("Aire de jeux", 200, 20);
        MagicSchool magicSchool = new MagicSchool("École de magie", 120, 10);

        List<Building> buildings = List.of(
                new SantaClausHouse("Maison du Père Noël", 200),
                new ClockTower("Tour de l'horloge", 50),
                new DormitoryChalet("Chalet dortoir", 100, 10),
                enclosure, confectionery, workshop, postOffice, magicSchool, toyShop, playground,
                new Reserve("Réserve", 50, 100));

        try {
            workshop.moveTo(new Elf("Pip", Gender.MALE, 120));
            workshop.moveTo(new ChristmasFairy("Clochette", Gender.FEMALE, 300));
            postOffice.moveTo(new PostalElf("Hermès", Gender.MALE, 90));
            toyShop.moveTo(new VisitorChild("Léo", Gender.MALE, 8));
            enclosure.moveTo(new Reindeers("Tornade", Gender.FEMALE, 6));
            playground.moveTo(new VisitorChild("Inès", Gender.FEMALE, 7));
            playground.moveTo(new LivingSnowman("Olaf", Gender.MALE, 1));
            confectionery.moveTo(new Elf("Bilbo", Gender.MALE, 200));
            confectionery.moveTo(new Lycanthrope("Fenrir", Gender.MALE, 40));
            magicSchool.moveTo(new ChristmasFairy("Aurore", Gender.FEMALE, 150));
        } catch (AccessDeniedException | CapacityExceededException e) {
            throw new IllegalStateException("Village de départ invalide : " + e.getMessage(), e);
        }
        return new Village(5000, 200, buildings);
    }
}