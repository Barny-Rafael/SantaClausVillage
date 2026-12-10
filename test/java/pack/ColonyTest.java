package pack;

import character.creature.Lycanthrope;
import enumeration.Gender;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColonyTest {
    private static Pack pack(String suffix) {
        return new Pack(new ArrayList<>(List.of(
                new Lycanthrope("M" + suffix, Gender.MALE, 30, false),
                new Lycanthrope("F" + suffix, Gender.FEMALE, 30, false))));
    }

    @Test
    void colonyKeepsItsPacks() {
        Pack first = pack("1");
        Colony colony = new Colony(new ArrayList<>(List.of(first)));

        assertEquals(List.of(first), colony.getPacks());
    }

    @Test
    void addAndRemovePack() {
        Colony colony = new Colony(new ArrayList<>());
        Pack first = pack("1");
        Pack second = pack("2");

        colony.addPack(first);
        colony.addPack(second);
        assertEquals(List.of(first, second), colony.getPacks());

        colony.removePack(first);
        assertEquals(List.of(second), colony.getPacks());
    }

    @Test
    void removingAnUnknownPackChangesNothing() {
        Pack first = pack("1");
        Colony colony = new Colony(new ArrayList<>(List.of(first)));

        colony.removePack(pack("2"));

        assertEquals(List.of(first), colony.getPacks());
    }

    @Test
    void lycanthropesToStringCoversEveryPack() {
        Colony colony = new Colony(new ArrayList<>(List.of(pack("1"), pack("2"))));
        String text = colony.lycanthropesToString();

        assertEquals(4, text.split("\n").length);
        for (String name : List.of("M1", "F1", "M2", "F2")) {
            assertTrue(text.contains("name='" + name), name);
        }
    }

    @Test
    void emptyColonyListsNobody() {
        assertEquals("", new Colony(new ArrayList<>()).lycanthropesToString());
    }

    @Test
    void colonyToStringTerminates() {
        Colony colony = new Colony(new ArrayList<>(List.of(pack("1"))));

        String text = assertDoesNotThrow(colony::toString);
        assertTrue(text.startsWith("Colony{"), text);
    }
}
