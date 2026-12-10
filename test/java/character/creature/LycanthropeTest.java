package character.creature;

import communication.Howl;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.HowlType;
import enumeration.Rank;
import org.junit.jupiter.api.Test;
import pack.Pack;
import testsupport.Console;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * La force et l'impétuosité sont tirées au hasard (Random statique) : les tests vérifient donc
 * des intervalles et des invariants, jamais une valeur précise.
 */
class LycanthropeTest {
    private static final int REPETITIONS = 200;

    private static Lycanthrope wolf(String name, Gender gender, int age) {
        return new Lycanthrope(name, gender, age, false);
    }

    /** Meute de trois adultes : un mâle, une femelle et un second mâle. */
    private static Pack newPack(Lycanthrope... members) {
        return new Pack(new ArrayList<>(List.of(members)));
    }

    // ------------------------------------------------------------------ création

    @Test
    void newLycanthropeHasNoRankNoPackAndIsAWolf() {
        Lycanthrope l = new Lycanthrope("Loup", Gender.MALE, 30, true);

        assertNull(l.getRank());
        assertNull(l.getPack());
        assertFalse(l.isHuman());
        assertTrue(l.isDeaf());
        assertEquals(0, l.getDomination());
    }

    @Test
    void ageDecidesTheAgeCategory() {
        assertEquals(AgeCategory.YOUNG, wolf("a", Gender.MALE, 0).getAgeCategory());
        assertEquals(AgeCategory.YOUNG, wolf("b", Gender.MALE, 17).getAgeCategory());
        assertEquals(AgeCategory.ADULT, wolf("c", Gender.MALE, 18).getAgeCategory());
        assertEquals(AgeCategory.ADULT, wolf("d", Gender.MALE, 59).getAgeCategory());
        assertEquals(AgeCategory.OLD, wolf("e", Gender.MALE, 60).getAgeCategory());
    }

    @Test
    void strengthStaysInTheRangeOfItsAgeCategory() {
        for (int i = 0; i < REPETITIONS; i++) {
            int young = wolf("y", Gender.MALE, 5).getStrength();
            int old = wolf("o", Gender.MALE, 80).getStrength();
            int adult = wolf("a", Gender.MALE, 30).getStrength();

            assertTrue(young >= 0 && young <= 33, "jeune : " + young);
            assertTrue(old >= 34 && old <= 66, "vieux : " + old);
            assertTrue(adult >= 67 && adult <= 99, "adulte : " + adult);
        }
    }

    @Test
    void impetuosityIsBetweenOneAndOneHundred() {
        for (int i = 0; i < REPETITIONS; i++) {
            int impetuosity = wolf("w", Gender.FEMALE, 30).getImpetuosity();

            assertTrue(impetuosity >= 1 && impetuosity <= 100, "impétuosité : " + impetuosity);
        }
    }

    @Test
    void constructorWithPackKeepsThePack() {
        Pack pack = new Pack(new ArrayList<>(List.of(wolf("M", Gender.MALE, 30), wolf("F", Gender.FEMALE, 30))));
        Lycanthrope member = pack.getLycanthropes().get(0);

        assertSame(pack, member.getPack());
    }

    // ------------------------------------------------------------------ niveau

    @Test
    void levelDependsOnAgeCategoryStrengthDominationAndRank() {
        Lycanthrope young = wolf("y", Gender.MALE, 5);
        Lycanthrope adult = wolf("a", Gender.MALE, 30);
        Lycanthrope old = wolf("o", Gender.MALE, 80);
        int rankBonus = Rank.values().length - Rank.ALPHA.ordinal(); // 24

        for (Lycanthrope l : List.of(young, adult, old)) {
            l.setRank(Rank.ALPHA);
            l.calculateLevel();
        }

        assertEquals(young.getStrength() + young.getDomination() + rankBonus, young.getLevel());
        assertEquals(3 * (adult.getStrength() + adult.getDomination() + rankBonus), adult.getLevel());
        assertEquals(2 * (old.getStrength() + old.getDomination() + rankBonus), old.getLevel());
    }

