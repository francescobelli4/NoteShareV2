package dtos;

import java.util.Objects;

public record DeleteClassRequestDTO(long requestId, String classId) implements Request {

    public DeleteClassRequestDTO {
        Objects.requireNonNull(classId);
    }

    @Override
    public String toString() {
        return "DeleteClassRequestDTO[requestId=" + requestId + ", classId=" + classId + "]";
    }
}
