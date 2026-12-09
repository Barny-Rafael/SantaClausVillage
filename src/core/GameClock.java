package core;

import enumeration.Season;

/**
 * Horloge de la simulation (singleton) : 1 tour = 1 jour.
 * Sert à savoir la date, la saison et si c'est la saison des amours des lycanthropes.
 */
public final class GameClock {
    public static final int DAYS_PER_MONTH = 10;
    public static final int MONTHS_PER_YEAR = 12;
    /**
     * Saison des amours des loups : de janvier à mars.
     */
    private static final int MATING_SEASON_FIRST_MONTH = 1;
    private static final int MATING_SEASON_LAST_MONTH = 3;
    private static final String[] MONTH_NAMES = {
            "janvier", "février", "mars", "avril", "mai", "juin",
            "juillet", "août", "septembre", "octobre", "novembre", "décembre"
    };

    private static GameClock instance;

    private int day = 1;
    private int month = 12;   // la partie commence en décembre
    private int year = 1;

    private GameClock() {
    }

    public static GameClock getInstance() {
        if (instance == null) {
            instance = new GameClock();
        }
        return instance;
    }

    /**
     * Fait avancer le temps d'un jour (appelé une fois par tour).
     */
    public void advance() {
        day++;
        if (day > DAYS_PER_MONTH) {
            day = 1;
            month++;
            if (month > MONTHS_PER_YEAR) {
                month = 1;
                year++;
            }
        }
    }

    public Season getSeason() {
        return switch (month) {
            case 12, 1, 2 -> Season.WINTER;
            case 3, 4, 5 -> Season.SPRING;
            case 6, 7, 8 -> Season.SUMMER;
            default -> Season.AUTUMN;
        };
    }

    /**
     * Vrai pendant toute la saison des amours.
     */
    public boolean isMatingSeason() {
        return month >= MATING_SEASON_FIRST_MONTH && month <= MATING_SEASON_LAST_MONTH;
    }

    /**
     * Vrai uniquement le premier jour de la saison des amours (pour lancer UNE reproduction par an).
     */
    public boolean isMatingSeasonStarting() {
        return month == MATING_SEASON_FIRST_MONTH && day == 1;
    }

    public int getDay() {
        return day;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return day + " " + MONTH_NAMES[month - 1] + ", an " + year + " (" + getSeason() + ")";
    }
}