package dtos;

import java.util.List;
import java.util.Objects;

public record GetCreatedClassesResponseDTO(long requestId, List<CreatedClassDTO> createdClasses) implements Response {

    public GetCreatedClassesResponseDTO {
        Objects.requireNonNull(createdClasses);
    }

    @Override
    public String toString() {
        return "GetCreatedClassesResponseDTO[requestId=" + requestId + ", createdClasses=" + createdClasses.size() + "]";
    }
}
