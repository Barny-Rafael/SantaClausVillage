package enumeration;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EnumerationTest {
    @Test
    void rankGoesFromAlphaToOmega() {
        Rank[] ranks = Rank.values();

        assertEquals(24, ranks.length); // alphabet grec
        assertEquals(Rank.ALPHA, ranks[0]);
        assertEquals(Rank.BETA, ranks[1]);
        assertEquals(Rank.OMEGA, ranks[ranks.length - 1]);
    }

    @Test
    void seasonToStringIsTheFrenchLabel() {
        assertEquals("Hiver", Season.WINTER.toString());
        assertEquals("Printemps", Season.SPRING.toString());
        assertEquals("Été", Season.SUMMER.toString());
        assertEquals("Automne", Season.AUTUMN.toString());
    }

    @Test
    void genderHasMaleAndFemale() {
        assertEquals(Set.of(Gender.MALE, Gender.FEMALE), Set.of(Gender.values()));
    }

    @Test
    void ageCategoriesAreYoungAdultOld() {
        assertArrayEquals3(AgeCategory.values(), AgeCategory.YOUNG, AgeCategory.ADULT, AgeCategory.OLD);
    }

    @Test
    void cleanlinessGoesFromBadToGood() {
        assertArrayEquals3(CleanlinessLevel.values(),
                CleanlinessLevel.BAD, CleanlinessLevel.AVERAGE, CleanlinessLevel.GOOD);
    }

    @Test
    void howlTypesHaveADescription() {
        assertEquals(4, HowlType.values().length);
        for (HowlType type : HowlType.values()) {
            assertNotNull(type.getDescription());
            assertFalse(type.getDescription().isBlank(), type.name());
        }
        assertEquals("Domination", HowlType.DOMINATION.getDescription());
    }

    @Test
    void pranksHaveDistinctDescriptions() {
        Set<String> descriptions = new HashSet<>();
        for (Prank prank : Prank.values()) {
            assertFalse(prank.getDescription().isBlank(), prank.name());
            descriptions.add(prank.getDescription());
        }
        assertEquals(Prank.values().length, descriptions.size());
        assertEquals("lait magique", Prank.MAGIC_MILK.getDescription());
    }

    private static void assertArrayEquals3(Object[] actual, Object first, Object second, Object third) {
        assertEquals(3, actual.length);
        assertSame(first, actual[0]);
        assertSame(second, actual[1]);
        assertSame(third, actual[2]);
    }
}
