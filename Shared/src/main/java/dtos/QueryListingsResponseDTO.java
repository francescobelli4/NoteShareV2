package dtos;

import java.util.List;

public record QueryListingsResponseDTO(long requestId, List<ListingDTO> listings) implements Response {


    @Override
    public String toString() {
        return "QueryListingsResponseDTO[requestId=" + requestId + ", listings=" + listings.size() + "]";
    }
}
