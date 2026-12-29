package dtos;

import java.util.Objects;

public record GetClassDataRequestDTO(long requestId, String classId) implements Request {

    public GetClassDataRequestDTO {
        Objects.requireNonNull(classId);
    }

    @Override
    public String toString() {
        return "GetClassDataRequestDTO[requestId=" + requestId + ", classId=" + classId + "]";
    }
}
