package dtos;

import java.util.Arrays;
import java.util.Objects;

public record GetBoughtNoteFileResponseDTO(long requestId, String listingId, byte[] file) implements Response {

    public GetBoughtNoteFileResponseDTO {
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(file);
    }

    @Override
    public String toString() {
        return "GetBoughtNoteFileResponseDTO[requestId=" + requestId + ", listingId=" + listingId + ", file=" + file.length + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof GetBoughtNoteFileResponseDTO(long id, String listingId1, byte[] f) && requestId == id && listingId.equals(listingId1) && Arrays.equals(file, f);
    }

    /**
     * <a href="https://www.baeldung.com/java-override-hashcode-equals-records">Info</a>
     * This function generates a hashcode for this record, sonar cloud signals a smell because listingFile has to be
     * hashed manually using Arrays.hashCode(listingFile).
     * @return a hashcode representing this record
     */
    @Override
    public int hashCode() {
        return Objects.hash(requestId, listingId, Arrays.hashCode(file));
    }
}
