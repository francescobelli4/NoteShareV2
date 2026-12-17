package dtos;

import java.util.Objects;

public record GetBoughtNoteFileRequestDTO(long requestId, String listingId) implements Request {

    public GetBoughtNoteFileRequestDTO {
        Objects.requireNonNull(listingId);
    }

    @Override
    public String toString() {
        return "GetBoughtNoteFileRequestDTO[requestId=" + requestId + ", listingId=" + listingId + "]";
    }
}
