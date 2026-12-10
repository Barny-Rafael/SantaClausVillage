package food;

public enum FoodType {
    BISCUIT("Biscuit", 20),
    HOT_CHOCOLATE("Chocolat chaud", 25),
    MARSHMALLOW("Guimauve", 10),
    OATMEAL("Gruau d'avoine", 35),
    CANDY_CANE("Sucre d'orge", 8),
    CANDY("Bonbon", 5);

    private final String label;
    private final int nutritionalValue;

    FoodType(String label, int nutritionalValue) {
        this.label = label;
        this.nutritionalValue = nutritionalValue;
    }

    public String getLabel() {
        return label;
    }

    public int getNutritionalValue() {
        return nutritionalValue;
    }
}
