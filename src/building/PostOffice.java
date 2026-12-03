package building;

import character.Character;
import character.humanoid.PostalElf;
import java.util.Set;

/** Bureau de poste : lieu de travail des elfes postiers. */
public class PostOffice extends Building {

    public PostOffice(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    /** Seuls les elfes postiers entrent (créatures exclues). */
    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(PostalElf.class);
    }


    @Override
    protected void activity(Character character) {
        activate(character);
        System.out.println(character.getName() + " trie le courrier.");
    }
}