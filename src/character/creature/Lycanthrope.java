package character.creature;

import communication.Howl;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.HowlType;
import enumeration.Rank;
import interfaces.SupernaturalBeing;
import pack.Pack;

import java.math.BigInteger;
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
    private static final List<Rank> RANK_LIST = List.of(Rank.values());
    private static final Random RAND = new Random();

    public Lycanthrope(String name, Gender gender, int age, boolean deaf) {
        this(name, gender, age, null, deaf);
    }

    public Lycanthrope(String name, Gender gender, int age, Pack pack, boolean deaf) {
        super(name, gender, age);
        this.impetuosity = RAND.nextInt(1,101);
        this.rank = null;
        this.domination = 0;
        if (age < 18) {
            this.ageCategory = AgeCategory.YOUNG;
            this.strength = RAND.nextInt(34);
        } else if (age > 59) {
            this.ageCategory = AgeCategory.OLD;
            this.strength = RAND.nextInt(34, 67);
        } else {
            this.ageCategory = AgeCategory.ADULT;
            this.strength = RAND.nextInt(67, 100);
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

    public Howl howl(HowlType howlType, boolean isResponse) {
        Howl howl = new Howl(this, howlType, isResponse);
        System.out.println(howl.toString());
        return howl;
    }

    public void hearHowl(Howl howl) {
        if (this.isDeaf() || this.isHuman()) {
            return;
        }
        if (howl.getType() == HowlType.PACK_BELONGING && !howl.isResponse()) {
            if (this.pack == howl.getTransmitter().getPack()) {
                this.howl(HowlType.PACK_BELONGING, true);
            } else if (RAND.nextBoolean()) {
                this.howl(HowlType.PACK_BELONGING, true);
            }
        }
    }

    public void separatedFromPack() {
        if (this.pack != null) {
            this.pack.removeLycanthrope(this);
        }
        this.pack = null;
        this.rank = null;
    }

    public boolean transformIntoHuman() {
        this.human = true;
        BigInteger a = BigInteger.valueOf(RAND.nextInt());
        BigInteger b = BigInteger.valueOf(this.level);
        if (a.gcd(b).equals(BigInteger.ONE)) {
            this.separatedFromPack();
            return true; // true = la mort du lycanthrope. Voir paragraphe 4 du TD4
        }
        return false;
    }

    public void returnToLycanthropeForm() {
        this.human = false;
    }

    public void attemptDomination(Lycanthrope target) {
        if (target == this || target.isHuman() || this.human
                || this.pack == null || this.pack != target.getPack() || this.pack.getAlphaCouple() == null) {
            return;
        }
        if (this.pack == null || target.getPack() == null || target.getPack() != this.pack) {
            return;
        }
        // La femelle alpha ne peut pas être défiée directement ainsi
        if (pack.getAlphaCouple().getFemale() == target) {
            return;
        }

        int perceivedStrength = target.getStrength() - this.impetuosity;
        if (this.strength >= perceivedStrength) {
            this.howl(HowlType.DOMINATION, false);
            if (this.level > target.getLevel() || target.getRank() == Rank.OMEGA) {
                target.howl(HowlType.SUBMISSION, true);
                this.domination += 1;
                target.domination -= 1;
                int thisRankIndex = RANK_LIST.indexOf(this.getRank());
                int targetRankIndex = RANK_LIST.indexOf(target.getRank());
                if (thisRankIndex > targetRankIndex) {
                    Rank tempRank = this.rank;
                    this.rank = target.getRank();
                    target.setRank(tempRank);
                }
                if (pack.getAlphaCouple().getMale() == target && this.getGender() == Gender.MALE) {
                    this.pack.getAlphaCouple().getFemale().setRank(null);
                    this.pack.newPackHierarchy();
                    this.pack.formAlphaCouple(this);
                    if (RAND.nextDouble() < 0.3) {
                        target.separatedFromPack();
                    }
                }
            } else {
                target.howl(HowlType.AGGRESSION, true);
                this.domination -= 1;
                if (pack.getAlphaCouple().getMale() == target) {
                    if (RAND.nextDouble() < 0.3) {
                        this.separatedFromPack();
                    }
                }
            }
            this.calculateLevel();
            target.calculateLevel();
        }
    }

    public void becomesDeaf() {
        if (!this.isDeaf()) {
            this.deaf = true;
        }
    }

    /** Valeur du rang dans le niveau : α vaut le plus, ω vaut 1, un solitaire (sans rang) vaut 0. */
    private int rankValue() {
        if (rank == null) {
            return 0;
        }
        return RANK_LIST.size() - RANK_LIST.indexOf(rank);
    }

    public void calculateLevel() {
        int rankBonus = rank == null ? 0 : RANK_LIST.size() - RANK_LIST.indexOf(rank);
        if (this.ageCategory == AgeCategory.YOUNG) {
            this.level = this.strength + this.domination + rankBonus;
        } else if (this.ageCategory == AgeCategory.OLD) {
            this.level = 2 * (this.strength + this.domination + rankBonus);
        } else {
            this.level = 3 * (this.strength + this.domination + rankBonus);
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

    @Override
    public String toString() {
        return "Lycanthrope{" +
                "human=" + human +
                ", impetuosity=" + impetuosity +
                ", packMembers=" + (pack == null ? 0 : pack.getLycanthropes().size()) +
                ", deaf=" + deaf +
                ", level=" + level +
                ", name='" + name +
                ", gender=" + gender +
                ", age=" + age +
                ", hunger=" + hunger +
                ", resting=" + resting +
                ", christmasMagic=" + christmasMagic +
                ", rank=" + rank +
                ", domination=" + domination +
                ", strength=" + strength +
                ", ageCategory=" + ageCategory +
                '}';
    }
}
