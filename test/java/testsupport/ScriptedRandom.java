package testsupport;

import java.util.Random;

/**
 * Générateur « truqué » : renvoie toujours les valeurs fixées par le test,
 * ce qui rend déterministes les événements aléatoires de RandomEvents.
 */
public class ScriptedRandom extends Random {
    /** Valeur renvoyée par nextDouble() (0.0 : tous les événements se produisent ; 0.99 : aucun). */
    public double nextDouble;
    /** Valeur renvoyée par nextInt(bound), ramenée à bound - 1 si elle est trop grande. */
    public int nextInt;
    public boolean nextBoolean;

    public ScriptedRandom(double nextDouble, int nextInt) {
        this.nextDouble = nextDouble;
        this.nextInt = nextInt;
    }

    /** Tous les événements aléatoires se produisent. */
    public static ScriptedRandom always() {
        return new ScriptedRandom(0.0, 0);
    }

    /** Aucun événement aléatoire ne se produit. */
    public static ScriptedRandom never() {
        return new ScriptedRandom(0.99, 0);
    }

    @Override
    public double nextDouble() {
        return nextDouble;
    }

    @Override
    public int nextInt(int bound) {
        return Math.min(nextInt, bound - 1);
    }

    @Override
    public boolean nextBoolean() {
        return nextBoolean;
    }
}
