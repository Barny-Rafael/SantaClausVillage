package core;

import building.Building;
import character.Character;
import character.creature.Lycanthrope;
import enumeration.CleanlinessLevel;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import pack.Pack;

/**
 * Le Père Noël : il n'en existe qu'un seul (singleton).
 */
public final class SantaClaus {
    private static SantaClaus instance;

    private SantaClaus() {
    }

    public static SantaClaus getInstance() {
        if (instance == null) {
            instance = new SantaClaus();
        }
        return instance;
    }

    /**
     * Examine un bâtiment : affiche ses caractéristiques et celles de ses personnages.
     */
    public void examineBuilding(Building b) {
        b.viewSpec();
    }

    /**
     * Demande l'entretien d'un bâtiment (seulement s'il est sale et vide).
     */
    public void requestMaintenance(Building b) {
        if (b.getCleanlinessLevel() == CleanlinessLevel.BAD && b.getPresentCharacters().isEmpty()) {
            b.maintain();
        } else {
            System.out.println("Entretien impossible : " + b.getName() + " doit être sale et vide.");
        }
    }

    /**
     * Transfère un personnage seul vers un bâtiment.
     * Un lycanthrope en meute ne peut pas être déplacé seul : il faut transférer sa meute.
     */
    public void transferCharacter(Character character, Building destination)
            throws AccessDeniedException, CapacityExceededException {
        if (character == null || destination == null) {
            throw new IllegalArgumentException("Le personnage et la destination ne peuvent pas être nuls.");
        }
        if (character.getCurrentBuilding() == destination) {
            throw new AccessDeniedException(character.getName() + " est déjà dans " + destination.getName() + ".");
        }
        if (character instanceof Lycanthrope lycan && lycan.getPack() != null) {
            throw new AccessDeniedException(character.getName()
                    + " appartient à une meute : seule la meute entière peut être déplacée.");
        }
        destination.moveTo(character);
    }

    /**
     * Transfère une meute entière vers un bâtiment.
     * Refusé si une autre meute s'y trouve déjà (les solitaires ne gênent pas).
     */
    public void transferPack(Pack pack, Building destination)
            throws AccessDeniedException, CapacityExceededException {
        if (pack == null || destination == null) {
            throw new IllegalArgumentException("La meute et la destination ne peuvent pas être nulles.");
        }

        // 1. Une seule meute par endroit
        for (Character occupant : destination.getPresentCharacters()) {
            if (occupant instanceof Lycanthrope other
                    && other.getPack() != null
                    && other.getPack() != pack) {
                throw new AccessDeniedException(destination.getName() + " est déjà occupé par une autre meute.");
            }
        }

        // 2. Vérifier la place avant de bouger qui que ce soit
        int toMove = 0;
        for (Lycanthrope member : pack.getLycanthropes()) {
            if (member.getCurrentBuilding() != destination) {
                toMove++;
            }
        }
        if (toMove == 0) {
            throw new AccessDeniedException("La meute est déjà dans " + destination.getName() + ".");
        }
        if (destination.getPresentCharactersNumber() + toMove > destination.getCapacity()) {
            throw new CapacityExceededException(destination.getName() + " n'a pas assez de place pour la meute.");
        }

        // 3. Déplacer tous les membres
        for (Lycanthrope member : pack.getLycanthropes()) {
            destination.moveTo(member);
        }
    }
}