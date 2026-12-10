package enumeration;

public enum HowlType {
    PACK_BELONGING("Belonging to a pack"),
    DOMINATION("Domination"),
    SUBMISSION("Submission"),
    AGGRESSION("Aggressivity");

    private final String description;

    HowlType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}