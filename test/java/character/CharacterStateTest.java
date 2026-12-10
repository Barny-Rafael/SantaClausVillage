package character;

import building.Playground;
import character.humanoid.Elf;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import food.Food;
import food.FoodType;
import org.junit.jupiter.api.Test;
import testsupport.Console;

import static org.junit.jupiter.api.Assertions.*;

/** État et accesseurs de Character (la faim, l'âge, l'affichage...), vérifiés à travers Elf. */
class CharacterStateTest {
    private final Elf elf = new Elf("Pim", Gender.MALE, 100);

    @Test
    void newCharacterIsRestingHungerFreeAndWithoutMagic() {
        assertEquals("Pim", elf.getName());
        assertEquals(Gender.MALE, elf.getGender());
        assertEquals(100, elf.getAge());
        assertEquals(0, elf.getHunger());
        assertTrue(elf.isResting());
        assertEquals(0, elf.getChristmasMagic());
        assertNull(elf.getCurrentBuilding());
    }

    @Test
    void increaseHungerAccumulates() {
        elf.increaseHunger(10);
        elf.increaseHunger(25);

        assertEquals(35, elf.getHunger());
    }

    @Test
    void eatingAfterBeingHungryReducesHunger() {
        elf.increaseHunger(30);
        elf.eat(new Food(FoodType.BISCUIT));

        assertEquals(10, elf.getHunger());
        elf.eat(new Food(FoodType.OATMEAL));
        assertEquals(0, elf.getHunger());
    }

    @Test
    void birthdayAddsOneYear() {
        elf.birthday();
        elf.birthday();

        assertEquals(102, elf.getAge());
    }

    @Test
    void makeNoisePrintsTheNoise() throws Exception {
        String output = Console.capture(() -> elf.makeNoise("hihi !"));

        assertEquals("hihi !", output.trim());
    }

    @Test
    void toStringDescribesTheCharacter() {
        elf.increaseHunger(7);
        elf.updateMagic(3);
        String text = elf.toString();

        assertTrue(text.contains("Name: Pim"), text);
        assertTrue(text.contains("Gender: MALE"), text);
        assertTrue(text.contains("Age: 100"), text);
        assertTrue(text.contains("Hunger: 7"), text);
        assertTrue(text.contains("Resting: true"), text);
        assertTrue(text.contains("ChristmasMagic: 3"), text);
    }

    @Test
    void cleanlinessIsThatOfTheCurrentBuilding() {
        Playground playground = new Playground("Jeux", 10, 2);
        elf.setCurrentBuilding(playground);
        playground.setCleanlinessLevel(CleanlinessLevel.BAD);

        assertSame(playground, elf.getCurrentBuilding());
        assertEquals(CleanlinessLevel.BAD, elf.getCleanlinessLevel());
    }
}
