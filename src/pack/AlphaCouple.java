package pack;

import character.creature.Lycanthrope;
import enumeration.Gender;
import enumeration.Rank;

import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public class AlphaCouple {
    private Lycanthrope male;
    private Lycanthrope female;

    public AlphaCouple(Lycanthrope male, Lycanthrope female) {
        this.male = male;
        this.female = female;
    }

    public List<Lycanthrope> reproduce() {
        Random rand = new Random();
        List<Lycanthrope> litter = new ArrayList<>();
        int size = rand.nextInt(1, 8);
        for (int i = 1; i <= size; i++) {
            Gender gender = rand.nextBoolean() ? Gender.MALE : Gender.FEMALE;
            litter.add(new Lycanthrope("Louveteau " + i, gender, 0, rand.nextBoolean()));
        }
        return litter;
    }

    public Lycanthrope getMale() {
        return male;
    }

    public Lycanthrope getFemale() {
        return female;
    }

    public String pack;

    @Override
    public String toString() {
        return "AlphaCouple{" +
                "male=" + male +
                ", female=" + female +
                '}';
    }
}
