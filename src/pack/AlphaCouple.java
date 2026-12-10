package pack;

import character.creature.Lycanthrope;
import enumeration.Gender;
import enumeration.Rank;

import java.util.Random;
import java.util.Scanner;

public class AlphaCouple {
    private Lycanthrope male;
    private Lycanthrope female;

    public AlphaCouple(Lycanthrope male, Lycanthrope female) {
        this.male = male;
        this.female = female;
    }

    public void reproduce() {
        Random rand = new Random();
        int randInt =  rand.nextInt(1,8);
        Scanner scanner = new Scanner(System.in);
        for (int i = 0; i < randInt; i++) {
            System.out.print("Please enter the name of the child: ");
            String name = scanner.nextLine();
            Gender[] genderTab = Gender.values();
            int randGender = rand.nextInt(genderTab.length);
            Lycanthrope temp = new Lycanthrope(name, genderTab[randGender], 0, male.getPack(), rand.nextBoolean());
            if (temp.getPack().lycanthropesToString().contains("BETA")) {
                temp.setRank(Rank.BETA);
            }
            temp.setRank(Rank.GAMMA);
        }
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
