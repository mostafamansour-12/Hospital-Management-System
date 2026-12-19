package util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Mostafa
 */
public class ActivityLog {
    private final List<String> entries = new ArrayList<>();

    public synchronized void log(String message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        entries.add(time + "  " + message);
    }

    public synchronized List<String> recent(int count) {
        List<String> result = new ArrayList<>();
        for (int i = entries.size() - 1; i >= 0 && result.size() < count; i--) {
            result.add(entries.get(i));
        }
        return result;
    }
}
