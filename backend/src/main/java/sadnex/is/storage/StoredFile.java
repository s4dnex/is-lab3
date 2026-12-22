package sadnex.is.storage;

public record StoredFile(
        byte[] content,
        String contentType
) {
}
