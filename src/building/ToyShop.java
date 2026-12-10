package building;

import character.Character;
import character.humanoid.Humanoid;
import interfaces.Fun;
import java.util.Set;

/** Boutique de jouets : lieu de divertissement interdit aux créatures. */
public class ToyShop extends Building {

    public ToyShop(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    /** Tout le monde sauf les créatures. */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Humanoid.class);
    }

    /** Le personnage se divertit automatiquement (s'il en est capable), ce qui augmente sa magie. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof Fun funLover) {
            funLover.haveFun();
        }
        System.out.println(character.getName() + " s'amuse dans la boutique.");
    }
}