package pack;

import building.Building;
import character.Character;
import character.creature.Lycanthrope;
import communication.Howl;
import core.GameClock;
import enumeration.AgeCategory;
import enumeration.Gender;
import enumeration.HowlType;
import enumeration.Rank;
import exception.AccessDeniedException;
import exception.CapacityExceededException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** La colonie : toutes les meutes, et l'évolution des lycanthropes à chaque tour (TD4). */
public class Colony {
    private static final Random RAND = new Random();
    private static final double DOMINATION_ATTEMPT_CHANCE = 0.4;
    private static final double OMEGA_DISPERSAL_CHANCE = 0.02;
    private static final double AGING_CHANCE = 0.1;
    private static final double HOWL_CHANCE = 0.3;
    private static final double TRANSFORMATION_CHANCE = 0.01;

    private final List<Pack> packs;

    public Colony(List<Pack> packs) {
        this.packs = new ArrayList<>(packs);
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

    /** Un tour de la colonie, appelé par Village à chaque tour. */
    public void nextTurn(List<Lycanthrope> lycanthropes, GameClock clock) {
        returnToLycanthropeForm(lycanthropes);
        createNewPacks(lycanthropes);
        if (clock.isMatingSeasonStarting()) {
            reproduce();
        }
        evolveHierarchies();
        ageSomeLycanthropes(lycanthropes);
        randomHowls(lycanthropes);
        transformSomeIntoHumans(lycanthropes);
        removeEmptyPacks();
    }

    /** Ceux qui s'étaient transformés redeviennent lycanthropes. */
    private void returnToLycanthropeForm(List<Lycanthrope> lycanthropes) {
        for (Lycanthrope l : lycanthropes) {
            if (l.isHuman()) {
                l.returnToLycanthropeForm();
            }
        }
    }

    /** Mâle + femelle adultes solitaires dans un lieu sans meute : une nouvelle meute est fondée. */
    private void createNewPacks(List<Lycanthrope> lycanthropes) {
        Map<Building, List<Lycanthrope>> solitariesByPlace = new LinkedHashMap<>();
        for (Lycanthrope l : lycanthropes) {
            if (l.getPack() == null && !l.isHuman() && l.getCurrentBuilding() != null) {
                solitariesByPlace.computeIfAbsent(l.getCurrentBuilding(), b -> new ArrayList<>()).add(l);
            }
        }
        for (Map.Entry<Building, List<Lycanthrope>> entry : solitariesByPlace.entrySet()) {
            Building place = entry.getKey();
            List<Lycanthrope> solitaries = entry.getValue();
            if (!hasPack(place) && hasAdult(solitaries, Gender.MALE) && hasAdult(solitaries, Gender.FEMALE)) {
                Pack pack = new Pack(solitaries);
                addPack(pack);
                System.out.println("Une nouvelle meute est fondée dans " + place.getName() + ".");
            }
        }
    }

    /** Début de la saison des amours : chaque couple α a une portée, qui rejoint le lieu de la meute. */
    private void reproduce() {
        for (Pack pack : packs) {
            if (pack.getAlphaCouple() == null) {
                continue;
            }
            Building den = pack.getAlphaCouple().getFemale().getCurrentBuilding();
            List<Lycanthrope> litter = pack.reproduce();
            System.out.println("Une portée de " + litter.size() + " louveteau(x) est née.");
            for (Lycanthrope pup : litter) {
                if (den == null) {
                    pack.removeLycanthrope(pup);
                    continue;
                }
                try {
                    den.welcomed(pup);
                    pup.setCurrentBuilding(den);
                } catch (AccessDeniedException | CapacityExceededException e) {
                    pack.removeLycanthrope(pup);
                    System.out.println(pup.getName() + " n'a pas survécu : plus de place dans " + den.getName() + ".");
                }
            }
        }
    }

    /** Dominations aléatoires, nouveaux ω, et certains ω quittent la meute. */
    private void evolveHierarchies() {
        for (Pack pack : new ArrayList<>(packs)) {
            List<Lycanthrope> members = pack.getLycanthropes();
            if (members.size() >= 2 && RAND.nextDouble() < DOMINATION_ATTEMPT_CHANCE) {
                Lycanthrope attacker = members.get(RAND.nextInt(members.size()));
                Lycanthrope target = members.get(RAND.nextInt(members.size()));
                attacker.attemptDomination(target);
            }
            pack.declareOmegaLycanthrope();
            for (Lycanthrope l : new ArrayList<>(pack.getLycanthropes())) {
                if (l.getRank() == Rank.OMEGA && RAND.nextDouble() < OMEGA_DISPERSAL_CHANCE) {
                    l.separatedFromPack();
                    System.out.println(l.getName() + " (ω) quitte la meute et devient solitaire.");
                }
            }
        }
    }

    /** Fait vieillir certains lycanthropes. */
    private void ageSomeLycanthropes(List<Lycanthrope> lycanthropes) {
        for (Lycanthrope l : lycanthropes) {
            if (RAND.nextDouble() < AGING_CHANCE) {
                l.birthday();
            }
        }
    }

    /** Un membre affirme son appartenance, les autres l'entendent ; parfois agressivité envers un ω. */
    private void randomHowls(List<Lycanthrope> lycanthropes) {
        for (Pack pack : packs) {
            List<Lycanthrope> members = pack.getLycanthropes();
            if (members.isEmpty() || RAND.nextDouble() >= HOWL_CHANCE) {
                continue;
            }
            Lycanthrope howler = members.get(RAND.nextInt(members.size()));
            if (howler.isHuman()) {
                continue;
            }
            Howl howl = howler.howl(HowlType.PACK_BELONGING, false);
            for (Lycanthrope listener : lycanthropes) {
                if (listener != howler) {
                    listener.hearHowl(howl);
                }
            }
            for (Lycanthrope other : members) {
                if (other.getRank() == Rank.OMEGA && other != howler && RAND.nextBoolean()) {
                    howler.howl(HowlType.AGGRESSION, false);
                    break;
                }
            }
        }
    }

    /** Quelques lycanthropes deviennent humains ; certains quittent le village pour toujours. */
    private void transformSomeIntoHumans(List<Lycanthrope> lycanthropes) {
        for (Lycanthrope l : lycanthropes) {
            if (l.isHuman() || RAND.nextDouble() >= TRANSFORMATION_CHANCE) {
                continue;
            }
            System.out.println(l.getName() + " se transforme en humain.");
            if (l.transformIntoHuman()) {
                Building place = l.getCurrentBuilding();
                if (place != null) {
                    place.withdraw(l);
                    l.setCurrentBuilding(null);
                }
                System.out.println(l.getName() + " quitte la colonie pour toujours.");
            }
        }
    }

    /** Une meute de moins de 2 lycanthropes n'existe plus : le dernier redevient solitaire. */
    private void removeEmptyPacks() {
        for (Pack pack : new ArrayList<>(packs)) {
            if (pack.getLycanthropes().size() < 2) {
                for (Lycanthrope l : new ArrayList<>(pack.getLycanthropes())) {
                    l.separatedFromPack();
                }
                removePack(pack);
            }
        }
    }

    private boolean hasPack(Building place) {
        for (Character c : place.getPresentCharacters()) {
            if (c instanceof Lycanthrope l && l.getPack() != null) {
                return true;
            }
        }
        return false;
    }

    private boolean hasAdult(List<Lycanthrope> lycanthropes, Gender gender) {
        for (Lycanthrope l : lycanthropes) {
            if (l.getGender() == gender && l.getAgeCategory() == AgeCategory.ADULT) {
                return true;
            }
        }
        return false;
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
        return "Colonie de " + packs.size() + " meute(s)";
    }
}
