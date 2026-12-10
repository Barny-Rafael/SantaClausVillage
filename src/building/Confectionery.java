package building;

import character.Character;
import food.Food;
import java.util.Set;

/** Confiserie : tous les personnages peuvent s'y restaurer. */
public class Confectionery extends Building {
    private final Food servedFood;

    public Confectionery(String name, double area, int capacity, Food servedFood) {
        super(name, area, capacity);
        this.servedFood = servedFood;
    }

    /** Tous les types de personnages sont acceptés. */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Character.class);
    }

    /** On se restaure quand on ne se repose pas : le personnage se met en activité puis mange. */
    @Override
    protected void activity(Character character) {
        activate(character);
        character.eat(servedFood);
    }
}