package character;

import building.Building;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import interfaces.Noise;
import food.Food;

public abstract class Character implements Noise {
    protected final String nom;
    protected final Gender gender;
    protected int age;
    protected int hunger;
    public static final int MAX_HUNGER = 100;
    protected boolean resting;
    protected int christmasMagic;
    protected Building currentBuilding;

    public Character(String nom, Gender gender, int age) {
        this.nom = nom;
        this.gender = gender;
        this.age = age;
        this.hunger = 0;
        this.resting = true;
        this.christmasMagic = 0;
    }

    public void move(Building building) {
        try {
            currentBuilding.withdraw(this);
            this.currentBuilding = null;
            building.add(this);
            this.currentBuilding = building;
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void makeNoise(String noise) {
        System.out.println(noise);
    }

    /**
     * Se restaure : impossible pendant le repos.
     * @return vrai si le personnage a mangé
     */
    public boolean eat(Food food) {
        if (resting) {
            return false;
        }
        this.hunger = Math.max(0, this.hunger - food.getNutritionalValue());
        return true;
    }

    /** Augmente la faim, plafonnée à {@link #MAX_HUNGER}. */
    public void increaseHunger(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("L'augmentation de faim ne peut pas être négative.");
        }
        this.hunger = Math.min(MAX_HUNGER, this.hunger + amount);
    }

    public void restOrActivate() {
        this.resting = !resting;
    }

    public void updateMagic(int amount) {
        this.christmasMagic += amount;
    }

    public String getName() {
        return nom;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public int getHunger() {
        return hunger;
    }

    public boolean isResting() {
        return resting;
    }

    public int getChristmasMagic() {
        return christmasMagic;
    }

    public Building getCurrentBuilding(){
        return currentBuilding;
    }

    public CleanlinessLevel getCleanlinessLevel() {
        return currentBuilding.getCleanlinessLevel();
    }

    public void setCurrentBuilding(Building currentBuilding) {
        this.currentBuilding = currentBuilding;
    }
}
