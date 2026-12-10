package dtos;

import java.util.Objects;

public record DeleteListingRequestDTO(long requestId, String listingId) implements Request {

    public DeleteListingRequestDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "DeleteListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