    @Test
    void lowerRankGivesLowerLevel() {
        Lycanthrope l = wolf("a", Gender.MALE, 30);
        l.setRank(Rank.ALPHA);
        l.calculateLevel();
        int alphaLevel = l.getLevel();

        l.setRank(Rank.OMEGA);
        l.calculateLevel();

        assertTrue(l.getLevel() < alphaLevel);
        assertEquals(3 * (l.getStrength() + l.getDomination() + 1), l.getLevel());
    }

    // ------------------------------------------------------------------ hurlements

    @Test
    void howlReturnsAndPrintsTheHowl() throws Exception {
        Lycanthrope l = wolf("Fenrir", Gender.MALE, 30);
        Howl[] result = new Howl[1];

        String output = Console.capture(() -> result[0] = l.howl(HowlType.DOMINATION, false));

        assertSame(l, result[0].getTransmitter());
        assertEquals(HowlType.DOMINATION, result[0].getType());
        assertFalse(result[0].isResponse());
        assertTrue(output.contains("DOMINATION"), output);
    }

    @Test
    void deafWolfDoesNotAnswerAHowl() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope deaf = new Lycanthrope("Sourd", Gender.MALE, 30, true);
        Pack pack = newPack(caller, deaf, wolf("F", Gender.FEMALE, 30));

