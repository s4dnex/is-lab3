package sadnex.is.mapper;

import org.springframework.stereotype.Component;
import sadnex.is.dto.response.DownloadedFile;
import sadnex.is.entity.ImportOperation;
import sadnex.is.storage.StoredFile;

@Component
public class DownloadedFileMapper {
    public DownloadedFile toResponse(ImportOperation operation, StoredFile file) {
        return new DownloadedFile(
                operation.getFileName() == null ? "import-" + operation.getId() : operation.getFileName(),
                file.content(),
                file.contentType()
        );
    }
}
