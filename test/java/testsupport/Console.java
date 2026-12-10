package testsupport;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Outils de test : capture de la sortie standard et simulation de l'entrée standard. */
public final class Console {
    /** Action pouvant lever une exception contrôlée. */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    private Console() {
    }

    /** Exécute l'action et renvoie tout ce qu'elle a écrit sur System.out. */
    public static String capture(Action action) throws Exception {
        PrintStream previous = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(previous);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Exécute l'action avec {@code input} comme entrée standard, puis restaure System.in. */
    public static String captureWithInput(String input, Action action) throws Exception {
        InputStream previous = System.in;
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        try {
            return capture(action);
        } finally {
            System.setIn(previous);
        }
    }

    /** Nombre d'occurrences de {@code needle} dans {@code text}. */
    public static int count(String text, String needle) {
        int count = 0;
        int index = text.indexOf(needle);
        while (index >= 0) {
            count++;
            index = text.indexOf(needle, index + needle.length());
        }
        return count;
    }
}
