package sadnex.is.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sadnex.is.dto.response.ImportOperationResponse;
import sadnex.is.entity.ImportOperation;

@Component
@RequiredArgsConstructor
public class ImportOperationMapper {
    private final UserMapper userMapper;

    public ImportOperationResponse toResponse(ImportOperation operation) {
        return new ImportOperationResponse(
                operation.getId(),
                operation.getStatus(),
                userMapper.toOwnerResponse(operation.getUser()),
                operation.getFileName(),
                operation.getStartedAt(),
                operation.getFinishedAt(),
                operation.getAddedCount(),
                operation.getError(),
                operation.getFileKey() != null
        );
    }
}
