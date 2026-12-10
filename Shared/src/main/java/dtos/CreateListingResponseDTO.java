package dtos;

public record CreateListingResponseDTO(long requestId, String listingId) implements Response {
    @Override
    public String toString() {
        return "CreateListingResponseDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
