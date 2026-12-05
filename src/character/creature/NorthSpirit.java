package character.creature;

import enumeration.Gender;
import interfaces.SupernaturalBeing;

public final class NorthSpirit extends Creature implements SupernaturalBeing {
    public NorthSpirit(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public void behaveAsSupernaturalBeing() {
        updateMagic(10);
    }
}
