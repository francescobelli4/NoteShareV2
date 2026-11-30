package dtos;

import java.util.Objects;

public record CreateListingRequestDTO(long requestId, String listingName, int listingPrice) implements Request {

    public CreateListingRequestDTO {
        Objects.requireNonNull(listingName);
    }

    @Override
    public String toString() {
        return "CreateListingRequestDTO[requestId=" + requestId + ", listingName=" + listingName + ", listingPrice = " + listingPrice + "]";
    }
}
