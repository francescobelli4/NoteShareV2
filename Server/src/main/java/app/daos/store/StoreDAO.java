package app.daos.store;

import app.entities.StoreListingEntity;
import utils.ListingQueryOrder;

import java.util.List;

public interface StoreDAO {

    boolean addPendingListing(StoreListingEntity listingEntity);
    boolean saveListing(StoreListingEntity listingEntity);
    boolean savePendingListing(String listingId);
    StoreListingEntity findPendingListingById(String listingId);
    StoreListingEntity findListingById(String listingId);
    List<StoreListingEntity> findListingByName(String listingName);
    List<StoreListingEntity> findListingBySeller(String sellerUsername);
    List<StoreListingEntity> queryListings(String nameQuery, ListingQueryOrder order);
    boolean deleteListing(String listingId);
}
