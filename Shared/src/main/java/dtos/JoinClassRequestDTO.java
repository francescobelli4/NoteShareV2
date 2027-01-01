package dtos;

import java.util.Objects;

public record JoinClassRequestDTO(long requestId, String classId) implements Request {

    public JoinClassRequestDTO {
        Objects.requireNonNull(classId);
    }

    @Override
    public String toString() {
        return "JoinClassRequestDTO[requestId=" + requestId + ", classId=" + classId + "]";
    }
}
