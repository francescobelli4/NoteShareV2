package dtos;

import java.util.Objects;

public record ReviewListingRequestDTO(long requestId, String listingId, int value) implements Request {

    public ReviewListingRequestDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "ReviewListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + ", value=" + value + "]";
    }
}
