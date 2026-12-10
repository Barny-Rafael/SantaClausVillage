package communication;

import character.creature.Lycanthrope;
import enumeration.HowlType;

public class Howl {
    private final Lycanthrope transmitter;
    private final HowlType type;
    private final boolean isResponse;

    public Howl(Lycanthrope transmitter, HowlType type, boolean isResponse) {
        this.transmitter = transmitter;
        this.type = type;
        this.isResponse = isResponse;
    }

    public Lycanthrope getTransmitter() {
        return transmitter;
    }

    public HowlType getType() {
        return type;
    }

    public boolean isResponse() {
        return isResponse;
    }

    @Override
    public String toString() {
        return "Howl{" +
                "transmitter=" + transmitter +
                ", type=" + type +
                ", isResponse=" + isResponse +
                '}';
    }
}
