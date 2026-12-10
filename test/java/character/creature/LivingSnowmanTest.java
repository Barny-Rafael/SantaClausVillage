package character.creature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LivingSnowmanTest {
    private final LivingSnowman olaf = new LivingSnowman("Olaf", null, 1);

    private void spendTurns(boolean indoors, int turns) {
        for (int i = 0; i < turns; i++) {
            olaf.spendTurn(indoors);
        }
    }

    @Test
    void snowmanStartsInsideAndSolid() {
        assertTrue(olaf.isInside());
        assertFalse(olaf.isMelted());
    }

    @Test
    void insideOrNotTogglesLocation() {
        olaf.insideOrNot();
        assertFalse(olaf.isInside());
        olaf.insideOrNot();
        assertTrue(olaf.isInside());
    }

    @Test
    void meltsAfterMaxConsecutiveTurnsIndoors() {
        spendTurns(true, LivingSnowman.MAX_TURNS_INDOORS - 1);
        assertFalse(olaf.isMelted());

        olaf.spendTurn(true);
        assertTrue(olaf.isMelted());
    }

    @Test
    void goingOutsideResetsTheIndoorCounter() {
        spendTurns(true, LivingSnowman.MAX_TURNS_INDOORS - 1);
        olaf.spendTurn(false);
        spendTurns(true, LivingSnowman.MAX_TURNS_INDOORS - 1);

        assertFalse(olaf.isMelted());
        assertTrue(olaf.isInside());
    }

    @Test
    void neverMeltsWhileStayingOutside() {
        spendTurns(false, 50);

        assertFalse(olaf.isMelted());
        assertFalse(olaf.isInside());
    }

    @Test
    void meltedSnowmanStaysMeltedAndIgnoresFurtherTurns() {
        spendTurns(true, LivingSnowman.MAX_TURNS_INDOORS);
        assertTrue(olaf.isMelted());

        spendTurns(false, 3);

        assertTrue(olaf.isMelted());
        assertTrue(olaf.isInside(), "un bonhomme fondu ne bouge plus");
    }

    @Test
    void supernaturalBehaviourGivesMagicOnlyWhileSolid() {
        olaf.behaveAsSupernaturalBeing();
        assertEquals(10, olaf.getChristmasMagic());

        spendTurns(true, LivingSnowman.MAX_TURNS_INDOORS);
        olaf.behaveAsSupernaturalBeing();

        assertEquals(10, olaf.getChristmasMagic());
    }
}
