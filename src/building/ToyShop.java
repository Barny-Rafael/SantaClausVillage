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

    /** Le personnage se divertit automatiquement. */
    @Override
    protected boolean isFunPlace() {
        return true;
    }

    /** Le personnage se divertit automatiquement. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof Fun) {
            ((Fun) character).haveFun();
        }
        System.out.println(character.getName() + " s'amuse dans la boutique.");
    }
}