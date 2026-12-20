package dtos;

public record LogoutResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "LogoutResponseDTO[requestId=" + requestId + "]";
    }
}
