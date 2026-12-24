package dtos;

public record ModeratorDeleteListingResponseDTO(long requestId) implements Response {

    @Override
    public String toString() {
        return "ModeratorDeleteListingRequestDTO[requestId=" + requestId + "]";
    }
}
