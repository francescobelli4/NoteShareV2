package dtos;

import java.util.Objects;

public record CreateClassRequestDTO(long requestId, String className) implements Request {

    public CreateClassRequestDTO {
        Objects.requireNonNull(className);
    }

    @Override
    public String toString() {
        return "CreateClassRequestDTO[requestId=" + requestId + ", className=" + className + "]";
    }
}
