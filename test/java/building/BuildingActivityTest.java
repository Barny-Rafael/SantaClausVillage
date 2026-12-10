package building;

import character.creature.LivingSnowman;
import character.creature.Reindeers;
import character.humanoid.Elf;
import character.humanoid.PostalElf;
import character.humanoid.VisitorChild;
import enumeration.CleanlinessLevel;
import food.Food;
import food.FoodType;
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

    @Test
    void workplacesRaiseMagicOfTheirWorkers() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 1);
        PostOffice office = new PostOffice("Poste", 10, 1);
        PostalElf postal = new PostalElf("Poe", null, 80);
        workshop.welcomed(elf);
        office.welcomed(postal);

        workshop.performActivity(elf);
        office.performActivity(postal);

        assertEquals(10, elf.getChristmasMagic());
        assertEquals(10, postal.getChristmasMagic());
        assertTrue(workshop.isWorkplace() && office.isWorkplace());
    }

    @Test
    void visitorChildHavingFunCountsDoubleAndOnlyOnceInAFunPlace() throws Exception {
        ToyShop shop = new ToyShop("Jouets", 10, 1);
        VisitorChild child = new VisitorChild("Léa", null, 8);
        shop.welcomed(child);

        shop.performActivity(child);

        assertEquals(20, child.getChristmasMagic());
    }

    @Test
    void visitorChildHasFunEverywhere() throws Exception {
        Confectionery shop = new Confectionery("Confiserie", 10, 1, new Food(FoodType.CANDY));
        VisitorChild child = new VisitorChild("Léa", null, 8);
        shop.welcomed(child);

        shop.performActivity(child);

        assertEquals(20, child.getChristmasMagic());
    }

    @Test
    void playgroundLetsFunAndSupernaturalBeingsActFreely() throws Exception {
        Playground playground = new Playground("Jeux", 10, 2);
        Reindeers reindeer = new Reindeers("Comète", null, 5);
        playground.welcomed(elf);
        playground.welcomed(reindeer);

        playground.performActivity(elf);
        playground.performActivity(reindeer);

        assertEquals(20, elf.getChristmasMagic()); // se divertit + créature fantastique
        assertEquals(0, reindeer.getChristmasMagic()); // ni l'un ni l'autre
    }

    @Test
    void magicSchoolOnlyRaisesMagicOfSupernaturalBeings() throws Exception {
        MagicSchool school = new MagicSchool("École", 10, 2);
        LivingSnowman snowman = new LivingSnowman("Flocon", null, 4);
        Reindeers reindeer = new Reindeers("Comète", null, 5);
        school.welcomed(snowman);
        school.welcomed(reindeer);

        school.performActivity(snowman);
        school.performActivity(reindeer);

        assertEquals(10, snowman.getChristmasMagic());
        assertEquals(0, reindeer.getChristmasMagic());
    }

    @Test
    void confectioneryWakesUpAndFeedsAHungryRestingOccupant() throws Exception {
        Confectionery shop = new Confectionery("Confiserie", 10, 1, new Food(FoodType.BISCUIT));
        shop.welcomed(elf);
        elf.increaseHunger(50);
        assertTrue(elf.isResting());

        shop.performActivity(elf);

        assertFalse(elf.isResting());
        assertEquals(50 - FoodType.BISCUIT.getNutritionalValue(), elf.getHunger());
    }
}
