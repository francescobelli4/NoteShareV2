package app.entities;

import java.util.Objects;

public record ClassNoteEntity(String id, String classId, String name) {
    public ClassNoteEntity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(classId);
    }
}
