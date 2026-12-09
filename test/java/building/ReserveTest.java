package building;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReserveTest {
    private final Reserve reserve = new Reserve("Réserve", 10, 5);

    @Test
    void storeOnlyAcceptsRemainingSpace() {
        assertEquals(3, reserve.store("biscuit", 3));
        assertEquals(2, reserve.store("biscuit", 4));
        assertEquals(0, reserve.store("biscuit", 1));
        assertEquals(5, reserve.take("biscuit", 100));
    }

    @Test
    void takeReturnsOnlyAvailableQuantity() {
        assertEquals(0, reserve.take("biscuit", 1));
        reserve.store("biscuit", 4);

        assertEquals(3, reserve.take("biscuit", 3));
        assertEquals(1, reserve.take("biscuit", 3));
        assertEquals(0, reserve.take("biscuit", 1));
    }

    @Test
    void limitAppliesSeparatelyToEachFood() {
        reserve.store("biscuit", 5);

        assertEquals(5, reserve.store("guimauve", 5));
    }

    @Test
    void negativeMaximumIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Reserve("R", 10, -1));
    }
}
