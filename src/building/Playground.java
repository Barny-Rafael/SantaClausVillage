package building;

import character.Character;
import enumeration.CleanlinessLevel;
import interfaces.Fun;
import interfaces.SupernaturalBeing;
import java.util.Set;

/** Aire de jeux : ouverte, divertissement, comportement libre en créature, salit vite. */
public class Playground extends Building {

    public Playground(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Character.class);
    }

    /** Lieu ouvert. */
    @Override
    public boolean isOpen() {
        return true;
    }

    /** Le personnage joue et se comporte librement en créature, ce qui salit l'aire. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof Fun) {
            ((Fun) character).haveFun();
        }
        if (character instanceof SupernaturalBeing) {
            ((SupernaturalBeing) character).behaveAsSupernaturalBeing();
        }
        character.makeNoise(character.getName() + " joue librement.");
        degradeCleanliness();
    }

    /** Fait baisser la propreté d'un cran à chaque activité (entretien fréquent nécessaire). */
    private void degradeCleanliness() {
        if (getCleanlinessLevel() == CleanlinessLevel.GOOD) {
            setCleanlinessLevel(CleanlinessLevel.AVERAGE);
        } else if (getCleanlinessLevel() == CleanlinessLevel.AVERAGE) {
            setCleanlinessLevel(CleanlinessLevel.BAD);
        }
    }
}