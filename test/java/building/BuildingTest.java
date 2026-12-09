package building;

import character.Character;
import character.creature.Reindeers;
import character.humanoid.Elf;
import enumeration.CleanlinessLevel;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Règles communes de Building, vérifiées à travers Workshop. */
class BuildingTest {
    // Gender n'a encore aucune constante : le sexe est laissé à null.
    private final Elf elf = new Elf("Pim", null, 100);
    private final Elf other = new Elf("Lou", null, 90);

    private static Workshop workshop(int capacity) {
        return new Workshop("Atelier", 50, capacity);
    }

    @Test
    void constructorRejectsNegativeAreaOrCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", -1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", 1, -1));
    }

    @Test
    void welcomeBeyondCapacityIsRefusedAndKeepsOccupants() throws Exception {
        Workshop w = workshop(1);
        w.welcomed(elf);

        assertThrows(CapacityExceededException.class, () -> w.welcomed(other));
        assertEquals(List.of(elf), w.getPresentCharacters());
    }

    @Test
    void unauthorizedOrNullCharacterIsRefused() {
        Workshop w = workshop(2);

        assertThrows(AccessDeniedException.class, () -> w.welcomed(new Reindeers("R", null, 3)));
        assertThrows(IllegalArgumentException.class, () -> w.moveTo(null));
        assertEquals(0, w.getPresentCharactersNumber());
    }

    @Test
    void occupantListCannotBeModifiedFromOutside() throws Exception {
        Workshop w = workshop(2);
        w.welcomed(elf);
        List<Character> occupants = w.getPresentCharacters();

        assertThrows(UnsupportedOperationException.class, () -> occupants.add(other));
        assertThrows(UnsupportedOperationException.class, occupants::clear);
        assertEquals(List.of(elf), w.getPresentCharacters());
    }

    @Test
    void maintainCleansDirtyEmptyBuilding() {
        Workshop w = workshop(1);
        w.setCleanlinessLevel(CleanlinessLevel.BAD);
        w.maintain();

        assertEquals(CleanlinessLevel.GOOD, w.getCleanlinessLevel());
    }

    @Test
    void maintainIgnoresDirtyOccupiedBuilding() throws Exception {
        Workshop w = workshop(1);
        w.welcomed(elf);
        w.setCleanlinessLevel(CleanlinessLevel.BAD);
        w.maintain();

        assertEquals(CleanlinessLevel.BAD, w.getCleanlinessLevel());
    }

    @Test
    void maintainIgnoresAverageBuilding() {
        Workshop w = workshop(1);
        w.setCleanlinessLevel(CleanlinessLevel.AVERAGE);
        w.maintain();

        assertEquals(CleanlinessLevel.AVERAGE, w.getCleanlinessLevel());
    }

    @Test
    void moveToTransfersCharacterBetweenBuildings() throws Exception {
        Workshop from = workshop(1);
        Workshop to = workshop(1);
        from.moveTo(elf);
        to.moveTo(elf);

        assertTrue(from.getPresentCharacters().isEmpty());
        assertEquals(List.of(elf), to.getPresentCharacters());
        assertSame(to, elf.getCurrentBuilding());
    }

    @Test
    void moveToSameFullBuildingDoesNotDuplicate() throws Exception {
        Workshop w = workshop(1);
        w.moveTo(elf);
        w.moveTo(elf);

        assertEquals(List.of(elf), w.getPresentCharacters());
    }

    @Test
    void moveToFullBuildingKeepsPreviousLocation() throws Exception {
        Workshop from = workshop(1);
        Workshop full = workshop(1);
        from.moveTo(elf);
        full.moveTo(other);

        assertThrows(CapacityExceededException.class, () -> full.moveTo(elf));
        assertEquals(List.of(elf), from.getPresentCharacters());
        assertEquals(List.of(other), full.getPresentCharacters());
        assertSame(from, elf.getCurrentBuilding());
    }

    @Test
    void moveToForbiddenBuildingKeepsPreviousLocation() throws Exception {
        Workshop from = workshop(1);
        PostOffice office = new PostOffice("Poste", 20, 1);
        from.moveTo(elf);

        assertThrows(AccessDeniedException.class, () -> office.moveTo(elf));
        assertEquals(List.of(elf), from.getPresentCharacters());
        assertTrue(office.getPresentCharacters().isEmpty());
        assertSame(from, elf.getCurrentBuilding());
    }
}
