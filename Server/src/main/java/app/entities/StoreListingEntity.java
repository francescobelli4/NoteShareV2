package app.entities;

import java.util.Objects;

public record StoreListingEntity(String id, String name, String sellerUsername, int price) {
    public StoreListingEntity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(sellerUsername);
    }
}
