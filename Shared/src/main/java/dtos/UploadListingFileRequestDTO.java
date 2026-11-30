package dtos;

import java.util.Objects;

public record UploadListingFileRequestDTO(long requestId, String listingId, byte[] listingFile) implements Request {

    public UploadListingFileRequestDTO {
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(listingFile);
    }

    @Override
    public String toString() {
        return "UploadListingFileRequestDTO[requestId=" + requestId + ", listingName=" + listingId + ", listingPrice-length = " + listingFile.length + "]";
    }
}
