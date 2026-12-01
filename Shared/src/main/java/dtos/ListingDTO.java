package dtos;

import java.util.Objects;

public record ListingDTO(String id, String name, String sellerUsername, int price, int ratingsNumber, int ratingsSum) {
    public ListingDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(sellerUsername);
    }

    public double getAvgRating() {
        return ratingsNumber == 0 ? 0 : (double) ratingsSum/ratingsNumber;
    }
}
