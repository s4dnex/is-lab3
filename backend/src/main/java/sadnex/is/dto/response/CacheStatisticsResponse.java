package sadnex.is.dto.response;

import java.time.Instant;
import java.util.List;

public record CacheStatisticsResponse(
        boolean loggingEnabled,
        RegionStatistics total,
        List<RegionStatistics> regions,
        List<LogEntry> log
) {
    public record RegionStatistics(
            String name,
            long hits,
            long misses,
            long puts,
            Long entries
    ) {
        public double hitRatio() {
            long reads = hits + misses;
            return reads == 0 ? 0 : (double) hits / reads;
        }
    }

    public record LogEntry(
            long id,
            Instant at,
            String request,
            String handler,
            long hits,
            long misses,
            long puts
    ) {
    }
}
