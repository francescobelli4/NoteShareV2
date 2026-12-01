package app.daos.listing;

public interface ListingFileDAO {
    boolean saveListing(String listingId, byte[] file);
    byte[] load(String listingId);
    boolean delete(String listingId);
}
