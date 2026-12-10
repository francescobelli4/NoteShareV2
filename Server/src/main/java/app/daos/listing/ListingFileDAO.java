package app.daos.listing;

public interface ListingFileDAO {
    boolean saveListingFile(String listingId, byte[] file);
    byte[] load(String listingId);
    boolean delete(String listingId);
}
