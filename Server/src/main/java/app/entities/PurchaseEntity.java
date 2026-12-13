package app.entities;

import java.time.Instant;
import java.util.Objects;

public record PurchaseEntity(String username, String listingId, Integer price, Instant date) {

    public PurchaseEntity {
        Objects.requireNonNull(username);
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(price);
    }

    public PurchaseEntity(String username, String listingId, Integer price) {
        this(username, listingId, price, Instant.now());
    }
}
