package dtos;

import java.util.List;

public record GetBoughtNotesResponseDTO(long requestId, List<ListingDTO> listings) implements Response {
    @Override
    public String toString() {
        return "BoughtNotesResponseDTO[requestId=" + requestId + ", listings=" + listings.size() + "]";
    }
}
