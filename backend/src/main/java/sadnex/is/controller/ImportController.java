package sadnex.is.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.multipart.MultipartFile;
import sadnex.is.dto.request.PageParams;
import sadnex.is.dto.response.DownloadedFile;
import sadnex.is.dto.response.ImportOperationResponse;
import sadnex.is.dto.response.PageResponse;
import sadnex.is.service.ImportHistoryService;
import sadnex.is.service.ImportService;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@RestController
@RequestMapping(ImportController.PATH)
@RequiredArgsConstructor
public class ImportController {
    static final String PATH = "/api/imports";

    private static final Set<String> SORTABLE = Set.of(
            "id", "status", "startedAt", "finishedAt", "addedCount", "fileName", "user.username");

    private final ImportService importService;
    private final ImportHistoryService history;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportOperationResponse> create(@RequestPart("file") MultipartFile file,
                                                          UriComponentsBuilder uri) {
        ImportOperationResponse operation = importService.importFile(file);
        return ResponseEntity.created(uri.path(PATH + "/{id}").build(operation.id())).body(operation);
    }

    @GetMapping
    public PageResponse<ImportOperationResponse> list(@Valid PageParams pageParams) {
        return history.findAll(pageParams.toPageable(SORTABLE));
    }

    @GetMapping("/{id}")
    public ImportOperationResponse get(@PathVariable Long id) {
        return history.findById(id);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        DownloadedFile download = importService.download(id);
        String contentType = download.contentType();
        return ResponseEntity.ok()
                .contentType(contentType == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(download.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(download.content());
    }
}
