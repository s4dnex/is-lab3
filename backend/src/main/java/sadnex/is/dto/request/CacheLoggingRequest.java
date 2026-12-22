package sadnex.is.dto.request;

import jakarta.validation.constraints.NotNull;

public record CacheLoggingRequest(
        @NotNull Boolean enabled
) {
}
