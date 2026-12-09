package building;

import character.humanoid.Elf;
import enumeration.CleanlinessLevel;
import food.Food;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Les activités ne se déclenchent que par un appel explicite à performActivity. */
class BuildingActivityTest {
    private final Elf elf = new Elf("Pim", null, 100); // au repos à la création

    @Test
    void restPlacesPutOccupantToRestWithoutTogglingBack() throws Exception {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 10, 1);
        chalet.welcomed(elf);
        elf.restOrActivate();

        chalet.performActivity(elf);
        chalet.performActivity(elf);

        assertTrue(elf.isResting());
    }

    @Test
    void workshopActivatesOccupant() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 1);
        workshop.welcomed(elf);

        workshop.performActivity(elf);

        assertFalse(elf.isResting());
    }

    @Test
    void activityIgnoresAbsentCharacter() {
        new Workshop("Atelier", 10, 1).performActivity(elf);

        assertTrue(elf.isResting());
    }

    @Test
    void playgroundGetsDirtierDownToBad() throws Exception {
        Playground playground = new Playground("Jeux", 10, 1);
        playground.welcomed(elf);

        playground.performActivity(elf);
        assertEquals(CleanlinessLevel.AVERAGE, playground.getCleanlinessLevel());
        playground.performActivity(elf);
        playground.performActivity(elf);
        assertEquals(CleanlinessLevel.BAD, playground.getCleanlinessLevel());
    }

    @Test
    void confectioneryFeedsWithoutNegativeHunger() throws Exception {
        // La faim ne peut pas être augmentée via l'API : on part de 0.
        Confectionery shop = new Confectionery("Confiserie", 10, 1, new Food("biscuit", 10));
        shop.welcomed(elf);

        shop.performActivity(elf);

        assertEquals(0, elf.getHunger());
    }
}
