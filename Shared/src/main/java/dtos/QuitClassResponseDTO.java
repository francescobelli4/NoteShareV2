package dtos;

public record QuitClassResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "QuitClassResponseDTO[requestId=" + requestId + "]";
    }
}
