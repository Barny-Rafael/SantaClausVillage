package core;

import building.Building;
import building.ClockTower;
import building.PostOffice;
import building.Workshop;
import character.humanoid.Elf;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    private final ClockTower tower = new ClockTower("Tour", 10);
    private final Workshop workshop = new Workshop("Atelier", 10, 3);
    private final PostOffice office = new PostOffice("Poste", 10, 3);
    private final Elf elf = new Elf("Pim", null, 100);
    private final List<Building> buildings = List.of(tower, workshop, office);

    private Simulation simulation(String input) throws Exception {
        workshop.moveTo(elf);
        return new Simulation(new Village(100, 10, buildings), buildings, new Scanner(input), new Random(1));
    }

    @Test
    void requiresAClockTower() {
        List<Building> noTower = List.of(workshop);

        assertThrows(IllegalArgumentException.class,
                () -> new Simulation(new Village(100, 10, noTower), noTower, new Scanner(""), new Random(1)));
    }

    @Test
    void quittingKeepsTheGameInProgress() throws Exception {
        assertEquals(Simulation.Outcome.IN_PROGRESS, simulation("0\n").run());
    }

    @Test
    void endOfInputStopsTheGameWithoutError() throws Exception {
        assertEquals(Simulation.Outcome.IN_PROGRESS, simulation("").run());
    }

    @Test
    void invalidChoicesAreIgnored() throws Exception {
        assertEquals(Simulation.Outcome.IN_PROGRESS, simulation("abc\n99\n\n0\n").run());
    }

    @Test
    void victoryAboveThresholdAndDefeatBelowThreshold() throws Exception {
        Simulation game = simulation("0\n");
        elf.updateMagic(Simulation.VICTORY_MAGIC_THRESHOLD);
        assertEquals(Simulation.Outcome.IN_PROGRESS, game.evaluateOutcome()); // seuil non dépassé
        elf.updateMagic(1);
        assertEquals(Simulation.Outcome.VICTORY, game.evaluateOutcome());

        elf.updateMagic(-elf.getChristmasMagic() + Simulation.DEFEAT_MAGIC_THRESHOLD - 1);
        assertEquals(Simulation.Outcome.DEFEAT, game.evaluateOutcome());
    }

    @Test
    void victoryEndsTheRunImmediately() throws Exception {
        Simulation game = simulation("6\n6\n");
        elf.updateMagic(Simulation.VICTORY_MAGIC_THRESHOLD + 1);

        assertEquals(Simulation.Outcome.VICTORY, game.run());
        assertEquals(1, game.getTurn());
    }

    @Test
    void endingTheTurnAdvancesTheTurnCounter() throws Exception {
        Simulation game = simulation("6\n0\n");

        game.run();

        assertEquals(2, game.getTurn());
    }

    @Test
    void forbiddenTransferLeavesTheCharacterWhereItWas() throws Exception {
        // menu 3 : bâtiment source n°2 (atelier), personnage n°1, destination n°3 (poste, interdit aux lutins)
        Simulation game = simulation("3\n2\n1\n3\n0\n");

        game.run();

        assertSame(workshop, elf.getCurrentBuilding());
        assertEquals(List.of(elf), workshop.getPresentCharacters());
        assertTrue(office.getPresentCharacters().isEmpty());
    }

    @Test
    void successfulTransferMovesTheCharacter() throws Exception {
        Workshop other = new Workshop("Atelier 2", 10, 3);
        List<Building> three = List.of(tower, workshop, other);
        workshop.moveTo(elf);
        Simulation game = new Simulation(new Village(100, 10, three), three,
                new Scanner("3\n2\n1\n3\n0\n"), new Random(1));

        game.run();

        assertSame(other, elf.getCurrentBuilding());
        assertTrue(workshop.getPresentCharacters().isEmpty());
    }
}
