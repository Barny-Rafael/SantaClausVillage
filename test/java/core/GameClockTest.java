package core;

import enumeration.Season;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testsupport.ClockReset;

import static org.junit.jupiter.api.Assertions.*;

/** L'horloge est un singleton : chaque test la remet au 1er décembre de l'an 1. */
class GameClockTest {
    private final GameClock clock = GameClock.getInstance();

    @BeforeEach
    void resetClock() {
        ClockReset.toStart();
    }

    @Test
    void isASingleton() {
        assertSame(GameClock.getInstance(), GameClock.getInstance());
    }

    @Test
    void gameStartsOnFirstOfDecember() {
        assertEquals(1, clock.getDay());
        assertEquals(12, clock.getMonth());
        assertEquals(1, clock.getYear());
        assertEquals(Season.WINTER, clock.getSeason());
    }

    @Test
    void advanceMovesOneDayForward() {
        clock.advance();

        assertEquals(2, clock.getDay());
        assertEquals(12, clock.getMonth());
    }

    @Test
    void monthEndsAfterTenDays() {
        ClockReset.set(GameClock.DAYS_PER_MONTH, 5, 1);
        clock.advance();

        assertEquals(1, clock.getDay());
        assertEquals(6, clock.getMonth());
        assertEquals(1, clock.getYear());
    }

    @Test
    void yearEndsAfterDecember() {
        ClockReset.set(GameClock.DAYS_PER_MONTH, GameClock.MONTHS_PER_YEAR, 1);
        clock.advance();

        assertEquals(1, clock.getDay());
        assertEquals(1, clock.getMonth());
        assertEquals(2, clock.getYear());
    }

    @Test
    void tenAdvancesFromTheStartReachJanuaryOfYearTwo() {
        for (int i = 0; i < GameClock.DAYS_PER_MONTH; i++) {
            clock.advance();
        }

        assertEquals(1, clock.getDay());
        assertEquals(1, clock.getMonth());
        assertEquals(2, clock.getYear());
    }

    @Test
    void seasonsFollowTheMonths() {
        Season[] expected = {
                Season.WINTER, Season.WINTER,                       // janvier, février
                Season.SPRING, Season.SPRING, Season.SPRING,        // mars, avril, mai
                Season.SUMMER, Season.SUMMER, Season.SUMMER,        // juin, juillet, août
                Season.AUTUMN, Season.AUTUMN, Season.AUTUMN,        // septembre, octobre, novembre
                Season.WINTER                                       // décembre
        };
        for (int month = 1; month <= GameClock.MONTHS_PER_YEAR; month++) {
            ClockReset.set(1, month, 1);
            assertEquals(expected[month - 1], clock.getSeason(), "mois " + month);
        }
    }

    @Test
    void matingSeasonLastsFromJanuaryToMarch() {
        for (int month = 1; month <= GameClock.MONTHS_PER_YEAR; month++) {
            ClockReset.set(5, month, 1);
            assertEquals(month <= 3, clock.isMatingSeason(), "mois " + month);
        }
    }

    @Test
    void matingSeasonStartsOnlyOnFirstDayOfJanuary() {
        ClockReset.set(1, 1, 1);
        assertTrue(clock.isMatingSeasonStarting());

        ClockReset.set(2, 1, 1);
        assertFalse(clock.isMatingSeasonStarting());
        ClockReset.set(1, 2, 1);
        assertFalse(clock.isMatingSeasonStarting());
        ClockReset.set(1, 12, 1);
        assertFalse(clock.isMatingSeasonStarting());
    }

    @Test
    void toStringShowsDateAndSeason() {
        assertEquals("1 décembre, an 1 (Hiver)", clock.toString());

        ClockReset.set(7, 6, 3);
        assertEquals("7 juin, an 3 (Été)", clock.toString());
    }
}
