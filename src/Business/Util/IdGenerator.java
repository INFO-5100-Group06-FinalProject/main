package Business.Util;

import java.util.HashMap;

/**
 * Hands out readable unique IDs such as "ENT-001" or "REQ-014".
 * One counter per prefix, so each kind of object has its own sequence.
 */
public class IdGenerator {

    private static final HashMap<String, Integer> counters = new HashMap<>();

    private IdGenerator() { }

    public static synchronized String next(String prefix) {
        int n = counters.merge(prefix, 1, Integer::sum);
        return String.format("%s-%03d", prefix, n);
    }
}
