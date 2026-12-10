package building;

import character.Character;
import interfaces.SupernaturalBeing;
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


    /** Les êtres fantastiques s'y comportent librement comme tels, ce qui augmente leur magie. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof SupernaturalBeing being) {
            being.behaveAsSupernaturalBeing();
            character.makeNoise(character.getName() + " se comporte comme une créature fantastique.");
        }
    }
}