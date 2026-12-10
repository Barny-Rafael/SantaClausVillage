package pack;

import character.creature.Lycanthrope;

import java.util.List;

public class Colony {
    private final List<Pack> packs;

    public Colony(List<Pack> packs) {
        this.packs = packs;
    }

    public List<Pack> getPacks() {
        return packs;
    }

    public void addPack(Pack pack) {
        this.packs.add(pack);
    }

    public void removePack(Pack pack) {
        this.packs.remove(pack);
    }

    public String lycanthropesToString() {
        StringBuilder result = new StringBuilder();
        for (Pack pack : packs) {
            for (Lycanthrope lycanthrope : pack.getLycanthropes()) {
                result.append(lycanthrope.toString()).append("\n");
            }
        }
        return result.toString();
    }

    @Override
    public String toString() {
        return "Colony{" +
                "packs=" + packs +
                '}';
    }
}
