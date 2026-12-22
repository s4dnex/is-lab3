package sadnex.is.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import sadnex.is.dto.response.CacheStatisticsResponse.RegionStatistics;

import java.util.Locale;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class CacheStatisticsLoggingAspect {
    private final L2CacheStatistics statistics;

    @Around("within(sadnex.is.controller..*) && @within(org.springframework.web.bind.annotation.RestController)")
    public Object logCacheStatistics(ProceedingJoinPoint call) throws Throwable {
        if (!statistics.isLoggingEnabled()) {
            return call.proceed();
        }
        RegionStatistics before = statistics.total();
        try {
            return call.proceed();
        } finally {
            log(call, before, statistics.total());
        }
    }

    private void log(ProceedingJoinPoint call, RegionStatistics before, RegionStatistics after) {
        long hits = after.hits() - before.hits();
        long misses = after.misses() - before.misses();
        long puts = after.puts() - before.puts();
        if (hits + misses + puts == 0) {
            return;
        }
        log.info("L2 cache | {} | hits={} misses={} puts={} | total: hits={} misses={} puts={} hit ratio={}",
                call.getSignature().toShortString(), hits, misses, puts,
                after.hits(), after.misses(), after.puts(),
                String.format(Locale.ROOT, "%.1f%%", after.hitRatio() * 100));
    }
}
