package dtos;

import java.io.Serializable;
import java.util.Objects;

public record ClassDTO(String id, String name, String teacherUsername) implements Serializable {
    public ClassDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(teacherUsername);
    }
}
