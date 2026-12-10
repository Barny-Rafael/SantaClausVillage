package enumeration;

public enum Prank {
    MAGIC_MILK("lait magique"),
    SOCK_SOUP("soupe au bas"),
    ROLLED_TOILET_PAPER("papier toilette roulé"),
    WIGGLY_EYES("yeux remuants"),
    ZIPLINE("tyrolienne");

    private final String description;

    Prank(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
