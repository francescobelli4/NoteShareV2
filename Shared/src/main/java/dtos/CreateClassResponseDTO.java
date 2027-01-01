package dtos;

public record CreateClassResponseDTO(long requestId, String classId) implements Response {
    @Override
    public String toString() {
        return "CreateClassResponseDTO[requestId=" + requestId + ", classId=" + classId + "]";
    }
}
