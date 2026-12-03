package building;

import character.Character;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/** Tour de l'horloge : unique, n'accueille personne, compte la magie de Noël et donne l'heure. */
public class ClockTower extends Building {

    public ClockTower(String name, double area) {
        super(name, area, 0);
    }

    @Override
    public boolean isUnique() {
        return true;
    }

    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of();
    }

    /**
     * Calcule le niveau total de magie de Noël du village.
     * @param villageCharacters tous les personnages du village
     * @return la somme des niveaux de magie
     */
    public int computeTotalChristmasMagic(List<Character> villageCharacters) {
        int total = 0;
        for (Character character : villageCharacters) {
            total += character.getChristmasMagic();
        }
        return total;
    }

    /** Donne l'heure actuelle au format HH:mm. */
    public String giveTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }
}