package sadnex.is.cache;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.CacheRegionStatistics;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import sadnex.is.dto.response.CacheStatisticsResponse;
import sadnex.is.dto.response.CacheStatisticsResponse.RegionStatistics;

import java.util.Arrays;
import java.util.List;

@Component
public class L2CacheStatistics {
    private final Statistics statistics;
    private final CacheStatisticsLog log;

    public L2CacheStatistics(EntityManagerFactory entityManagerFactory, CacheStatisticsLog log,
                             @Value("${app.l2-cache.statistics-logging:false}") boolean loggingEnabled) {
        this.log = log;
        this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        this.statistics.setStatisticsEnabled(loggingEnabled);
    }

    public boolean isLoggingEnabled() {
        return statistics.isStatisticsEnabled();
    }

    public void setLoggingEnabled(boolean enabled) {
        statistics.setStatisticsEnabled(enabled);
    }

    public RegionStatistics total() {
        return new RegionStatistics("total", statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(), statistics.getSecondLevelCachePutCount(), null);
    }

    public CacheStatisticsResponse snapshot() {
        List<RegionStatistics> regions = Arrays.stream(statistics.getSecondLevelCacheRegionNames())
                .sorted()
                .map(name -> toRegionStatistics(statistics.getDomainDataRegionStatistics(name)))
                .toList();
        return new CacheStatisticsResponse(isLoggingEnabled(), total(), regions, log.getEntries());
    }

    public void reset() {
        statistics.clear();
        log.clear();
    }

    private static RegionStatistics toRegionStatistics(CacheRegionStatistics region) {
        String name = region.getRegionName();
        long entries = region.getElementCountInMemory();
        return new RegionStatistics(name.substring(name.lastIndexOf('.') + 1),
                region.getHitCount(), region.getMissCount(), region.getPutCount(), entries < 0 ? null : entries);
    }
}
