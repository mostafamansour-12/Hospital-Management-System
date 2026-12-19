package util;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Mostafa
 */
public class IdGenerator {
    private final Map<String, Integer> counters = new HashMap<>();

    public synchronized String next(String prefix) {
        int number = nextNumber(prefix);
        return prefix + "-" + number;
    }

    public synchronized String next(String prefix, int digits) {
        int number = nextNumber(prefix);
        return prefix + "-" + String.format("%0" + digits + "d", number);
    }
    
        private int nextNumber(String prefix) {
            int number = counters.getOrDefault(prefix, 0) + 1;
            counters.put(prefix, number);
            return number;
        }

    public synchronized void setStart(String prefix, int number) {
        int current = counters.getOrDefault(prefix, 0);
        if (number > current) {
            counters.put(prefix, number);
        }
    }

    public synchronized void updateFrom(String existingId) {
        if (existingId == null) {
            return;
        }
        int dash = existingId.lastIndexOf('-');
        if (dash <= 0 || dash == existingId.length() - 1) {
            return;
        }
        String prefix = existingId.substring(0, dash);
        try {
            int number = Integer.parseInt(existingId.substring(dash + 1));
            setStart(prefix, number);
        } catch (NumberFormatException e) {
            
        }
    }
}