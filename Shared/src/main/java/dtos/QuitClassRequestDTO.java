package dtos;

import java.util.Objects;

public record QuitClassRequestDTO(long requestId, String classId) implements Request {

    public QuitClassRequestDTO {
        Objects.requireNonNull(classId);
    }

    @Override
    public String toString() {
        return "QuitClassRequestDTO[requestId=" + requestId + ", classId=" + classId + "]";
    }
}
