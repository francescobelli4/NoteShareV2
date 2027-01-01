package dtos;

public record DeleteClassNoteResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "DeleteClassNoteResponseDTO[requestId=" + requestId + "]";
    }
}
