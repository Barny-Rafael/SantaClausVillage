package character.creature;

import communication.Howl;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.Rank;
import interfaces.SupernaturalBeing;
import pack.Pack;

public final class Lycanthrope extends Creature implements SupernaturalBeing {
    private AgeCategory ageCategory;
    private int strength;
    private int domination;
    private Rank rank;
    private int level;
    private int impetuosity;
    private Pack pack;
    private boolean deaf;
    private boolean human;

    public Lycanthrope(String nom, Gender gender, int age, int strength, Rank rank, int level, int impetuosity, boolean deaf) {
        super(nom, gender, age);
        if (age < 18) {
            this.ageCategory = AgeCategory.YOUNG;
        } else if (age > 59) {
            this.ageCategory = AgeCategory.OLD;
        } else {
            this.ageCategory = AgeCategory.ADULT;
        }
        this.strength = strength;
        this.domination = 50;
        this.rank = rank;
        this.level = level;
        this.impetuosity = impetuosity;
        this.pack = null;
        this.deaf = deaf;
        this.human = false;
    }

    public Lycanthrope(String nom, Gender gender, int age, int strength, Rank rank, int level, int impetuosity, Pack pack, boolean deaf) {
        super(nom, gender, age);
        if (age < 18) {
            this.ageCategory = AgeCategory.YOUNG;
        } else if (age > 59) {
            this.ageCategory = AgeCategory.OLD;
        } else {
            this.ageCategory = AgeCategory.ADULT;
        }
        this.strength = strength;
        this.domination = 50;
        this.rank = rank;
        this.level = level;
        this.impetuosity = impetuosity;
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
        } /*else if (this.currentBuilding != howl.place) {
            System.out.println("The lycanthrope is too far away.");
            return;
        }*/
        // TODO : entendre le hurlement
    }

    public void separatedFromPack() {
        if (this.pack == null) {
            System.out.println("The lycanthrope is not part of a pack.");
            return;
        }
        this.pack = null;
    }

    public void turnIntoHuman() {
        this.human = !human;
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
        return "Name: " + this.nom + ", "
                + "Gender: " + this.gender + ", "
                + "Age: " + this.age + ", "
                + "Age Category: " + this.ageCategory + ", "
                + "Strength: " + this.strength + ", "
                + "Domination: " + this.domination  + ", "
                + "Rank: " + this.rank + ", "
                + "Level: " + this.level + ", "
                + "Impetuosity: " + this.impetuosity + ", "
                + "Pack: " + this.pack;
    }
}
