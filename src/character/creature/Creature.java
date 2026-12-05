package character.creature;

import building.Building;
import character.Character;
import enumeration.Gender;

public abstract class Creature extends Character {
    public Creature(String name, Gender gender, int age) {
        super(name, gender, age);
    }
}
