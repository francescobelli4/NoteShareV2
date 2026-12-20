package dtos;

import java.util.Objects;

public record ReviewListingResponseDTO(long requestId, String listingId) implements Response {

    public ReviewListingResponseDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "ReviewListingResponseDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
