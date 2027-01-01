package dtos;

import java.util.List;
import java.util.Objects;

public record GetJoinedClassesResponseDTO(long requestId, List<ClassDTO> joinedClasses) implements Response {

    public GetJoinedClassesResponseDTO {
        Objects.requireNonNull(joinedClasses);
    }

    @Override
    public String toString() {
        return "GetCreatedClassesResponseDTO[requestId=" + requestId + ", joinedClasses=" + joinedClasses.size() + "]";
    }
}
