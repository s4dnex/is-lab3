package sadnex.is.cache;

import org.springframework.stereotype.Component;
import sadnex.is.dto.response.CacheStatisticsResponse.LogEntry;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

@Component
public class CacheStatisticsLog {
    private static final int CAPACITY = 50;
    private final Deque<LogEntry> entries = new ArrayDeque<>(CAPACITY);
    private long lastId;

    public synchronized void add(String request, String handler, long hits, long misses, long puts) {
        if (entries.size() == CAPACITY) {
            entries.removeLast();
        }
        entries.addFirst(new LogEntry(++lastId, Instant.now(), request, handler, hits, misses, puts));
    }

    public synchronized List<LogEntry> getEntries() {
        return List.copyOf(entries);
    }

    public synchronized void clear() {
        entries.clear();
    }
}
