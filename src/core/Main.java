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
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import food.Food;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Point d'entrée : construit un village de départ puis lance la simulation interactive. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        List<Building> buildings = createBuildings();
        Village village = new Village(2000, 40, buildings);

        // System.in n'est fermé qu'à la fin du programme, avec le Scanner.
        try (Scanner scanner = new Scanner(System.in)) {
            new Simulation(village, buildings, scanner).run();
        }
    }

    /**
     * Scénario de départ. Le sexe est laissé à null : l'énumération {@code Gender} ne contient
     * encore aucune valeur, donc le chalet n'a pas de mixité à contrôler.
     */
    private static List<Building> createBuildings() {
        List<Building> buildings = new ArrayList<>();

        buildings.add(new SantaClausHouse("Maison du Père Noël", 120));
        buildings.add(new ClockTower("Tour de l'horloge", 40));
        buildings.add(new Reserve("Réserve", 60, 50));

        DormitoryChalet chalet = new DormitoryChalet("Chalet dortoir", 80, 3);
        place(chalet, new Elf("Pim", null, 120), new Elf("Tilda", null, 95));
        buildings.add(chalet);

        Workshop workshop = new Workshop("Atelier de fabrication", 150, 3);
        place(workshop, new Elf("Alba", null, 210), new ChristmasFairy("Faé", null, 300));
        buildings.add(workshop);

        PostOffice postOffice = new PostOffice("Bureau de poste", 50, 2);
        place(postOffice, new PostalElf("Poe", null, 88));
        buildings.add(postOffice);

        buildings.add(new ToyShop("Boutique de jouets", 70, 4));

        Playground playground = new Playground("Aire de jeux", 100, 4);
        place(playground, new VisitorChild("Léa", null, 8));
        buildings.add(playground);

        Confectionery confectionery = new Confectionery("Confiserie", 60, 3, new Food("Biscuit", 10));
        buildings.add(confectionery);

        MagicSchool school = new MagicSchool("École de magie", 90, 3);
        place(school, new LivingSnowman("Flocon", null, 4));
        buildings.add(school);

        Enclosure reindeerPen = new Enclosure("Enclos des rennes", 200, 3, false);
        place(reindeerPen, new Reindeers("Comète", null, 7), new Reindeers("Éclair", null, 6));
        buildings.add(reindeerPen);

        Enclosure wolfPen = new Enclosure("Enclos des lycanthropes", 120, 2, true);
        place(wolfPen, new Lycanthrope("Fenrir", null, 40));
        buildings.add(wolfPen);

        Enclosure spiritPen = new Enclosure("Enclos des esprits du Nord", 120, 2, false);
        place(spiritPen, new NorthSpirit("Aurore", null, 900));
        buildings.add(spiritPen);

        return buildings;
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