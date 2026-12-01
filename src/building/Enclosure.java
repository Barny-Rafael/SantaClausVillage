package building;

import character.Character;
import character.creature.Creature;
import java.util.Set;

/** Enclos : n'accueille qu'un seul type de créature à la fois, permet le repos. */
public class Enclosure extends Building {
    private final boolean open;

    public Enclosure(String name, double area, int capacity, boolean open) {
        super(name, area, capacity);
        this.open = open;
    }

    /** Seules les créatures sont acceptées. */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Creature.class);
    }

    /** Un seul type de créature à la fois : comparaison avec la classe du premier occupant. */
    @Override
    protected boolean compatibleWithOccupants(Character character) {
        return getPresentCharacters().isEmpty() || getPresentCharacters().get(0).getClass() == character.getClass();
    }

    /** Certains enclos sont ouverts, d'autres fermés. */
    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    protected boolean isRestPlace() {
        return true;
    }

    /** La créature se repose automatiquement. */
    @Override
    protected void activity(Character character) {
        putToRest(character);
    }
}