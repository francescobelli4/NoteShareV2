package dtos;

public record JoinClassResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "JoinClassResponseDTO[requestId=" + requestId + "]";
    }
}
