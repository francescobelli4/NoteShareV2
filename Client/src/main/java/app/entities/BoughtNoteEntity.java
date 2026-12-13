package app.entities;

import java.time.Instant;

public final class BoughtNoteEntity extends ExplorerItemEntity {

    private final String listingId;
    private final String sellerUsername;
    private final int price;
    private final Instant date;

    public BoughtNoteEntity(String listingId, String name, String sellerUsername, int price, Instant date) {
        super(name);
        this.listingId = listingId;
        this.sellerUsername = sellerUsername;
        this.price = price;
        this.date = date;
    }

    public String getListingId() {
        return listingId;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public int getPrice() {
        return price;
    }

    public Instant getDate() {
        return date;
    }
}
