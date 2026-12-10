package pack;

import character.creature.Lycanthrope;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.Rank;

import java.util.List;

import static java.util.Collections.swap;

public class Pack {
    private final List<Lycanthrope> lycanthropes;
    private AlphaCouple alphaCouple;
    private static final List<Rank> rankList = List.of(Rank.values());

    public Pack(List<Lycanthrope> lycanthropes) {
        this.lycanthropes = lycanthropes;
        for (Lycanthrope lycanthrope : lycanthropes) {
            lycanthrope.setPack(this);
        }
        this.newPackHierarchy();
    }

    public void newPackHierarchy() {
        int n = this.lycanthropes.size();
        for (int i = n - 1; i >= 1; i--) {
            for (int j = 0; j <= i - 1; j++) {
                if (this.lycanthropes.get(j).getStrength() < this.lycanthropes.get(j + 1).getStrength()) {
                    swap(this.lycanthropes, j, j+1);
                }
            }
        }
        if (this.alphaCouple == null) {
            this.formAlphaCouple(null);
        }
        int rankIndex = 1;
        int omegaIndex = rankList.size() - 1;
        for (Lycanthrope lycanthrope :  this.lycanthropes) {
            if (lycanthrope.getRank() != null) {
                continue;
            }
            if (rankIndex < omegaIndex) {
                lycanthrope.setRank(rankList.get(rankIndex));
                rankIndex++;
            } else {
                lycanthrope.setRank(rankList.get(omegaIndex));
            }
            lycanthrope.calculateLevel();
        }
        this.declareOmegaLycanthrope();
    }

    public void formAlphaCouple(Lycanthrope male) {
        Lycanthrope female = null;
        int i = 0;
        while ((male == null || female == null) && i < this.lycanthropes.size()) {
            Lycanthrope lycanthrope = this.lycanthropes.get(i);
            if (male == null
                    && lycanthrope.getGender() == Gender.MALE
                    && lycanthrope.getAgeCategory() == AgeCategory.ADULT) {
                male =  lycanthrope;
            }
            if (female == null
                    && lycanthrope.getGender() == Gender.FEMALE
                    && lycanthrope.getAgeCategory() == AgeCategory.ADULT) {
                female =  lycanthrope;
            }
            i++;
        }
        this.alphaCouple = new AlphaCouple(male, female);
        if (male != null) {
            male.setRank(Rank.ALPHA);
            male.calculateLevel();
        }
        if (female != null) {
            female.setRank(Rank.ALPHA);
            female.calculateLevel();
        }
    }

    public List<Lycanthrope> reproduce() {
        List<Lycanthrope> litter = this.alphaCouple.reproduce();
        for (Lycanthrope pup : litter) {
            this.lycanthropes.add(pup);
            pup.setPack(this);
            pup.setRank(Rank.GAMMA);
            pup.calculateLevel();
        }
        return litter;
    }

    public void declareOmegaLycanthrope() {
        double totalStrength = 0;
        for (Lycanthrope l : this.lycanthropes) {
            totalStrength += l.getStrength();
        }
        double averageStrength = totalStrength / this.lycanthropes.size();
        for (int i = this.lycanthropes.size() - 1; i >= 0; i--) {
            Lycanthrope lycanthrope = this.lycanthropes.get(i);
            if (lycanthrope.getAgeCategory() == AgeCategory.ADULT
                    && lycanthrope.getRank() != Rank.ALPHA
                    && lycanthrope.getStrength() < averageStrength) {
                lycanthrope.setRank(Rank.OMEGA);
                lycanthrope.calculateLevel();
            }
        }
    }

    public List<Lycanthrope> getLycanthropes() {
        return lycanthropes;
    }

    public void addLycanthrope(Lycanthrope l) {
        this.lycanthropes.add(l);
        l.setPack(this);
        l.setRank(Rank.OMEGA);
    }

    public void removeLycanthrope(Lycanthrope l) {
        this.lycanthropes.remove(l);
        l.setPack(null);
        l.setRank(null);
    }

    public AlphaCouple getAlphaCouple() {
        return alphaCouple;
    }

    public String lycanthropesToString() {
        StringBuilder result = new StringBuilder();
        for (Lycanthrope lycanthrope : lycanthropes) {
            result.append(lycanthrope.toString()).append("\n");
        }
        return result.toString();
    }

    @Override
    public String toString() {
        return "Pack{" +
                "lycanthropes=" + lycanthropes +
                ", alphaCouple=" + alphaCouple +
                '}';
    }
}
