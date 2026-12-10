package character;

import building.Building;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import interfaces.Noise;
import food.Food;

public abstract class Character implements Noise {
    protected final String name;
    protected final Gender gender;
    protected int age;
    protected int hunger;
    protected boolean resting;
    protected int christmasMagic;

    public Character(String name, Gender gender, int age) {
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.hunger = 0;
        this.resting = true;
        this.christmasMagic = 0;
    }

    public Character(String name, Gender gender, int age, Building currentBuilding) {
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.hunger = 0;
        this.resting = true;
        this.christmasMagic = 0;
    }

    public void makeNoise(String noise) {
        System.out.println(noise);
    }

    public void eat(Food food) {
        this.hunger = Math.max(0, this.hunger - food.getNutritionalValue());
    }

    public void restOrActivate() {
        this.resting = !resting;
    }

    public void updateMagic(int amount) {
        this.christmasMagic += amount;
    }

    public void birthday() {
        this.age = this.age + 1;
    }

    public String getName() {
        return name;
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

    public String toString() {
        return "Name: " + this.name + ", "
                + "Gender: " + this.gender + ", "
                + "Age: " + this.age + ", "
                + "Hunger: " + this.hunger + ", "
                + "Resting: " + this.resting + ", "
                + "ChristmasMagic: " + this.christmasMagic;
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
