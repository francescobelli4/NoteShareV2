package dtos;

import java.util.Objects;

public record GetClassNoteFileRequestDTO(long requestId, String classId, String noteId) implements Request {

    public GetClassNoteFileRequestDTO {
        Objects.requireNonNull(classId);
        Objects.requireNonNull(noteId);
    }

    @Override
    public String toString() {
        return "GetClassNoteFileRequestDTO[requestId=" + requestId + ", classId=" + classId + ", noteId=" + noteId + "]";
    }
}
