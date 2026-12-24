package dtos;

import java.io.Serializable;
import java.util.Objects;

public record ListingDTO(String id, String name, String sellerUsername, int price, int ratingsNumber, double ratingAverage, String description, int reportsNumber) implements Serializable {
    public ListingDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(sellerUsername);
        Objects.requireNonNull(description);
    }
}
