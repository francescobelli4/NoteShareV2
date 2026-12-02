package dtos;

import java.util.Objects;

public record ListingDTO(String id, String name, String sellerUsername, int price, int ratingsNumber, double ratingAverage) {
    public ListingDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(sellerUsername);
    }
}
