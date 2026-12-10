package dtos;

import java.util.Arrays;
import java.util.Objects;

public record UploadListingFileRequestDTO(long requestId, String listingId, byte[] listingFile) implements Request {

    public UploadListingFileRequestDTO {
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(listingFile);
    }

    @Override
    public String toString() {
        return "UploadListingFileRequestDTO[requestId=" + requestId + ", listingId=" + listingId + ", listingFile-length = " + listingFile.length + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof UploadListingFileRequestDTO(long id, String listingId1, byte[] file) && requestId == id && listingId.equals(listingId1) && Arrays.equals(listingFile, file);
    }

    /**
     * <a href="https://www.baeldung.com/java-override-hashcode-equals-records">Info</a>
     * This function generates a hashcode for this record, sonar cloud signals a smell because listingFile has to be
     * hashed manually using Arrays.hashCode(listingFile).
     * @return a hashcode representing this record
     */
    @Override
    public int hashCode() {
        return Objects.hash(requestId, listingId, Arrays.hashCode(listingFile));
    }
}
