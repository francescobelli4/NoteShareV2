package app.entities;

import java.util.Objects;

public record StoreListingEntity(String id, String name, String sellerUsername, String description, int price, int ratingsNumber, int ratingsSum, boolean deleted) {
    public StoreListingEntity {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(sellerUsername);
        Objects.requireNonNull(description);
    }

    public StoreListingEntity(String id, String name, String sellerUsername, String description, int price, int ratingsNumber, int ratingsSum) {
        this(id, name, sellerUsername, description, price, ratingsNumber, ratingsSum, false);
    }

    public StoreListingEntity setDeleted() {
        return new StoreListingEntity(id, name, sellerUsername, description, price, ratingsNumber, ratingsSum, true);
    }

    public double getAvgRating() {
        return ratingsNumber == 0 ? 0 : (double) ratingsSum/ratingsNumber;
    }
}
