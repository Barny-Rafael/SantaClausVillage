package building;

import character.Character;
import character.humanoid.PostalElf;
import interfaces.Work;
import java.util.Set;

/** Bureau de poste : lieu de travail des elfes postiers. */
public class PostOffice extends Building {

    public PostOffice(String name, double area, int capacity) {
        super(name, area, capacity);
    }

    /** Seuls les elfes postiers entrent (créatures exclues). */
    @Override
    public boolean isWorkplace() {
        return true;
    }

    @Override
    protected Set<Class<? extends Character>> allowedTypes() {
        return Set.of(PostalElf.class);
    }


    /** L'elfe postier trie le courrier, ce qui augmente sa magie de Noël. */
    @Override
    protected void activity(Character character) {
        activate(character);
        if (character instanceof Work) {
            ((Work) character).work();
        }
        System.out.println(character.getName() + " trie le courrier.");
    }
}