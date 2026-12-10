package building;

import character.Character;
import character.creature.LivingSnowman;
import character.creature.Reindeers;
import character.humanoid.ChristmasFairy;
import character.humanoid.Elf;
import character.humanoid.PostalElf;
import character.humanoid.VisitorChild;
import core.GameClock;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import food.Food;
import org.junit.jupiter.api.Test;
import testsupport.Console;

import static org.junit.jupiter.api.Assertions.*;

/** Comportement propre à chaque type de bâtiment (activités, accès, affichage). */
class BuildingBehaviourTest {
    private final Elf elf = new Elf("Pim", Gender.MALE, 100);
    private final VisitorChild child = new VisitorChild("Léo", Gender.MALE, 8);
    private final Reindeers reindeer = new Reindeers("Tornade", Gender.FEMALE, 6);

    // ------------------------------------------------------------------ Building (commun)

    @Test
    void nameFallsBackToTheClassNameWhenNull() {
        assertEquals("Workshop", new Workshop(null, 10, 1).getName());
        assertEquals("Atelier", new Workshop("Atelier", 10, 1).getName());
    }

    @Test
    void welcomingNullIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", 10, 1).welcomed(null));
    }

    @Test
    void welcomedCharacterIsListedAndCounted() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        workshop.welcomed(elf);

        assertEquals(1, workshop.getPresentCharactersNumber());
        assertTrue(workshop.getPresentCharacters().contains(elf));
    }

    @Test
    void withdrawingAnAbsentCharacterChangesNothing() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        workshop.welcomed(elf);

        workshop.withdraw(new Elf("Autre", Gender.MALE, 50));

        assertEquals(1, workshop.getPresentCharactersNumber());
    }

    @Test
    void newBuildingIsCleanAndExposesItsCharacteristics() {
        Workshop workshop = new Workshop("Atelier", 12.5, 4);

        assertEquals(CleanlinessLevel.GOOD, workshop.getCleanlinessLevel());
        assertEquals(12.5, workshop.getArea(), 0.0001);
        assertEquals(4, workshop.getCapacity());
    }

    @Test
    void toStringShowsCharacteristicsAndOccupants() throws Exception {
        Workshop workshop = new Workshop("Atelier", 50, 3);
        workshop.welcomed(elf);
        String text = workshop.toString();

        assertTrue(text.contains("Superficie : 50.0"), text);
        assertTrue(text.contains("Capacité : 3"), text);
        assertTrue(text.contains("Propreté : GOOD"), text);
        assertTrue(text.contains("Occupants : 1"), text);
        assertTrue(text.contains("Pim (Elf)"), text);
    }

    @Test
    void onlyWorkshopAndPostOfficeAreWorkplaces() {
        assertTrue(new Workshop("A", 10, 1).isWorkplace());
        assertTrue(new PostOffice("P", 10, 1).isWorkplace());
        assertFalse(new ToyShop("J", 10, 1).isWorkplace());
        assertFalse(new Playground("G", 10, 1).isWorkplace());
        assertFalse(new Confectionery("C", 10, 1, new Food("b", 1)).isWorkplace());
    }

    // ------------------------------------------------------------------ activités

    @Test
    void workshopWorkGivesMagicToElvesAndFairies() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        ChristmasFairy fairy = new ChristmasFairy("Fae", Gender.FEMALE, 200);
        workshop.welcomed(elf);
        workshop.welcomed(fairy);

        workshop.performActivity(elf);
        workshop.performActivity(fairy);

        assertEquals(10, elf.getChristmasMagic());
        assertEquals(10, fairy.getChristmasMagic());
        assertFalse(elf.isResting());
        assertFalse(fairy.isResting());
    }

    @Test
    void postOfficeWorkGivesMagicToPostalElves() throws Exception {
        PostOffice office = new PostOffice("Poste", 10, 1);
        PostalElf postal = new PostalElf("Poe", Gender.MALE, 80);
        office.welcomed(postal);

        office.performActivity(postal);

        assertEquals(10, postal.getChristmasMagic());
        assertFalse(postal.isResting());
    }

    @Test
    void toyShopAmusesVisitorsDoubleBecauseOfChildMagic() throws Exception {
        ToyShop shop = new ToyShop("Jouets", 10, 2);
        shop.welcomed(elf);
        shop.welcomed(child);

        shop.performActivity(elf);
        shop.performActivity(child);

        assertEquals(10, elf.getChristmasMagic());
        assertEquals(20, child.getChristmasMagic());
        assertFalse(child.isResting());
    }

    @Test
    void magicSchoolOnlyBoostsSupernaturalBeings() throws Exception {
        MagicSchool school = new MagicSchool("École", 10, 3);
        LivingSnowman snowman = new LivingSnowman("Olaf", Gender.MALE, 1);
        school.welcomed(elf);
        school.welcomed(child);
        school.welcomed(snowman);

        school.performActivity(elf);
        school.performActivity(child);
        school.performActivity(snowman);

        assertEquals(10, elf.getChristmasMagic());
        assertEquals(0, child.getChristmasMagic(), "un enfant n'est pas un être fantastique");
        assertEquals(10, snowman.getChristmasMagic());
        assertFalse(child.isResting(), "mais il est tout de même mis en activité");
    }

    @Test
    void magicSchoolAcceptsEveryKindOfCharacter() {
        MagicSchool school = new MagicSchool("École", 10, 5);

        for (Character c : new Character[]{elf, child, reindeer}) {
            assertDoesNotThrow(() -> school.checkAccess(c), c.getName());
        }
    }

    @Test
    void playgroundCombinesFunAndSupernaturalBehaviour() throws Exception {
        Playground playground = new Playground("Jeux", 10, 3);
        playground.welcomed(elf);
        playground.welcomed(child);
        playground.welcomed(reindeer);

        playground.performActivity(elf);
        playground.performActivity(child);
        playground.performActivity(reindeer);

        assertEquals(20, elf.getChristmasMagic(), "divertissement + comportement fantastique");
        assertEquals(20, child.getChristmasMagic(), "divertissement doublé, pas fantastique");
        assertEquals(0, reindeer.getChristmasMagic());
        assertFalse(reindeer.isResting());
    }

    @Test
    void playgroundAnnouncesThePlay() throws Exception {
        Playground playground = new Playground("Jeux", 10, 1);
        playground.welcomed(elf);

        String output = Console.capture(() -> playground.performActivity(elf));

        assertTrue(output.contains("Pim joue librement."), output);
    }

    @Test
    void confectionerySatisfiesHunger() throws Exception {
        Confectionery shop = new Confectionery("Confiserie", 10, 1, new Food("biscuit", 10));
        shop.welcomed(elf);
        elf.increaseHunger(30);

        shop.performActivity(elf);
        assertEquals(20, elf.getHunger());
        shop.performActivity(elf);
        assertEquals(10, elf.getHunger());
        assertFalse(elf.isResting());
    }

    @Test
    void enclosurePutsCreaturesToRest() throws Exception {
        Enclosure enclosure = new Enclosure("Enclos", 10, 1, true);
        enclosure.welcomed(reindeer);
        reindeer.restOrActivate();
        assertFalse(reindeer.isResting());

        enclosure.performActivity(reindeer);

        assertTrue(reindeer.isResting());
    }

    // ------------------------------------------------------------------ accès

    @Test
    void chaletAcceptsSameGenderAndRefusesTheOther() throws Exception {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 10, 3);
        chalet.welcomed(new Elf("A", Gender.FEMALE, 50));

        assertDoesNotThrow(() -> chalet.welcomed(new Elf("B", Gender.FEMALE, 60)));
        assertThrows(AccessDeniedException.class, () -> chalet.welcomed(new Elf("C", Gender.MALE, 70)));
        assertEquals(2, chalet.getPresentCharactersNumber());
    }

    @Test
    void chaletBecomesOpenToTheOtherGenderOnceEmpty() throws Exception {
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 10, 2);
        Elf she = new Elf("Elle", Gender.FEMALE, 50);
        chalet.welcomed(she);
        chalet.withdraw(she);

        assertDoesNotThrow(() -> chalet.welcomed(new Elf("Lui", Gender.MALE, 50)));
    }

    @Test
    void enclosureRefusesAnotherSpecies() throws Exception {
        Enclosure enclosure = new Enclosure("Enclos", 10, 3, false);
        enclosure.welcomed(reindeer);

        assertThrows(AccessDeniedException.class,
                () -> enclosure.welcomed(new LivingSnowman("Olaf", Gender.MALE, 1)));
    }

    @Test
    void buildingsWithoutRoomRefuseEveryoneForTheRightReason() {
        // Maison du Père Noël et réserve : type accepté mais capacité nulle.
        assertThrows(CapacityExceededException.class, () -> new SantaClausHouse("Maison", 10).welcomed(elf));
        assertThrows(CapacityExceededException.class, () -> new Reserve("Réserve", 10, 5).welcomed(elf));
        // Tour de l'horloge : aucun type n'est autorisé.
        assertThrows(AccessDeniedException.class, () -> new ClockTower("Tour", 10).welcomed(elf));
    }

    // ------------------------------------------------------------------ bâtiments particuliers

    @Test
    void reserveDoesNotNeedMaintenance() {
        Reserve reserve = new Reserve("Réserve", 10, 5);
        reserve.setCleanlinessLevel(CleanlinessLevel.BAD);

        reserve.maintain();

        assertEquals(CleanlinessLevel.BAD, reserve.getCleanlinessLevel());
    }

    @Test
    void clockTowerGivesTheGameDate() {
        assertEquals(GameClock.getInstance().toString(), new ClockTower("Tour", 10).giveTime());
    }

    @Test
    void clockTowerOfAnEmptyVillageCountsZeroMagic() {
        assertEquals(0, new ClockTower("Tour", 10).computeTotalChristmasMagic(java.util.List.of()));
    }
}
