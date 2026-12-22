package dtos;

import java.util.Objects;

public record ModeratorDeleteListingRequestDTO(long requestId, String listingId) implements Request {

    public ModeratorDeleteListingRequestDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "ModeratorDeleteListingRequestDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
