package character;

import building.Building;
import enumeration.CleanlinessLevel;
import enumeration.Gender;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import interfaces.Noise;
import food.Food;

public abstract class Character implements Noise {
    protected final String nom;
    protected final Gender gender;
    protected int age;
    protected int hunger;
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

    /**
     * Déplace le personnage vers le bâtiment donné.
     * welcomed() valide l'accès et la capacité avant toute modification : en cas de refus,
     * l'exception est propagée et la position reste inchangée.
     */
    public void move(Building building) throws AccessDeniedException, CapacityExceededException {
        building.welcomed(this);              // lève une exception sans rien modifier
        if (currentBuilding != null) {
            currentBuilding.withdraw(this);   // quitte l'ancien bâtiment
        }
        this.currentBuilding = building;      // met à jour la position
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
