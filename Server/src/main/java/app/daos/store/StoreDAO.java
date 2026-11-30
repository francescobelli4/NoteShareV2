package app.daos.store;

import app.entities.StoreListingEntity;

import java.util.List;

public interface StoreDAO {

    boolean addPendingListing(StoreListingEntity listingEntity);
    boolean saveListing(StoreListingEntity listingEntity);
    boolean savePendingListing(String listingId, byte[] file);
    StoreListingEntity findListingById(String listingId);
    List<StoreListingEntity> findListingByName(String listingName);
    List<StoreListingEntity> findListingBySeller(String sellerUsername);
}
