package sadnex.is.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sadnex.is.cache.L2CacheStatistics;
import sadnex.is.dto.request.CacheLoggingRequest;
import sadnex.is.dto.response.CacheStatisticsResponse;
import sadnex.is.exception.ForbiddenException;
import sadnex.is.security.CurrentUser;

@RestController
@RequestMapping("/api/cache/statistics")
@RequiredArgsConstructor
public class CacheController {
    private final L2CacheStatistics statistics;
    private final CurrentUser currentUser;

    @GetMapping
    public CacheStatisticsResponse get() {
        if (!currentUser.getPrincipal().isAdmin()) {
            throw new ForbiddenException("Only an administrator can manage the cache statistics");
        }

        return statistics.snapshot();
    }

    @PutMapping("/logging")
    public CacheStatisticsResponse setLogging(@Valid @RequestBody CacheLoggingRequest request) {
        if (!currentUser.getPrincipal().isAdmin()) {
            throw new ForbiddenException("Only an administrator can manage the cache statistics");
        }

        statistics.setLoggingEnabled(request.enabled());
        return statistics.snapshot();
    }

    @DeleteMapping
    public ResponseEntity<Void> reset() {
        if (!currentUser.getPrincipal().isAdmin()) {
            throw new ForbiddenException("Only an administrator can manage the cache statistics");
        }

        statistics.reset();
        return ResponseEntity.noContent().build();
    }
}
