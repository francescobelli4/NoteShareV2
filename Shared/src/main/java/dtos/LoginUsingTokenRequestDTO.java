package dtos;

public record LoginUsingTokenRequestDTO(long requestId, String token) implements Request {

    @Override
    public String toString() {
        return "LoginUsingTokenRequestDTO[secret_token]";
    }
}
