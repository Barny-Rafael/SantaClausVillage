package building;
import character.Character;
import character.humanoid.VisitorChild;
import enumeration.CleanlinessLevel;
import exception.AccessDeniedException;
import exception.CapacityExceededException;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Set;

public abstract class Building {
    private final double area;
    private final int capacity;
    private final String name;
    private CleanlinessLevel cleanlinessLevel;
    private final List<Character> presentCharacters;

    public Building(String name, double area, int capacity) {
        if (area < 0) {
            throw new IllegalArgumentException("La superficie ne peut pas être negative.");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("La capacité ne peut pas être negative.");
        }
        this.presentCharacters = new ArrayList<>();
        this.cleanlinessLevel = CleanlinessLevel.GOOD;
        this.name = name;
        this.area = area;
        this.capacity = capacity;
    }

    public boolean isOpen() {
        return false;
    }

    public boolean isUnique() {
        return false;
    }

    /** Vrai pour un lieu de travail (atelier, bureau de poste). */
    public boolean isWorkplace() {
        return false;
    }

    /** Vrai pour un lieu de divertissement qui gère lui-même le divertissement de ses occupants. */
    protected boolean isFunPlace() {
        return false;
    }

    /**
     * Whitelist propre au bâtiment : types de personnages autorisés.
     * Un ensemble vide signifie que personne n'est autorisé (refus par défaut).
     */
    protected abstract Set<Class<? extends Character>> allowedTypes();

    /** Règle spécifique aux occupants (ex. non mixte). Par défaut : aucune contrainte. */
    protected boolean compatibleWithOccupants(Character character) {
        return true;
    }

    /** Vrai si le type du personnage figure dans la whitelist du bâtiment. */
    private boolean isWhitelisted(Character character) {
        for (Class<? extends Character> allowed : allowedTypes()) {
            if (allowed.isInstance(character)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Contrôle d'accès commun à tous les bâtiments, sans effet de bord.
     * @throws AccessDeniedException si le personnage n'est pas autorisé
     */
    public final void checkAccess(Character character) throws AccessDeniedException {
        if (character == null) {
            throw new IllegalArgumentException("Le personnage ne peut pas être nul.");
        }
        if (!isWhitelisted(character)) {
            throw new AccessDeniedException(character.getName() + " n'est pas autorisé dans "
                    + getName() + " (type non autorisé).");
        }
        if (!compatibleWithOccupants(character)) {
            throw new AccessDeniedException(character.getName() + " n'est pas compatible avec les occupants de "
                    + getName() + ".");
        }
    }

    protected boolean isRestPlace() {
        return false;
    }

    public void welcomed(Character character) throws CapacityExceededException, AccessDeniedException {
        checkAccess(character);
        if (presentCharacters.size() >= capacity) {
            throw new CapacityExceededException("Le bâtiment est complet.");
        }
        presentCharacters.add(character);
        System.out.println(character.getName() + " est entré dans " + getName() + ".");
    }

    /**
     * Déplace le personnage vers ce bâtiment. La position n'est modifiée
     * qu'après validation de l'accès et de la capacité.
     */
    public final void moveTo(Character character) throws AccessDeniedException, CapacityExceededException {
        if (character != null && character.getCurrentBuilding() == this) {
            return; // déjà sur place : rien à faire
        }
        welcomed(character);                       // lève une exception sans rien modifier
        Building previous = character.getCurrentBuilding();
        if (previous != null) {
            previous.withdraw(character);          // quitte l'ancien bâtiment
        }
        character.setCurrentBuilding(this);        // met à jour la position
    }

    /** Met le personnage au repos (restOrActivate bascule, donc on teste d'abord l'état). */
    protected void putToRest(Character character) {
        if (!character.isResting()) {
            character.restOrActivate();
        }
    }

    /** Rend le personnage actif (travail, jeu, etc.). */
    protected void activate(Character character) {
        if (character.isResting()) {
            character.restOrActivate();
        }
    }

    protected void activity(Character character) {
    }

    public void performActivity(Character character) {
        if (presentCharacters.contains(character)) {
            activity(character);
            if (character instanceof VisitorChild && !isFunPlace()) {
                ((VisitorChild) character).haveFun();
            }
        }
    }

    public void withdraw(Character character){
        presentCharacters.remove(character);
    }

    public void add(Character character){
        presentCharacters.add(character);
    }

    public void maintain() {
        if (cleanlinessLevel == CleanlinessLevel.BAD && presentCharacters.isEmpty()) {
            cleanlinessLevel = CleanlinessLevel.GOOD;
            System.out.println("Le bâtiment a été nettoyé.");
        } else {
            System.out.println("Le bâtiment ne peut pas être entretenu : il doit être sale et vide.");
        }
    }

    public void viewSpec() {
        System.out.println("Superficie : " + area + " m² | Capacité : " + capacity + " | Propreté : " + cleanlinessLevel + " | Occupants : " + presentCharacters.size());
        for (Character character : presentCharacters) {
            System.out.println(" - " + character.getName() + " (" + character.getClass().getSimpleName() + ")");
        }
    }

    public double getArea() {
        return area;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getName() {
        if (name != null) {
            return name;
        }
        return getClass().getSimpleName();
    }

    public CleanlinessLevel getCleanlinessLevel() {
        return cleanlinessLevel;
    }

    public void setCleanlinessLevel(CleanlinessLevel cleanlinessLevel) {
        this.cleanlinessLevel = cleanlinessLevel;
    }

    public List<Character> getPresentCharacters() {
        return Collections.unmodifiableList(presentCharacters);
    }

    public int getPresentCharactersNumber() {
        return presentCharacters.size();
    }
}