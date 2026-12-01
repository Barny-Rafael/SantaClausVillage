package building;

import character.Character;

import java.util.Set;

/** Maison du Père Noël : bâtiment unique qui n'accueille aucun personnage. */
public class SantaClausHouse extends Building {

    public SantaClausHouse(String name, double area) {
        // Capacité 0 : aucun personnage ne peut y entrer
        super(name, area, 0);
    }

    /** Tous les types de personnages sont acceptés. */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Character.class);
    }

    /** La maison du Père Noël est unique dans le village. */
    @Override
    public boolean isUnique() {
        return true;
    }
}