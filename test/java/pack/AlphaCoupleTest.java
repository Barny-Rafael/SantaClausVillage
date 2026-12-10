package pack;

import character.creature.Lycanthrope;
import enumeration.Gender;
import org.junit.jupiter.api.Test;
import testsupport.Console;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlphaCoupleTest {
    private final Lycanthrope male = new Lycanthrope("Mâle", Gender.MALE, 30, false);
    private final Lycanthrope female = new Lycanthrope("Femelle", Gender.FEMALE, 30, false);

    @Test
    void gettersReturnTheCouple() {
        AlphaCouple couple = new AlphaCouple(male, female);

        assertSame(male, couple.getMale());
        assertSame(female, couple.getFemale());
    }

    @Test
    void toStringMentionsBothPartners() {
        String text = new AlphaCouple(male, female).toString();

        assertTrue(text.startsWith("AlphaCouple{"), text);
        assertTrue(text.contains("name='Mâle"), text);
        assertTrue(text.contains("name='Femelle"), text);
    }

    @Test
    void reproduceAsksForTheNameOfEachChild() throws Exception {
        Pack pack = new Pack(new ArrayList<>(List.of(male, female)));
        // Au plus 7 portées : on fournit 7 noms pour que la saisie ne manque jamais.
        String names = "Un\nDeux\nTrois\nQuatre\nCinq\nSix\nSept\n";

        String output = Console.captureWithInput(names, pack::reproduce);

        int prompts = Console.count(output, "Please enter the name of the child");
        assertTrue(prompts >= 1 && prompts <= 7, "invites : " + prompts);
    }
}
