package core;

import building.Building;
import building.ClockTower;
import character.Character;
import character.creature.LivingSnowman;
import character.humanoid.Elf;
import enumeration.CleanlinessLevel;
import exception.AccessDeniedException;
import exception.CapacityExceededException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Simulation interactive (menu textuel) du village du Père Noël.
 *
 * <p>À la fin de chaque tour, {@link RandomEvents} fait vivre le village (activités automatiques, faim,
 * fatigue, bruits, fonte des bonshommes de neige, farces, rencontres funèbres). Pendant son tour,
 * le joueur dirige le Père Noël ({@link SantaClaus}) avec un nombre d'actions limité.</p>
 *
 * <p>{@link Village} n'expose pas ses bâtiments : la simulation reçoit donc la liste des bâtiments
 * donnée au village.</p>
 */
public class Simulation {

    /** Hypothèse de simulation : le TD ne fixe aucun seuil. Victoire si la magie totale dépasse cette valeur. */
    public static final int VICTORY_MAGIC_THRESHOLD = 300;
    /** Hypothèse de simulation : défaite si la magie totale passe sous cette valeur. */
    public static final int DEFEAT_MAGIC_THRESHOLD = -100;
    /** Hypothèse de simulation : nombre d'actions « qui modifient l'état » par tour. */
    public static final int ACTIONS_PER_TURN = 3;

    /** Issue de la partie. */
    public enum Outcome { IN_PROGRESS, VICTORY, DEFEAT }

    private static final int INVALID = Integer.MIN_VALUE;

    private final Village village;
    private final List<Building> buildings;
    private final ClockTower clockTower;
    private final Scanner input;
    private final SantaClaus santa = SantaClaus.getInstance();
    private final RandomEvents events;

    private int turn = 1;
    private boolean quitRequested;
    private boolean inputClosed;

    /**
     * @param village   le village (utilisé pour l'affichage détaillé)
     * @param buildings les mêmes bâtiments que ceux donnés au village ; doit contenir une tour de l'horloge
     * @param input     source des choix de l'utilisateur ; n'est jamais fermée par la simulation
     */
    public Simulation(Village village, List<Building> buildings, Scanner input) {
        this(village, buildings, input, new Random());
    }

    /** Comme le constructeur précédent, avec un générateur aléatoire imposé (parties rejouables). */
    public Simulation(Village village, List<Building> buildings, Scanner input, Random random) {
        if (village == null || buildings == null || input == null) {
            throw new IllegalArgumentException("Le village, les bâtiments et l'entrée sont obligatoires.");
        }
        this.village = village;
        this.buildings = List.copyOf(buildings);
        this.input = input;
        this.clockTower = findClockTower(this.buildings);
        this.events = new RandomEvents(this.buildings, random);
    }

    private static ClockTower findClockTower(List<Building> buildings) {
        for (Building building : buildings) {
            if (building instanceof ClockTower) {
                return (ClockTower) building;
            }
        }
        throw new IllegalArgumentException("Le village doit contenir une tour de l'horloge (total de magie).");
    }

    // ------------------------------------------------------------------ boucle principale

    /** Joue jusqu'à la victoire, la défaite, le choix « Quitter » ou la fin de l'entrée. */
    public Outcome run() {
        System.out.println("=== Simulation du village du Père Noël ===");
        System.out.println("Victoire si la magie totale > " + VICTORY_MAGIC_THRESHOLD
                + ", défaite si elle < " + DEFEAT_MAGIC_THRESHOLD + " (seuils choisis pour la simulation).");
        System.out.println("Chaque fin de tour : activités, faim, fatigue, bruits, farces, fonte des bonshommes de neige"
                + " et rencontres funèbres.");

        Outcome outcome = evaluateOutcome();
        while (outcome == Outcome.IN_PROGRESS && !quitRequested && !inputClosed) {
            playTurn();
            outcome = evaluateOutcome();
        }
        conclude(outcome);
        return outcome;
    }

    private void conclude(Outcome outcome) {
        switch (outcome) {
            case VICTORY:
                System.out.println("Victoire ! La magie de Noël suffit : la tournée du Père Noël peut commencer.");
                break;
            case DEFEAT:
                System.out.println("Défaite : la magie de Noël est trop faible, la tournée est annulée.");
                break;
            default:
                System.out.println(inputClosed && !quitRequested
                        ? "Fin de l'entrée : simulation interrompue."
                        : "Simulation interrompue. Au revoir !");
        }
    }

