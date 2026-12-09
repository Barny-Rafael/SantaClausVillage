package building;

import character.Character;
import character.creature.*;
import character.humanoid.*;
import enumeration.Gender;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class BuildingRulesTest {
    private final Elf elf = new Elf("Pim", null, 100);
    private final PostalElf postal = new PostalElf("Poe", null, 80);
    private final ChristmasFairy fairy = new ChristmasFairy("Fae", null, 200);
    private final Reindeers reindeer = new Reindeers("Comète", null, 5);

    @Test
    void workplacesOnlyAcceptTheirWorkers() {
        Workshop workshop = new Workshop("Atelier", 10, 5);
        PostOffice office = new PostOffice("Poste", 10, 5);

        assertDoesNotThrow(() -> workshop.checkAccess(elf));
        assertDoesNotThrow(() -> workshop.checkAccess(fairy));
        assertThrows(AccessDeniedException.class, () -> workshop.checkAccess(postal));
        assertDoesNotThrow(() -> office.checkAccess(postal));
        assertThrows(AccessDeniedException.class, () -> office.checkAccess(elf));
    }

    @Test
    void toyShopAndChaletRefuseCreatures() {
        for (Building building : List.of(new ToyShop("Jouets", 10, 2), new DormitoryChalet("Chalet", 10, 2))) {
            assertDoesNotThrow(() -> building.checkAccess(elf));
            assertThrows(AccessDeniedException.class, () -> building.checkAccess(reindeer));
        }
    }

    @Test
    void chaletRefusesMixedGenders() throws Exception {
        assumeTrue(Gender.values().length >= 2, "Gender n'a pas encore deux constantes");
        DormitoryChalet chalet = new DormitoryChalet("Chalet", 10, 3);
        chalet.welcomed(new Elf("A", Gender.values()[0], 50));

        assertThrows(AccessDeniedException.class,
                () -> chalet.welcomed(new Elf("B", Gender.values()[1], 50)));
        assertEquals(1, chalet.getPresentCharactersNumber());
    }

    @Test
    void enclosureAcceptsOnlyOneSpeciesAtATime() throws Exception {
        Enclosure enclosure = new Enclosure("Enclos", 30, 3, false);
        NorthSpirit spirit = new NorthSpirit("Boréal", null, 900);
        enclosure.welcomed(reindeer);

        assertDoesNotThrow(() -> enclosure.welcomed(new Reindeers("Éclair", null, 4)));
        assertThrows(AccessDeniedException.class, () -> enclosure.welcomed(spirit));

        for (Character occupant : List.copyOf(enclosure.getPresentCharacters())) {
            enclosure.withdraw(occupant);
        }
        assertDoesNotThrow(() -> enclosure.welcomed(spirit));
        assertThrows(AccessDeniedException.class, () -> enclosure.checkAccess(elf));
    }

    @Test
    void openAndUniqueFlagsMatchBuildingType() {
        assertTrue(new Playground("Jeux", 10, 2).isOpen());
        assertTrue(new Enclosure("Ouvert", 10, 2, true).isOpen());
        assertFalse(new Enclosure("Fermé", 10, 2, false).isOpen());
        assertFalse(new Workshop("Atelier", 10, 2).isOpen());
        // isUnique() est un indicateur : l'unicité réelle n'est pas contrôlée.
        assertTrue(new SantaClausHouse("Maison", 10).isUnique());
        assertTrue(new ClockTower("Tour", 10).isUnique());
    }

    @Test
    void uninhabitableBuildingsNeverAcceptAnyone() {
        for (Building building : List.of(new SantaClausHouse("Maison", 10),
                new ClockTower("Tour", 10), new Reserve("Réserve", 10, 5))) {
            assertEquals(0, building.getCapacity());
            // Le type d'exception diffère selon le bâtiment (ClockTower refuse l'accès).
            Exception refusal = assertThrows(Exception.class, () -> building.welcomed(elf));
            assertTrue(refusal instanceof CapacityExceededException || refusal instanceof AccessDeniedException);
            assertEquals(0, building.getPresentCharactersNumber());
        }
    }

    @Test
    void clockTowerSumsMagicOfGivenCharacters() {
        elf.updateMagic(5);
        fairy.updateMagic(-2);

        assertEquals(3, new ClockTower("Tour", 10).computeTotalChristmasMagic(List.of(elf, fairy)));
    }
}
