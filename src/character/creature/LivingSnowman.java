package character.creature;

import enumeration.Gender;
import interfaces.SupernaturalBeing;

public final class LivingSnowman extends Creature implements SupernaturalBeing {
    /** Nombre de tours consécutifs en intérieur au bout duquel le bonhomme de neige fond. */
    public static final int MAX_TURNS_INDOORS = 4;
    private boolean inside;
    private int turnsIndoors;
    private boolean melted;

    public LivingSnowman(String nom, Gender gender, int age) {
        super(nom, gender, age);
        this.inside = true;
    }

    @Override
    public void behaveAsSupernaturalBeing() {
        if (!melted) {
            updateMagic(10);
        }
    }

    public boolean isMelted() {
        return melted;
    }

    /** Fait passer un tour : il fond après {@link #MAX_TURNS_INDOORS} tours consécutifs en intérieur. */
    public void spendTurn(boolean indoors) {
        if (melted) {
            return;
        }
        this.inside = indoors;
        this.turnsIndoors = indoors ? turnsIndoors + 1 : 0;
        if (turnsIndoors >= MAX_TURNS_INDOORS) {
            melted = true;
        }
    }

    public boolean isInside() {
        return inside;
    }

    public void insideOrNot() {
        this.inside = !inside;
    }
}
