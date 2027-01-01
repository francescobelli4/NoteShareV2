package dtos;

import java.util.Arrays;
import java.util.Objects;

public record AddClassNoteRequestDTO(long requestId, String classId, String noteName, byte[] file) implements Request {

    public AddClassNoteRequestDTO {
        Objects.requireNonNull(classId);
        Objects.requireNonNull(noteName);
        Objects.requireNonNull(file);
    }

    @Override
    public String toString() {
        return "AddClassNoteRequestDTO[requestId=" + requestId + ", classId=" + classId + ", noteName=" + noteName + ", file=" + file.length + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AddClassNoteRequestDTO(long id, String otherClassId, String otherNoteName, byte[] otherFile) && requestId == id && classId.equals(otherClassId) && noteName.equals(otherNoteName) && Arrays.equals(file, otherFile);
    }

    /**
     * <a href="https://www.baeldung.com/java-override-hashcode-equals-records">Info</a>
     * This function generates a hashcode for this record, sonar cloud signals a smell because listingFile has to be
     * hashed manually using Arrays.hashCode(listingFile).
     * @return a hashcode representing this record
     */
    @Override
    public int hashCode() {
        return Objects.hash(requestId, classId, noteName, Arrays.hashCode(file));
    }
}
