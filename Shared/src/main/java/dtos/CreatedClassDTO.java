package dtos;

import java.io.Serializable;
import java.util.Objects;

public record CreatedClassDTO(String id, String name, String teacherUsername) implements Serializable {
    public CreatedClassDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(teacherUsername);
    }
}
