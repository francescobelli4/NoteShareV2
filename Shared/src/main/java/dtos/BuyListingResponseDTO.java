package dtos;

import java.util.Objects;

public record BuyListingResponseDTO(long requestId, String listingId) implements Response {

    public BuyListingResponseDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "BuyListingResponseDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
