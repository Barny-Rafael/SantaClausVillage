package character;

import character.creature.*;
import character.humanoid.*;
import food.Food;
import food.FoodType;
import interfaces.SupernaturalBeing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Placé dans le package character pour initialiser le champ protégé hunger. */
class CharacterTest {
    private final Elf elf = new Elf("Pim", null, 100);

    @Test
    void eatingReducesHungerByNutritionalValue() {
        elf.restOrActivate();
        elf.hunger = 30;

        assertTrue(elf.eat(new Food("biscuit", 10)));
        assertEquals(20, elf.getHunger());
    }

    @Test
    void restingCharacterCannotEat() {
        elf.hunger = 30;

        assertFalse(elf.eat(new Food(FoodType.BISCUIT)));
        assertEquals(30, elf.getHunger());
    }

    @Test
    void hungerIncreaseIsCappedAndRejectsNegativeAmounts() {
        elf.increaseHunger(60);
        elf.increaseHunger(60);

        assertEquals(Character.MAX_HUNGER, elf.getHunger());
        assertThrows(IllegalArgumentException.class, () -> elf.increaseHunger(-1));
    }

    @Test
    void foodTypesHaveSpecificNutritionalValues() {
        Food candy = new Food(FoodType.CANDY);
        Food oatmeal = new Food(FoodType.OATMEAL);

        assertEquals("Bonbon", candy.getName());
        assertTrue(oatmeal.getNutritionalValue() > candy.getNutritionalValue());
    }

    @Test
    void hungerNeverBecomesNegative() {
        elf.restOrActivate();
        elf.hunger = 5;
        elf.eat(new Food("chocolat chaud", 10));

        assertEquals(0, elf.getHunger());
    }

    @Test
    void restOrActivateTogglesState() {
        assertTrue(elf.isResting());
        elf.restOrActivate();
        assertFalse(elf.isResting());
        elf.restOrActivate();
        assertTrue(elf.isResting());
    }

    @Test
    void magicGoesUpAndDown() {
        elf.updateMagic(10);
        elf.updateMagic(-4);

        assertEquals(6, elf.getChristmasMagic());
    }

    @Test
    void visitorChildMagicCountsDoubleInBothDirections() {
        VisitorChild child = new VisitorChild("Léa", null, 8);
        child.updateMagic(10);
        child.updateMagic(-4);

        assertEquals(12, child.getChristmasMagic());
        child.haveFun();
        assertEquals(32, child.getChristmasMagic());
    }

    @Test
    void supernaturalBehaviourAddsTenMagic() {
        List<Character> beings = List.of(elf, new ChristmasFairy("F", null, 1),
                new Lycanthrope("L", null, 1), new LivingSnowman("S", null, 1), new NorthSpirit("N", null, 1));

        for (Character being : beings) {
            ((SupernaturalBeing) being).behaveAsSupernaturalBeing();
            assertEquals(10, being.getChristmasMagic(), being.getName());
        }
    }

    @Test
    void workAndFunEachAddTenMagic() {
        PostalElf postal = new PostalElf("Poe", null, 1);
        ChristmasFairy fairy = new ChristmasFairy("Fae", null, 1);
        postal.work();
        fairy.work();
        elf.work();
        elf.haveFun();

        assertEquals(10, postal.getChristmasMagic());
        assertEquals(10, fairy.getChristmasMagic());
        assertEquals(20, elf.getChristmasMagic());
    }

    @Test
    void snowmanMeltsAfterTooManyConsecutiveTurnsIndoors() {
        LivingSnowman snowman = new LivingSnowman("Flocon", null, 4);

        for (int turn = 1; turn < LivingSnowman.MAX_TURNS_INDOORS; turn++) {
            snowman.spendTurn(true);
            assertFalse(snowman.isMelted());
        }
        snowman.spendTurn(true);

        assertTrue(snowman.isMelted());
        snowman.behaveAsSupernaturalBeing();
        assertEquals(0, snowman.getChristmasMagic());
    }

    @Test
    void snowmanThatGoesOutsideResetsItsIndoorCounter() {
        LivingSnowman snowman = new LivingSnowman("Flocon", null, 4);
        for (int turn = 1; turn < LivingSnowman.MAX_TURNS_INDOORS; turn++) {
            snowman.spendTurn(true);
        }
        snowman.spendTurn(false);
        snowman.spendTurn(true);

        assertFalse(snowman.isMelted());
        assertTrue(snowman.isInside());
    }
}
