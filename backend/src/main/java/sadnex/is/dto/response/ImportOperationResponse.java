package sadnex.is.dto.response;

import sadnex.is.entity.ImportStatus;

import java.time.Instant;

public record ImportOperationResponse(
        Long id,
        ImportStatus status,
        OwnerResponse user,
        String fileName,
        Instant startedAt,
        Instant finishedAt,
        Integer addedCount,
        String error,
        boolean fileAvailable
) {
}
