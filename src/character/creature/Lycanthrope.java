package character.creature;

import communication.Howl;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.Rank;
import interfaces.SupernaturalBeing;
import pack.Pack;

import java.util.List;
import java.util.Random;

public final class Lycanthrope extends Creature implements SupernaturalBeing {
    private AgeCategory ageCategory;
    private int strength;
    private int domination;
    private Rank rank;
    private int level;
    private final int impetuosity;
    private Pack pack;
    private boolean deaf;
    private boolean human;
    private static final List<Rank> rankList = List.of(Rank.values());

    public Lycanthrope(String name, Gender gender, int age, Rank rank, boolean deaf) {
        this(name, gender, age, rank, null, deaf);
    }

    public Lycanthrope(String name, Gender gender, int age, Rank rank, Pack pack, boolean deaf) {
        super(name, gender, age);
        Random rand = new Random();
        this.impetuosity = rand.nextInt(1,101);
        this.rank = rank;
        this.domination = rankList.indexOf(rank);
        if (age < 18) {
            this.ageCategory = AgeCategory.YOUNG;
            this.strength = rand.nextInt(34);
        } else if (age > 59) {
            this.ageCategory = AgeCategory.OLD;
            this.strength = rand.nextInt(34, 67);
        } else {
            this.ageCategory = AgeCategory.ADULT;
            this.strength = rand.nextInt(67, 100);
        }
        calculateLevel();
        this.pack = pack;
        this.deaf = deaf;
        this.human = false;
    }

    @Override
    public void behaveAsSupernaturalBeing() {
        updateMagic(10);
    }

    public void howl(Howl howl) {
        // TODO : faire un hurlement
    }

    public void hearHowl(Howl howl) {
        if (this.isDeaf()) {
            System.out.println("The lycanthrope is deaf.");
            return;
        }
        // TODO : entendre le hurlement
    }

    public void separatedFromPack() {
        if (this.pack == null) {
            System.out.println("The lycanthrope is not part of a pack.");
            return;
        }
        this.pack = null;
    }

    public void transformIntoHuman() {
        if (!this.isHuman()) {
            this.human = !human;
        }
    }

    public void becomesDeaf() {
        if (!this.isDeaf()) {
            this.deaf = !deaf;
        }
    }

    public void calculateLevel() {
        if (this.ageCategory == AgeCategory.YOUNG) {
            this.level = this.strength + this.domination + rankList.indexOf(rank);
        } else if (this.ageCategory == AgeCategory.OLD) {
            this.level = 2 * (this.strength + this.domination + rankList.indexOf(rank));
        } else {
            this.level = 3 * (this.strength + this.domination + rankList.indexOf(rank));
        }
    }

    public void setRank(Rank rank) {
        this.rank = rank;
    }

    public void setPack(Pack pack) {
        this.pack = pack;
    }

    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    public int getStrength() {
        return strength;
    }

    public int getDomination() {
        return domination;
    }

    public Rank getRank() {
        return rank;
    }

    public int getLevel() {
        return level;
    }

    public int getImpetuosity() {
        return impetuosity;
    }

    public Pack getPack() {
        return pack;
    }

    public boolean isDeaf() {
        return deaf;
    }

    public boolean isHuman() {
        return human;
    }

    public String toString() {
        return super.toString()
                + "Age Category: " + this.ageCategory + ", "
                + "Strength: " + this.strength + ", "
                + "Domination: " + this.domination  + ", "
                + "Rank: " + this.rank + ", "
                + "Level: " + this.level + ", "
                + "Impetuosity: " + this.impetuosity + ", "
                + "Pack: " + this.pack;
    }
}
