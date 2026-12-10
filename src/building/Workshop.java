package building;

import character.Character;
import character.humanoid.ChristmasFairy;
import character.humanoid.Elf;
import interfaces.Work;
import java.util.Set;

/** Atelier de fabrication : lieu de travail des lutins et des fées de Noël. */
public class Workshop extends Building {

    public Workshop(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    /** Seuls les lutins et les fées entrent (les créatures sont donc exclues). */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(Elf.class, ChristmasFairy.class);
    }

    /** Le personnage travaille automatiquement. */
    @Override
    public boolean isWorkplace() {
        return true;
    }

    /** Le personnage travaille automatiquement. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof Work) {
            ((Work) character).work();
        }
        System.out.println(character.getName() + " fabrique des jouets.");
    }
}