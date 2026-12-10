package character;

import character.creature.*;
import character.humanoid.*;
import enumeration.Gender;
import food.Food;
import interfaces.SupernaturalBeing;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Placé dans le package character pour initialiser le champ protégé hunger. */
class CharacterTest {
    private final Elf elf = new Elf("Pim", null, 100);

    @Test
    void eatingReducesHungerByNutritionalValue() {
        elf.hunger = 30;
        elf.eat(new Food("biscuit", 10));

        assertEquals(20, elf.getHunger());
    }

    @Test
    void hungerNeverBecomesNegative() {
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
                new Lycanthrope("L", Gender.FEMALE, 1, false), new LivingSnowman("S", null, 1), new NorthSpirit("N", null, 1));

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
}
