package app.entities;

public final class StoreListingEntity extends ExplorerItemEntity {

    private final String id;
    private final String sellerUsername;
    private final int price;
    private final int ratingsNumber;
    private final double averageRating;

    public StoreListingEntity(String id, String name, String sellerUsername, int price, int ratingsNumber, double averageRating) {
        super(name);
        this.id = id;
        this.sellerUsername = sellerUsername;
        this.price = price;
        this.ratingsNumber = ratingsNumber;
        this.averageRating = averageRating;
    }

    public String getId() {
        return id;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public int getPrice() {
        return price;
    }

    public int getRatingsNumber() {
        return ratingsNumber;
    }

    public double getAverageRating() {
        return averageRating;
    }
}
