package communication;

import character.creature.Lycanthrope;
import enumeration.Gender;
import enumeration.HowlType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HowlTest {
    private final Lycanthrope wolf = new Lycanthrope("Fenrir", Gender.MALE, 30, false);

    @Test
    void gettersReturnConstructorValues() {
        Howl howl = new Howl(wolf, HowlType.SUBMISSION, true);

        assertSame(wolf, howl.getTransmitter());
        assertEquals(HowlType.SUBMISSION, howl.getType());
        assertTrue(howl.isResponse());
    }

    @Test
    void anInitialHowlIsNotAResponse() {
        assertFalse(new Howl(wolf, HowlType.DOMINATION, false).isResponse());
    }

    @Test
    void toStringMentionsTypeAndResponseFlag() {
        String text = new Howl(wolf, HowlType.AGGRESSION, false).toString();

        assertTrue(text.contains("AGGRESSION"), text);
        assertTrue(text.contains("isResponse=false"), text);
        assertTrue(text.contains("Fenrir"), text);
    }
}
