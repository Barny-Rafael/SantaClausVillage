package character.creature;

import enumeration.Gender;
import interfaces.SupernaturalBeing;

public final class LivingSnowman extends Creature implements SupernaturalBeing {
    private boolean inside;

    public LivingSnowman(String name, Gender gender, int age) {
        super(name, gender, age);
        this.inside = false;
    }

    @Override
    public void behaveAsSupernaturalBeing() {
        updateMagic(10);
    }

    public boolean isInside() {
        return inside;
    }

    public void insideOrNot() {
        this.inside = !inside;
    }

    public String toString() {
        return super.toString() + "Inside: " + this.inside;
    }
}
