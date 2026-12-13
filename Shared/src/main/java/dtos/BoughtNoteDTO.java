package dtos;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public record BoughtNoteDTO(String listingId, String listingName, String sellerUsername, int price, Instant date) implements Serializable {
    public BoughtNoteDTO {
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(listingName);
        Objects.requireNonNull(sellerUsername);
        Objects.requireNonNull(date);
    }
}
