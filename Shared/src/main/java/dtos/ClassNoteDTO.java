package dtos;

import java.io.Serializable;
import java.util.Objects;

public record ClassNoteDTO(String id, String classId, String name) implements Serializable {
    public ClassNoteDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(classId);
    }
}
