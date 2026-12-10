package character.humanoid;

import enumeration.Gender;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElfTest {
    private final Elf elf = new Elf("Pip", Gender.MALE, 120);

    @Test
    void elfIsNotAPranksterAtFirst() {
        assertFalse(elf.isPrankster());
    }

    @Test
    void pranksterOrNotTogglesTheState() {
        elf.pranksterOrNot();
        assertTrue(elf.isPrankster());
        elf.pranksterOrNot();
        assertFalse(elf.isPrankster());
    }

    @Test
    void toStringMentionsPranksterState() {
        assertTrue(elf.toString().contains("prankster: false"), elf.toString());
        elf.pranksterOrNot();
        assertTrue(elf.toString().contains("prankster: true"), elf.toString());
    }

    @Test
    void everyActivityGivesTenMagicToAnElf() {
        elf.behaveAsSupernaturalBeing();
        elf.work();
        elf.haveFun();

        assertEquals(30, elf.getChristmasMagic());
    }

    @Test
    void humanoidsAreSupernaturalOrWorkersAsExpected() {
        assertTrue(new ChristmasFairy("F", Gender.FEMALE, 300) instanceof interfaces.SupernaturalBeing);
        assertTrue(new ChristmasFairy("F", Gender.FEMALE, 300) instanceof interfaces.Work);
        assertTrue(new PostalElf("P", Gender.MALE, 90) instanceof interfaces.Work);
        assertFalse(((Object) new PostalElf("P", Gender.MALE, 90)) instanceof interfaces.SupernaturalBeing);
        assertTrue(new VisitorChild("V", Gender.FEMALE, 8) instanceof interfaces.Fun);
        assertFalse(((Object) new VisitorChild("V", Gender.FEMALE, 8)) instanceof interfaces.Work);
    }
}
