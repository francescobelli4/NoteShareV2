package app.daos.listing;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This DAO should manage the persistency of PDF files associated with the listings.
 */
public class DemoListingFileDAO implements ListingFileDAO {

    private final Map<String, byte[]> files = new ConcurrentHashMap<>();

    @Override
    public boolean saveListingFile(String listingId, byte[] file) {
        return files.putIfAbsent(listingId, file) == null;
    }

    @Override
    public byte[] load(String listingId) {
        return files.get(listingId);
    }

    @Override
    public boolean delete(String listingId) {
        return files.remove(listingId) != null;
    }
}
