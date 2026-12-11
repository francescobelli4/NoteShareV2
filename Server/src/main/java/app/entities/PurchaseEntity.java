package app.entities;

import java.util.Objects;

public record PurchaseEntity(String username, String listingId, Integer price) {

    public PurchaseEntity {
        Objects.requireNonNull(username);
        Objects.requireNonNull(listingId);
        Objects.requireNonNull(price);
    }
}
