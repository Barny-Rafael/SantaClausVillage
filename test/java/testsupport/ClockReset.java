package testsupport;

import core.GameClock;

import java.lang.reflect.Field;

/**
 * GameClock est un singleton sans méthode de réinitialisation : les tests le remettent
 * dans un état connu par réflexion pour rester indépendants les uns des autres.
 */
public final class ClockReset {
    private ClockReset() {
    }

    /** Date de départ de la partie : 1er décembre, an 1. */
    public static void toStart() {
        set(1, 12, 1);
    }

    public static void set(int day, int month, int year) {
        GameClock clock = GameClock.getInstance();
        write(clock, "day", day);
        write(clock, "month", month);
        write(clock, "year", year);
    }

    private static void write(GameClock clock, String field, int value) {
        try {
            Field f = GameClock.class.getDeclaredField(field);
            f.setAccessible(true);
            f.setInt(clock, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Impossible de modifier GameClock." + field, e);
        }
    }
}
