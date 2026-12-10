package food;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoodTest {
    @Test
    void customFoodKeepsItsNameAndValue() {
        Food food = new Food("Tarte", 42);

        assertEquals("Tarte", food.getName());
        assertEquals(42, food.getNutritionalValue());
    }

    @Test
    void foodBuiltFromATypeCopiesItsLabelAndValue() {
        for (FoodType type : FoodType.values()) {
            Food food = new Food(type);

            assertEquals(type.getLabel(), food.getName());
            assertEquals(type.getNutritionalValue(), food.getNutritionalValue());
        }
    }

    @Test
    void nutritionalValueCanBeChanged() {
        Food food = new Food(FoodType.BISCUIT);
        food.setNutritionalValue(3);

        assertEquals(3, food.getNutritionalValue());
        assertEquals(20, FoodType.BISCUIT.getNutritionalValue(), "le type ne doit pas être modifié");
    }

    @Test
    void foodTypesHaveLabelAndPositiveValue() {
        assertEquals(6, FoodType.values().length);
        for (FoodType type : FoodType.values()) {
            assertFalse(type.getLabel().isBlank(), type.name());
            assertTrue(type.getNutritionalValue() > 0, type.name());
        }
        assertEquals("Chocolat chaud", FoodType.HOT_CHOCOLATE.getLabel());
        assertEquals(35, FoodType.OATMEAL.getNutritionalValue());
    }
}
