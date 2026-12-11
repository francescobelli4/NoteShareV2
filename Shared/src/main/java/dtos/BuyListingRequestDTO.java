package dtos;

import java.util.Objects;

public record BuyListingRequestDTO(long requestId, String listingId) implements Request {

    public BuyListingRequestDTO {
        Objects.requireNonNull(listingId);

    }

    @Override
    public String toString() {
        return "BuyListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
