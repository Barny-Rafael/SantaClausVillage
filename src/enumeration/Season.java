package enumeration;

/** Les saisons de l'année. */
public enum Season {
    WINTER("Hiver"),
    SPRING("Printemps"),
    SUMMER("Été"),
    AUTUMN("Automne");

    private final String label;

    Season(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}