package dtos;

public record LogoutRequestDTO(long requestId) implements Request {

    @Override
    public String toString() {
        return "LogoutRequestDTO[requestId=" + requestId + "]";
    }
}
