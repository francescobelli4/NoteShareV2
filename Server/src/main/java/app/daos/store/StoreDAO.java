package app.daos.store;

import app.entities.StoreListingEntity;

import java.util.List;

public interface StoreDAO {
    boolean saveListing(StoreListingEntity listingEntity);
    StoreListingEntity findListingById(String listingId);
    List<StoreListingEntity> findListingByName(String listingName);
    List<StoreListingEntity> findListingBySeller(String sellerUsername);
}
