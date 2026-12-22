package sadnex.is.dto.response;

public record DownloadedFile(
        String fileName,
        byte[] content,
        String contentType
) {
}
