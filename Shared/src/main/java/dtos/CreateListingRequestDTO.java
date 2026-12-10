package dtos;

import java.util.Objects;

public record CreateListingRequestDTO(long requestId, String listingName, int listingPrice, String description) implements Request {

    public CreateListingRequestDTO {
        Objects.requireNonNull(listingName);
        Objects.requireNonNull(description);
    }

    @Override
    public String toString() {
        return "CreateListingRequestDTO[requestId=" + requestId + ", listingName=" + listingName + ", listingPrice = " + listingPrice + "]";
    }
}
