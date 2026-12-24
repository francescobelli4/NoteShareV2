package app.daos.store;

import app.entities.StoreListingEntity;
import utils.ListingQueryOrder;
import utils.ReportReason;

import java.util.List;

public interface StoreDAO {

    boolean addPendingListing(StoreListingEntity listingEntity);
    boolean saveListing(StoreListingEntity listingEntity);
    boolean savePendingListing(String listingId);
    boolean reviewListing(String listingId, int value);
    boolean reportListing(String listingId, ReportReason reportReason);
    StoreListingEntity findPendingListingById(String listingId);
    StoreListingEntity findListingById(String listingId);
    List<StoreListingEntity> queryListings(String nameQuery, String sellerUsernameQuery, ListingQueryOrder order);
    List<StoreListingEntity> queryReportedListings(String nameQuery);
    boolean deleteListing(String listingId);
}
