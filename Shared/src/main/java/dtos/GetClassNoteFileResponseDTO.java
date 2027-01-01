package dtos;

import java.util.Arrays;
import java.util.Objects;

public record GetClassNoteFileResponseDTO(long requestId, byte[] file) implements Response {

    public GetClassNoteFileResponseDTO {
        Objects.requireNonNull(file);
    }

    @Override
    public String toString() {
        return "GetClassNoteFileResponseDTO[requestId=" + requestId + ", file=" + file.length + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof GetClassNoteFileResponseDTO(long id, byte[] f) && requestId == id && Arrays.equals(file, f);
    }

    /**
     * <a href="https://www.baeldung.com/java-override-hashcode-equals-records">Info</a>
     * This function generates a hashcode for this record, sonar cloud signals a smell because listingFile has to be
     * hashed manually using Arrays.hashCode(listingFile).
     * @return a hashcode representing this record
     */
    @Override
    public int hashCode() {
        return Objects.hash(requestId, Arrays.hashCode(file));
    }
}
