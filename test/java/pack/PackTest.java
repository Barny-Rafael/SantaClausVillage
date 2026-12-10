package pack;

import character.creature.Lycanthrope;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.Rank;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** La force est aléatoire : on vérifie la hiérarchie par des propriétés, pas par des valeurs. */
class PackTest {
    private static final int REPETITIONS = 100;

    private static List<Lycanthrope> sixAdults() {
        return new ArrayList<>(List.of(
                new Lycanthrope("M1", Gender.MALE, 30, false),
                new Lycanthrope("F1", Gender.FEMALE, 30, false),
                new Lycanthrope("M2", Gender.MALE, 40, false),
                new Lycanthrope("F2", Gender.FEMALE, 45, false),
                new Lycanthrope("M3", Gender.MALE, 25, false),
                new Lycanthrope("F3", Gender.FEMALE, 50, false)));
    }

    @Test
    void membersKnowTheirPack() {
        Pack pack = new Pack(sixAdults());

        for (Lycanthrope l : pack.getLycanthropes()) {
            assertSame(pack, l.getPack(), l.getName());
        }
    }

    @Test
    void membersAreSortedFromStrongestToWeakest() {
        for (int i = 0; i < REPETITIONS; i++) {
            List<Lycanthrope> members = new Pack(sixAdults()).getLycanthropes();

            for (int j = 0; j < members.size() - 1; j++) {
                assertTrue(members.get(j).getStrength() >= members.get(j + 1).getStrength(),
                        "classement non décroissant en force");
            }
        }
    }

    @Test
    void alphaCoupleIsAnAdultMaleAndAnAdultFemale() {
        for (int i = 0; i < REPETITIONS; i++) {
            AlphaCouple couple = new Pack(sixAdults()).getAlphaCouple();

            assertNotNull(couple);
            assertEquals(Gender.MALE, couple.getMale().getGender());
            assertEquals(Gender.FEMALE, couple.getFemale().getGender());
            assertEquals(AgeCategory.ADULT, couple.getMale().getAgeCategory());
            assertEquals(AgeCategory.ADULT, couple.getFemale().getAgeCategory());
        }
    }

    @Test
    void onlyTheAlphaCoupleIsAlpha() {
        for (int i = 0; i < REPETITIONS; i++) {
            Pack pack = new Pack(sixAdults());
            AlphaCouple couple = pack.getAlphaCouple();
            int alphas = 0;

            for (Lycanthrope l : pack.getLycanthropes()) {
                if (l.getRank() == Rank.ALPHA) {
                    alphas++;
                    assertTrue(l == couple.getMale() || l == couple.getFemale(), l.getName());
                }
            }
            assertEquals(2, alphas);
        }
    }

    @Test
    void everyMemberHasARank() {
        Pack pack = new Pack(sixAdults());

        for (Lycanthrope l : pack.getLycanthropes()) {
            assertNotNull(l.getRank(), l.getName());
        }
    }

    @Test
    void omegaIsAWeakNonAlphaAdult() {
        for (int i = 0; i < REPETITIONS; i++) {
            Pack pack = new Pack(sixAdults());
            double average = pack.getLycanthropes().stream().mapToInt(Lycanthrope::getStrength).average().orElse(0);

            for (Lycanthrope l : pack.getLycanthropes()) {
                boolean weakNonAlphaAdult = l.getAgeCategory() == AgeCategory.ADULT
                        && l.getStrength() < average
                        && l != pack.getAlphaCouple().getMale()
                        && l != pack.getAlphaCouple().getFemale();
                assertEquals(weakNonAlphaAdult, l.getRank() == Rank.OMEGA, l.getName());
            }
        }
    }

    @Test
    void nonAlphaMembersGetDifferentRanksInOrderOfStrength() {
        // Rangs attribués dans l'ordre de force : BETA, GAMMA, DELTA... (avant que les faibles ne passent OMEGA).
        for (int i = 0; i < REPETITIONS; i++) {
            Pack pack = new Pack(sixAdults());
            List<Rank> seen = new ArrayList<>();

            for (Lycanthrope l : pack.getLycanthropes()) {
                if (l.getRank() != Rank.ALPHA && l.getRank() != Rank.OMEGA) {
                    assertFalse(seen.contains(l.getRank()), "rang en double : " + l.getRank());
                    seen.add(l.getRank());
                }
            }
        }
    }

    @Test
    void addLycanthropeMakesItTheOmegaOfThePack() {
        Pack pack = new Pack(sixAdults());
        Lycanthrope newcomer = new Lycanthrope("Nouveau", Gender.MALE, 30, false);

        pack.addLycanthrope(newcomer);

        assertTrue(pack.getLycanthropes().contains(newcomer));
        assertSame(pack, newcomer.getPack());
        assertEquals(Rank.OMEGA, newcomer.getRank());
    }

    @Test
    void removeLycanthropeFreesTheWolf() {
        Pack pack = new Pack(sixAdults());
        Lycanthrope leaving = pack.getLycanthropes().get(2);

        pack.removeLycanthrope(leaving);

        assertFalse(pack.getLycanthropes().contains(leaving));
        assertEquals(5, pack.getLycanthropes().size());
        assertNull(leaving.getPack());
        assertNull(leaving.getRank());
    }

    @Test
    void formAlphaCoupleCanImposeTheMale() {
        Pack pack = new Pack(sixAdults());
        Lycanthrope chosen = pack.getLycanthropes().stream()
                .filter(l -> l.getGender() == Gender.MALE && l != pack.getAlphaCouple().getMale())
                .findFirst().orElseThrow();

        pack.formAlphaCouple(chosen);

        assertSame(chosen, pack.getAlphaCouple().getMale());
        assertEquals(Rank.ALPHA, chosen.getRank());
        assertEquals(Gender.FEMALE, pack.getAlphaCouple().getFemale().getGender());
    }

    @Test
    void lycanthropesToStringListsEveryMemberOnItsOwnLine() {
        Pack pack = new Pack(sixAdults());
        String text = pack.lycanthropesToString();

        assertEquals(6, text.split("\n").length);
        for (String name : List.of("M1", "F1", "M2", "F2", "M3", "F3")) {
            assertTrue(text.contains("name='" + name), name);
        }
    }

    @Test
    void packToStringTerminatesAndMentionsTheAlphaCouple() {
        Pack pack = new Pack(sixAdults());

        String text = assertDoesNotThrow(pack::toString);
        assertTrue(text.contains("alphaCouple=AlphaCouple"), text);
    }
}
