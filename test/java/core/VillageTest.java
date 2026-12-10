package core;

import building.Building;
import building.ClockTower;
import building.Playground;
import building.SantaClausHouse;
import building.ToyShop;
import building.Workshop;
import character.Character;
import character.humanoid.Elf;
import enumeration.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.ThrowingSupplier;
import testsupport.ClockReset;
import testsupport.Console;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class VillageTest {
    @BeforeEach
    void resetClock() {
        ClockReset.toStart();
    }

    private static Village emptyVillage() {
        return new Village(1000, 100, List.of());
    }

    // ------------------------------------------------------------------ construction

    @Test
    void villageRefusesBuildingsLargerThanItsSurface() {
        List<Building> buildings = List.of(new Workshop("A", 60, 1), new Workshop("B", 50, 1));

        assertThrows(IllegalArgumentException.class, () -> new Village(100, 10, buildings));
    }

    @Test
    void villageRefusesBuildingsOverItsCapacity() {
        List<Building> buildings = List.of(new Workshop("A", 10, 6), new Workshop("B", 10, 5));

        assertThrows(IllegalArgumentException.class, () -> new Village(1000, 10, buildings));
    }

    @Test
    void villageAcceptsBuildingsExactlyAtTheLimits() {
        List<Building> buildings = List.of(new Workshop("A", 60, 6), new Workshop("B", 40, 4));

        assertDoesNotThrow(() -> new Village(100, 10, buildings));
    }

    @Test
    void villageKeepsItsOwnCopyOfTheBuildingList() {
        List<Building> given = new ArrayList<>(List.of(new Workshop("A", 10, 1)));
        Village village = new Village(100, 10, given);

        given.add(new Workshop("B", 10, 1));

        assertEquals(1, village.getBuildings().size());
    }

    @Test
    void buildingListCannotBeModifiedFromOutside() {
        Village village = new Village(100, 10, List.of(new Workshop("A", 10, 1)));

        assertThrows(UnsupportedOperationException.class, () -> village.getBuildings().add(new Workshop("B", 1, 1)));
    }

    @Test
    void villageHasTheSingletonsOfSantaAndTheClock() {
        Village village = emptyVillage();

        assertSame(SantaClaus.getInstance(), village.getSanta());
        assertSame(GameClock.getInstance(), village.getClock());
    }

    // ------------------------------------------------------------------ personnages

    @Test
    void charactersAreCountedAcrossBuildings() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        Playground playground = new Playground("Jeux", 10, 2);
        Elf a = new Elf("A", Gender.MALE, 10);
        Elf b = new Elf("B", Gender.FEMALE, 10);
        Elf c = new Elf("C", Gender.MALE, 10);
        workshop.welcomed(a);
        workshop.welcomed(b);
        playground.welcomed(c);
        Village village = new Village(100, 10, List.of(workshop, playground));

        List<Character> all = village.getAllCharacters();

        assertEquals(3, village.getCharacterCount());
        assertEquals(3, all.size());
        assertTrue(all.containsAll(List.of(a, b, c)));
    }

    @Test
    void emptyVillageHasNoCharacterAndNoMagic() {
        Village village = emptyVillage();

        assertEquals(0, village.getCharacterCount());
        assertTrue(village.getAllCharacters().isEmpty());
        assertEquals(0, village.getTotalMagic());
    }

    @Test
    void totalMagicIsTheSumOverAllCharactersWithOrWithoutClockTower() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        Elf a = new Elf("A", Gender.MALE, 10);
        Elf b = new Elf("B", Gender.FEMALE, 10);
        workshop.welcomed(a);
        workshop.welcomed(b);
        a.updateMagic(30);
        b.updateMagic(-5);

        assertEquals(25, new Village(100, 10, List.of(workshop)).getTotalMagic());
        assertEquals(25, new Village(100, 10, List.of(workshop, new ClockTower("Tour", 10))).getTotalMagic());
    }

    // ------------------------------------------------------------------ victoire / défaite

    private static Village villageWithTotalMagic(int magic) throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 1);
        Elf elf = new Elf("A", Gender.MALE, 10);
        workshop.welcomed(elf);
        elf.updateMagic(magic);
        return new Village(100, 10, List.of(workshop));
    }

    @Test
    void villageWinsAtFiveHundredMagic() throws Exception {
        assertFalse(villageWithTotalMagic(499).isWon());
        assertTrue(villageWithTotalMagic(500).isWon());
        assertTrue(villageWithTotalMagic(800).isWon());
    }

    @Test
    void villageLosesAtMinusOneHundredMagic() throws Exception {
        assertFalse(villageWithTotalMagic(-99).isLost());
        assertTrue(villageWithTotalMagic(-100).isLost());
        assertTrue(villageWithTotalMagic(-300).isLost());
    }

    @Test
    void gameIsOverOnlyWhenWonOrLost() throws Exception {
        assertFalse(villageWithTotalMagic(0).isGameOver());
        assertTrue(villageWithTotalMagic(500).isGameOver());
        assertTrue(villageWithTotalMagic(-100).isGameOver());
    }

    // ------------------------------------------------------------------ tours et actions

    @Test
    void santaHasNoActionBeforeTheFirstTurn() {
        Village village = emptyVillage();

        assertEquals(0, village.getTurn());
        assertEquals(0, village.getActionsLeft());
        assertFalse(village.hasActionsLeft());
    }

    @Test
    void playingATurnGivesSantaFiveActions() throws Exception {
        Village village = emptyVillage();

        Console.capture(village::playTurn);

        assertEquals(1, village.getTurn());
        assertEquals(5, village.getActionsLeft());
        assertTrue(village.hasActionsLeft());
    }

    @Test
    void useActionConsumesOneActionAndStopsAtZero() throws Exception {
        Village village = emptyVillage();
        Console.capture(village::playTurn);

        for (int i = 0; i < 5; i++) {
            assertTrue(village.hasActionsLeft());
            village.useAction();
        }
        assertFalse(village.hasActionsLeft());

        village.useAction();
        assertEquals(0, village.getActionsLeft());
    }

    @Test
    void nextTurnRefillsSantaActions() throws Exception {
        Village village = emptyVillage();
        Console.capture(village::playTurn);
        village.useAction();
        village.useAction();

        Console.capture(village::playTurn);

        assertEquals(2, village.getTurn());
        assertEquals(5, village.getActionsLeft());
    }

    @Test
    void firstTurnKeepsTheStartDateThenEachTurnAdvancesOneDay() throws Exception {
        Village village = emptyVillage();
        GameClock clock = village.getClock();

        Console.capture(village::playTurn);
        assertEquals(1, clock.getDay());

        Console.capture(village::playTurn);
        assertEquals(2, clock.getDay());

        Console.capture(village::playTurn);
        assertEquals(3, clock.getDay());
    }

    @Test
    void aTurnMakesCharactersDoTheActivityOfTheirBuilding() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 1);
        Elf elf = new Elf("Pim", Gender.MALE, 100);
        workshop.welcomed(elf);
        Village village = new Village(100, 10, List.of(workshop));

        Console.capture(village::playTurn);

        assertEquals(10, elf.getChristmasMagic());
    }

    @Test
    void aTurnAnnouncesVictoryWhenMagicIsHighEnough() throws Exception {
        Village village = villageWithTotalMagic(600);

        String output = Console.capture(village::playTurn);

        assertTrue(village.isWon());
        assertTrue(output.contains("GAGNÉ"), output);
        assertFalse(output.contains("PERDU"), output);
    }

    @Test
    void aTurnAnnouncesDefeatWhenMagicIsTooLow() throws Exception {
        Village village = villageWithTotalMagic(-300);

        String output = Console.capture(village::playTurn);

        assertTrue(village.isLost());
        assertTrue(output.contains("PERDU"), output);
        assertFalse(output.contains("GAGNÉ"), output);
    }

    @Test
    void severalTurnsNeverLoseABuildingOrCreateACharacter() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        ToyShop toyShop = new ToyShop("Jouets", 10, 2);
        workshop.welcomed(new Elf("A", Gender.MALE, 10));
        toyShop.welcomed(new Elf("B", Gender.FEMALE, 10));
        Village village = new Village(100, 10, List.of(workshop, toyShop, new SantaClausHouse("Maison", 10)));

        Console.capture(() -> {
            for (int i = 0; i < 30; i++) {
                village.playTurn();
                assertEquals(3, village.getBuildings().size());
                assertTrue(village.getCharacterCount() <= 2);
            }
        });
    }

    // ------------------------------------------------------------------ affichage

    @Test
    void displayCharacterCountPrintsTheNumberOfCharacters() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        workshop.welcomed(new Elf("A", Gender.MALE, 10));
        Village village = new Village(100, 10, List.of(workshop));

        String output = Console.capture(village::displayCharacterCount);

        assertEquals("Personnages présents au village : 1", output.trim());
    }

    @Test
    void displayVillageStatusShowsDateMagicAndCharacters() throws Exception {
        Workshop workshop = new Workshop("Atelier", 10, 2);
        workshop.welcomed(new Elf("Pim", Gender.MALE, 10));
        Village village = new Village(100, 10, List.of(workshop));

        String output = Console.capture(village::displayVillageStatus);

        assertTrue(output.contains("1 décembre, an 1"), output);
        assertTrue(output.contains("Magie de Noël totale : 0"), output);
        assertTrue(output.contains("== Atelier"), output);
        assertTrue(output.contains("Pim (Elf)"), output);
    }

    // ------------------------------------------------------------------ village de départ

    @Test
    void defaultVillageIsBuiltWithItsBuildingsAndCharacters() {
        Village village = assertDoesNotThrow((ThrowingSupplier<Village>) Village::createDefault);

        assertEquals(11, village.getBuildings().size());
        assertEquals(10, village.getCharacterCount());
        assertEquals(0, village.getTotalMagic());
        assertFalse(village.isGameOver());
    }

    @Test
    void defaultVillageHasOneHouseAndOneClockTower() {
        Village village = Village.createDefault();

        assertEquals(1, village.getBuildings().stream().filter(b -> b instanceof SantaClausHouse).count());
        assertEquals(1, village.getBuildings().stream().filter(b -> b instanceof ClockTower).count());
    }

    @Test
    void defaultVillageCharactersKnowTheirBuilding() {
        Village village = Village.createDefault();

        for (Building building : village.getBuildings()) {
            for (Character character : building.getPresentCharacters()) {
                assertSame(building, character.getCurrentBuilding(), character.getName());
            }
        }
    }

    @Test
    void defaultVillageCanPlayAWholeTurn() throws Exception {
        Village village = Village.createDefault();

        Console.capture(village::playTurn);

        assertEquals(1, village.getTurn());
        assertEquals(5, village.getActionsLeft());
    }
}