    /** Calcule l'issue à partir de la magie totale du village (via la tour de l'horloge). */
    public Outcome evaluateOutcome() {
        int magic = totalMagic();
        if (magic > VICTORY_MAGIC_THRESHOLD) {
            return Outcome.VICTORY;
        }
        if (magic < DEFEAT_MAGIC_THRESHOLD) {
            return Outcome.DEFEAT;
        }
        return Outcome.IN_PROGRESS;
    }

    public int getTurn() {
        return turn;
    }

    // ------------------------------------------------------------------ gestion d'un tour

    private void playTurn() {
        int actionsLeft = ACTIONS_PER_TURN;
        boolean turnOver = false;
        printTurnSummary(actionsLeft);

        while (!turnOver && !quitRequested && !inputClosed) {
            printMenu(actionsLeft);
            int choice = readNumber("Votre choix :", 0, 6);
            switch (choice) {
                case 1:
                    examineBuilding();
                    break;
                case 2:
                case 3:
                case 4:
                    if (actionsLeft == 0) {
                        System.out.println("Plus d'action disponible ce tour : terminez le tour (6).");
                    } else if (choice == 2 ? maintainBuilding() : choice == 3 ? transferCharacter() : triggerActivity()) {
                        actionsLeft--;
                    }
                    break;
                case 5:
                    village.displayVillageStatus();
                    break;
                case 6:
                    turnOver = true;
                    break;
                case 0:
                    quitRequested = true;
                    break;
                default:
                    break; // choix invalide : déjà signalé par readNumber
            }
        }
        if (turnOver) {
            System.out.println();
            System.out.println("--- Événements de la fin du tour " + turn + " ---");
            events.advanceTime();
            turn++;
        }
    }

    // ------------------------------------------------------------------ actions

    private void examineBuilding() {
        Building building = selectBuilding("Quel bâtiment examiner ?");
        if (building == null) {
            return;
        }
        System.out.println("--- " + building.getName() + " ---");
        santa.examineBuilding(building);
        for (Character character : building.getPresentCharacters()) {
            System.out.println("   * " + describeCharacter(character));
        }
    }

    /** @return vrai si le bâtiment a réellement été nettoyé (l'action est alors décomptée) */
    private boolean maintainBuilding() {
        Building building = selectBuilding("Quel bâtiment entretenir ?");
        if (building == null) {
            return false;
        }
        CleanlinessLevel before = building.getCleanlinessLevel();
        santa.requestMaintenance(building); // seulement si le bâtiment est sale et vide
        if (before == building.getCleanlinessLevel()) {
            System.out.println(building.getName() + " ne peut pas être entretenu : il doit être sale et vide.");
            return false;
        }
        return true;
    }

    /** @return vrai si le transfert a eu lieu */
    private boolean transferCharacter() {
        Building source = selectBuilding("Depuis quel bâtiment ?");
        if (source == null) {
            return false;
        }
        Character character = selectCharacter(source, "Quel personnage transférer ?");
        if (character == null) {
            return false;
        }
        Building destination = selectBuilding("Vers quel bâtiment ?");
        if (destination == null) {
            return false;
        }
        if (destination == source) {
            System.out.println(character.getName() + " est déjà dans " + destination.getName() + ".");
            return false;
        }
        try {
            santa.transferCharacter(character, destination);
        } catch (AccessDeniedException e) {
            System.out.println("Transfert refusé : " + e.getMessage());
            return false;
        } catch (CapacityExceededException e) {
            System.out.println("Transfert impossible : " + e.getMessage());
            return false;
        }
        System.out.println(character.getName() + " a été transféré vers " + destination.getName() + ".");
        return true;
    }

    /** @return vrai si une activité a été déclenchée */
    private boolean triggerActivity() {
        Building building = selectBuilding("Dans quel bâtiment déclencher une activité ?");
        if (building == null) {
            return false;
        }
        Character character = selectCharacter(building, "Quel personnage ?");
        if (character == null) {
            return false;
        }
        building.performActivity(character);
        System.out.println("Activité déclenchée pour " + character.getName() + " dans " + building.getName() + ".");
        System.out.println("   * " + describeCharacter(character));
        return true;
    }

    // ------------------------------------------------------------------ affichage

