package dtos;

import java.util.List;
import java.util.Objects;

public record GetClassDataResponseDTO(long requestId, List<ClassDTO> createdClasses) implements Response {

    public GetClassDataResponseDTO {
        Objects.requireNonNull(createdClasses);
    }

    @Override
    public String toString() {
        return "GetCreatedClassesResponseDTO[requestId=" + requestId + ", createdClasses=" + createdClasses.size() + "]";
    }
}
