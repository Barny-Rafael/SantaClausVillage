package pack;

import character.creature.Lycanthrope;
import enumeration.Rank;

import java.util.List;

public class Pack {
    private List<Lycanthrope> lycanthropes;
    private AlphaCouple alphaCouple;

    public Pack(List<Lycanthrope> lycanthropes, AlphaCouple alphaCouple) {
        this.lycanthropes = lycanthropes;
        this.alphaCouple = alphaCouple;
        newPackHierarchy();
    }

    public void newPackHierarchy() {
        // TODO: algo de tri pour donner le rang en fonction de leur level
    }

    public void formAlphaCouple() {
    }

    public void reproduce() {
        this.alphaCouple.reproduce();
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

    public void setAlphaCouple(AlphaCouple alphaCouple) {
        this.alphaCouple = alphaCouple;
    }

    public String lycanthropesToString() {
        StringBuilder result = new StringBuilder();
        for (Lycanthrope l : lycanthropes) {
            result.append(l.toString()).append("\n");
        }
        return result.toString();
    }

    public String toString(){
        return "Alpha Couple: " + alphaCouple.toString() + " List of the pack’s lycanthropes: " + lycanthropes.toString() + ".";
    }
}
