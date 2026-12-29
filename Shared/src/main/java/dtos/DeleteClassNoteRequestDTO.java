package dtos;

import java.util.Arrays;
import java.util.Objects;

public record DeleteClassNoteRequestDTO(long requestId, String classId, String noteId) implements Request {

    public DeleteClassNoteRequestDTO {
        Objects.requireNonNull(classId);
        Objects.requireNonNull(noteId);
    }

    @Override
    public String toString() {
        return "DeleteClassNoteRequestDTO[requestId=" + requestId + ", classId=" + classId + ", noteId=" + noteId + "]";
    }
}
