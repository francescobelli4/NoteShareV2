package app.entities;

import java.util.Objects;

public record ClassEntity(String id, String name, String teacherUsername) {
    public ClassEntity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(teacherUsername);
    }
}
