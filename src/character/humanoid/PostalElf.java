package character.humanoid;

import enumeration.Gender;
import interfaces.Work;

public final class PostalElf extends Humanoid implements Work {
    public PostalElf(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public void work() {
        updateMagic(10);
    }
}
