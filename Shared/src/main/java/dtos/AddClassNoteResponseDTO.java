package dtos;

public record AddClassNoteResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "AddClassNoteResponseDTO[requestId=" + requestId + "]";
    }
}
