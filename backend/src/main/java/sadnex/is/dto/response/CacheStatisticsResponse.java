package sadnex.is.dto.response;

import java.util.List;

public record CacheStatisticsResponse(
        boolean loggingEnabled,
        RegionStatistics total,
        List<RegionStatistics> regions
) {
    /**
     * @param entries number of cached entries, {@code null} if unknown
     */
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
}