        String output = Console.capture(() -> deaf.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, false)));

        assertEquals("", output);
        assertSame(pack, deaf.getPack());
    }

    @Test
    void wolfThatBecameDeafStopsAnswering() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope listener = wolf("Ecoute", Gender.FEMALE, 30);
        newPack(caller, listener);
        listener.becomesDeaf();

        String output = Console.capture(() -> listener.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, false)));

        assertTrue(listener.isDeaf());
        assertEquals("", output);
    }

    @Test
    void packMateAlwaysAnswersABelongingHowl() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope mate = wolf("Frère", Gender.FEMALE, 30);
        newPack(caller, mate);

        for (int i = 0; i < 20; i++) {
            String output = Console.capture(() -> mate.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, false)));

            assertEquals(1, Console.count(output, "Howl{"), output);
            assertTrue(output.contains("isResponse=true"), output);
        }
    }

    @Test
    void aResponseIsNeverAnsweredAgain() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope mate = wolf("Frère", Gender.FEMALE, 30);
        newPack(caller, mate);

        String output = Console.capture(() -> mate.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, true)));

        assertEquals("", output);
    }

    @Test
    void onlyBelongingHowlsAreAnswered() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope mate = wolf("Frère", Gender.FEMALE, 30);
        newPack(caller, mate);

        for (HowlType type : List.of(HowlType.DOMINATION, HowlType.SUBMISSION, HowlType.AGGRESSION)) {
            String output = Console.capture(() -> mate.hearHowl(new Howl(caller, type, false)));

            assertEquals("", output, type.name());
        }
    }

    @Test
    void humanFormIgnoresHowls() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        Lycanthrope mate = wolf("Frère", Gender.FEMALE, 30);
        newPack(caller, mate);
        mate.transformIntoHuman();

        String output = Console.capture(() -> mate.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, false)));

        assertEquals("", output);
    }

    @Test
    void wolfFromAnotherPackSometimesAnswers() throws Exception {
        Lycanthrope caller = wolf("Appel", Gender.MALE, 30);
        newPack(caller, wolf("F1", Gender.FEMALE, 30));
        Lycanthrope stranger = wolf("Etranger", Gender.MALE, 30);
        newPack(stranger, wolf("F2", Gender.FEMALE, 30));

        for (int i = 0; i < 20; i++) {
            String output = Console.capture(() -> stranger.hearHowl(new Howl(caller, HowlType.PACK_BELONGING, false)));

            int answers = Console.count(output, "Howl{");
            assertTrue(answers == 0 || answers == 1, output);
        }
    }

    // ------------------------------------------------------------------ transformation

    @Test
    void transformingIntoHumanAlwaysSetsHumanAndOnlyLeavesThePackOnDeath() {
        for (int i = 0; i < REPETITIONS; i++) {
            Lycanthrope l = wolf("L", Gender.MALE, 30);
            Pack pack = newPack(l, wolf("F", Gender.FEMALE, 30));

            boolean died = l.transformIntoHuman();

            assertTrue(l.isHuman());
            if (died) {
                assertNull(l.getPack());
                assertFalse(pack.getLycanthropes().contains(l));
            } else {
                assertSame(pack, l.getPack());
                assertTrue(pack.getLycanthropes().contains(l));
            }
        }
    }

    @Test
    void aLonerCanTransformWithoutCrashing() {
        for (int i = 0; i < REPETITIONS; i++) {
            Lycanthrope loner = wolf("Solitaire", Gender.MALE, 30);

            assertDoesNotThrow(loner::transformIntoHuman);
            assertTrue(loner.isHuman());
        }
    }

    @Test
    void separatedFromPackRemovesWolfAndItsRank() {
        Lycanthrope l = wolf("L", Gender.MALE, 30);
        Pack pack = newPack(l, wolf("F", Gender.FEMALE, 30), wolf("X", Gender.MALE, 30));

        l.separatedFromPack();

        assertNull(l.getPack());
        assertNull(l.getRank());
        assertFalse(pack.getLycanthropes().contains(l));
    }

    // ------------------------------------------------------------------ domination

    @Test
    void attemptDominationIsIgnoredAgainstItself() {
        Lycanthrope l = wolf("L", Gender.MALE, 30);
        newPack(l, wolf("F", Gender.FEMALE, 30), wolf("X", Gender.MALE, 30));
        Rank before = l.getRank();
        int dominationBefore = l.getDomination();

        l.attemptDomination(l);

        assertEquals(before, l.getRank());
        assertEquals(dominationBefore, l.getDomination());
    }

    @Test
    void attemptDominationIsIgnoredWhenOneOfThemIsHuman() throws Exception {
        Lycanthrope attacker = wolf("A", Gender.MALE, 30);
        Lycanthrope target = wolf("T", Gender.MALE, 30);
        newPack(attacker, target, wolf("F", Gender.FEMALE, 30));

        attacker.transformIntoHuman();
        String output = Console.capture(() -> attacker.attemptDomination(target));
        assertEquals("", output, "un humain ne défie personne");

        Lycanthrope attacker2 = wolf("A2", Gender.MALE, 30);
        Lycanthrope target2 = wolf("T2", Gender.MALE, 30);
        newPack(attacker2, target2, wolf("F2", Gender.FEMALE, 30));
        target2.transformIntoHuman();
        output = Console.capture(() -> attacker2.attemptDomination(target2));
        assertEquals("", output, "un humain ne peut pas être défié");
    }

    @Test
    void theAlphaFemaleCannotBeChallenged() throws Exception {
        Lycanthrope attacker = wolf("A", Gender.MALE, 30);
        Pack pack = newPack(attacker, wolf("F", Gender.FEMALE, 30), wolf("X", Gender.MALE, 30));
        Lycanthrope alphaFemale = pack.getAlphaCouple().getFemale();
        int dominationBefore = alphaFemale.getDomination();

        String output = Console.capture(() -> attacker.attemptDomination(alphaFemale));

        assertEquals("", output);
        assertEquals(Rank.ALPHA, alphaFemale.getRank());
        assertEquals(dominationBefore, alphaFemale.getDomination());
    }

    @Test
    void challengesInsideAPackNeverCrash() {
        for (int i = 0; i < REPETITIONS; i++) {
            Lycanthrope m1 = wolf("M1", Gender.MALE, 30);
            Lycanthrope m2 = wolf("M2", Gender.MALE, 35);
            Lycanthrope f = wolf("F", Gender.FEMALE, 30);
            Lycanthrope young = wolf("J", Gender.MALE, 10);
            Pack pack = newPack(m1, m2, f, young);
            Lycanthrope attacker = pack.getLycanthropes().get(i % pack.getLycanthropes().size());
            Lycanthrope target = pack.getLycanthropes().get((i + 1 + i / 4) % pack.getLycanthropes().size());

            assertDoesNotThrow(() -> attacker.attemptDomination(target));
        }
    }

    // ------------------------------------------------------------------ affichage

    @Test
    void toStringOfAPackMemberTerminates() {
        Lycanthrope l = wolf("L", Gender.MALE, 30);
        Pack pack = newPack(l, wolf("F", Gender.FEMALE, 30));

        assertDoesNotThrow(() -> l.toString());
        assertDoesNotThrow(() -> pack.toString());
        assertTrue(l.toString().contains("name='L"), l.toString());
    }
}
