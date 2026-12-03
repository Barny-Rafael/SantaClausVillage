package building;

import character.Character;
import java.util.Set;

/** École de magie : permet de se comporter librement en créature fantastique. */
public class MagicSchool extends Building {

    public MagicSchool(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Character.class);
    }


    /** Le personnage adopte librement un comportement de créature fantastique. */
    @Override
    protected void activity(Character character) {
        activate(character);
        character.makeNoise(character.getName() + " se comporte comme une créature fantastique.");
    }
}