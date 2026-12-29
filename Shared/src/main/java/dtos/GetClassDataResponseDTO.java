package dtos;

import java.util.List;
import java.util.Objects;

public record GetClassDataResponseDTO(long requestId, ClassDTO selectedClass, List<ClassNoteDTO> classNotes) implements Response {

    public GetClassDataResponseDTO {
        Objects.requireNonNull(selectedClass);
        Objects.requireNonNull(classNotes);
    }

    @Override
    public String toString() {
        return "GetClassDataResponseDTO[requestId=" + requestId + ", selectedClass=" + selectedClass + ", classNotes=" + classNotes.size() + "]";
    }
}
