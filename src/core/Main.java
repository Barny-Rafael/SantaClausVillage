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
import character.creature.LivingSnowman;
import character.creature.Lycanthrope;
import character.creature.NorthSpirit;
import character.creature.Reindeers;
import character.humanoid.ChristmasFairy;
import character.humanoid.Elf;
import character.humanoid.PostalElf;
import character.humanoid.VisitorChild;
import enumeration.Gender;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import food.Food;
import food.FoodType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Point d'entrée : construit un village de départ puis lance la simulation interactive.
 * Argument optionnel : une graine entière pour rejouer exactement la même partie.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Random random = createRandom(args);
        List<Building> buildings = createBuildings(random);
        Village village = new Village(2000, 40, buildings);

        // System.in n'est fermé qu'à la fin du programme, avec le Scanner.
        try (Scanner scanner = new Scanner(System.in)) {
            new Simulation(village, buildings, scanner, random).run();
        }
    }

    private static Random createRandom(String[] args) {
        if (args.length > 0) {
            try {
                return new Random(Long.parseLong(args[0]));
            } catch (NumberFormatException e) {
                System.out.println("Graine invalide (« " + args[0] + " »), tirage aléatoire utilisé à la place.");
            }
        }
        return new Random();
    }

    /**
     * Scénario de départ. Le sexe de chaque personnage est tiré au hasard ; les occupants du chalet
     * dortoir (non mixte) partagent le même sexe tiré au hasard, sinon le chalet les refuserait.
     */
    private static List<Building> createBuildings(Random random) {
        List<Building> buildings = new ArrayList<>();

        buildings.add(new SantaClausHouse("Maison du Père Noël", 120));
        buildings.add(new ClockTower("Tour de l'horloge", 40));
        buildings.add(new Reserve("Réserve", 60, 50));

        DormitoryChalet chalet = new DormitoryChalet("Chalet dortoir", 80, 3);
        Gender chaletGender = randomGender(random);
        place(chalet, new Elf("Pim", chaletGender, 120), new Elf("Tilda", chaletGender, 95));
        buildings.add(chalet);

        Workshop workshop = new Workshop("Atelier de fabrication", 150, 3);
        place(workshop, new Elf("Alba", randomGender(random), 210),
                new ChristmasFairy("Faé", randomGender(random), 300));
        buildings.add(workshop);

        PostOffice postOffice = new PostOffice("Bureau de poste", 50, 2);
        place(postOffice, new PostalElf("Poe", randomGender(random), 88));
        buildings.add(postOffice);

        buildings.add(new ToyShop("Boutique de jouets", 70, 4));

        Playground playground = new Playground("Aire de jeux", 100, 4);
        place(playground, new VisitorChild("Léa", randomGender(random), 8));
        buildings.add(playground);

        buildings.add(new Confectionery("Confiserie des biscuits", 60, 3, new Food(FoodType.BISCUIT)));
        buildings.add(new Confectionery("Buvette du chocolat chaud", 40, 3, new Food(FoodType.HOT_CHOCOLATE)));

        // Le bonhomme de neige fond s'il reste trop longtemps dans un bâtiment fermé.
        MagicSchool school = new MagicSchool("École de magie", 90, 3);
        place(school, new LivingSnowman("Flocon", randomGender(random), 4));
        buildings.add(school);

        Enclosure reindeerPen = new Enclosure("Enclos des rennes", 200, 3, false);
        place(reindeerPen, new Reindeers("Comète", randomGender(random), 7),
                new Reindeers("Éclair", randomGender(random), 6));
        buildings.add(reindeerPen);

        Enclosure wolfPen = new Enclosure("Enclos des lycanthropes", 120, 2, true);
        place(wolfPen, new Lycanthrope("Fenrir", randomGender(random), 40));
        buildings.add(wolfPen);

        Enclosure spiritPen = new Enclosure("Enclos des esprits du Nord", 120, 2, false);
        place(spiritPen, new NorthSpirit("Aurore", randomGender(random), 900));
        buildings.add(spiritPen);

        return buildings;
    }

    private static Gender randomGender(Random random) {
        Gender[] genders = Gender.values();
        return genders[random.nextInt(genders.length)];
    }

    private static void place(Building building, Character... characters) {
        for (Character character : characters) {
            try {
                building.moveTo(character);
            } catch (AccessDeniedException | CapacityExceededException e) {
                throw new IllegalStateException("Scénario initial invalide : " + e.getMessage(), e);
            }
        }
    }
}
