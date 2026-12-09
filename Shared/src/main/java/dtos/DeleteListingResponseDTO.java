package dtos;

import java.util.Objects;

public record DeleteListingResponseDTO(long requestId, String listingId) implements Response {

    public DeleteListingResponseDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "DeleteListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