    private void printTurnSummary(int actionsLeft) {
        System.out.println();
        System.out.println("=== Tour " + turn + " | heure du village : " + clockTower.giveTime()
                + " | actions : " + actionsLeft + "/" + ACTIONS_PER_TURN + " ===");
        System.out.println("Personnages présents : " + allCharacters().size()
                + " | Magie de Noël totale : " + totalMagic());
        for (Building building : buildings) {
            System.out.println(" - " + describeBuilding(building));
        }
    }

    private void printMenu(int actionsLeft) {
        System.out.println();
        System.out.println("1. Examiner un bâtiment");
        System.out.println("2. Demander l'entretien d'un bâtiment (action)");
        System.out.println("3. Transférer un personnage (action)");
        System.out.println("4. Déclencher l'activité d'un personnage (action)");
        System.out.println("5. Afficher le détail complet du village");
        System.out.println("6. Terminer le tour");
        System.out.println("0. Quitter");
        System.out.println("(actions restantes : " + actionsLeft + ")");
    }

    private static String describeBuilding(Building building) {
        String occupancy = building.getCapacity() == 0
                ? "n'accueille personne"
                : building.getPresentCharactersNumber() + "/" + building.getCapacity() + " occupants";
        return building.getName() + " [" + building.getClass().getSimpleName() + "] - " + occupancy
                + " - propreté : " + label(building.getCleanlinessLevel());
    }

    private static String describeCharacter(Character character) {
        return character.getName() + " [" + character.getClass().getSimpleName() + "] - sexe : "
                + (character.getGender() == null ? "non renseigné" : character.getGender())
                + " - âge : " + character.getAge()
                + " - faim : " + character.getHunger()
                + " - " + (character.isResting() ? "au repos" : "actif")
                + " - magie de Noël : " + character.getChristmasMagic()
                + (character instanceof Elf && ((Elf) character).isPrankster() ? " - farceur" : "")
                + (character instanceof LivingSnowman && ((LivingSnowman) character).isMelted() ? " - FONDU" : "");
    }

    private static String label(CleanlinessLevel level) {
        switch (level) {
            case BAD:
                return "mauvais";
            case AVERAGE:
                return "correct";
            default:
                return "bon";
        }
    }

    // ------------------------------------------------------------------ données du village

    private List<Character> allCharacters() {
        List<Character> all = new ArrayList<>();
        for (Building building : buildings) {
            all.addAll(building.getPresentCharacters());
        }
        return all;
    }

    private int totalMagic() {
        return clockTower.computeTotalChristmasMagic(allCharacters());
    }

    // ------------------------------------------------------------------ saisie

    /** @return le bâtiment choisi, ou null si l'utilisateur annule ou saisit un choix invalide */
    private Building selectBuilding(String prompt) {
        System.out.println(prompt);
        for (int i = 0; i < buildings.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + describeBuilding(buildings.get(i)));
        }
        System.out.println("  0. Annuler");
        return pick(buildings, readNumber("Numéro :", 0, buildings.size()));
    }

    /** @return le personnage choisi dans le bâtiment, ou null (bâtiment vide, annulation, choix invalide) */
    private Character selectCharacter(Building building, String prompt) {
        List<Character> present = building.getPresentCharacters();
        if (present.isEmpty()) {
            System.out.println("Aucun personnage dans " + building.getName() + ".");
            return null;
        }
        System.out.println(prompt);
        for (int i = 0; i < present.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + describeCharacter(present.get(i)));
        }
        System.out.println("  0. Annuler");
        return pick(present, readNumber("Numéro :", 0, present.size()));
    }

    private static <T> T pick(List<T> items, int number) {
        if (number == INVALID) {
            return null;
        }
        if (number == 0) {
            System.out.println("Action annulée.");
            return null;
        }
        return items.get(number - 1);
    }

    /** Lit un entier dans [min, max] ; renvoie INVALID (avec message) sinon, ou à la fin de l'entrée. */
    private int readNumber(String prompt, int min, int max) {
        System.out.print(prompt + " ");
        if (inputClosed || !input.hasNextLine()) {
            inputClosed = true;
            System.out.println();
            return INVALID;
        }
        String line = input.nextLine().trim();
        try {
            int value = Integer.parseInt(line);
            if (value >= min && value <= max) {
                return value;
            }
        } catch (NumberFormatException e) {
            // traité ci-dessous comme un choix invalide
        }
        System.out.println("Choix invalide : saisissez un nombre entre " + min + " et " + max + ".");
        return INVALID;
    }
}
