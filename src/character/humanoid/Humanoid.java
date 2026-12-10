package character.humanoid;

import character.Character;
import enumeration.Gender;

public abstract class Humanoid extends Character {
    public Humanoid(String name, Gender gender, int age) {
        super(name, gender, age);
    }
}
