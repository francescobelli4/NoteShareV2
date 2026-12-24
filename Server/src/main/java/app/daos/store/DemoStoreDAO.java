package app.daos.store;

import app.entities.StoreListingEntity;
import utils.ListingQueryOrder;
import utils.ReportReason;
import utils.Utils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class DemoStoreDAO implements StoreDAO {

    private final Map<String, StoreListingEntity> pendingListings = new ConcurrentHashMap<>();
    private final Map<String, StoreListingEntity> listings = new ConcurrentHashMap<>();

    @Override
    public boolean addPendingListing(StoreListingEntity listingEntity) {
        return pendingListings.putIfAbsent(listingEntity.id(), listingEntity) == null;
    }

    @Override
    public boolean saveListing(StoreListingEntity listingEntity) {
        return listings.putIfAbsent(listingEntity.id(), listingEntity) == null;
    }

    @Override
    public boolean savePendingListing(String listingId) {

        StoreListingEntity pendingListing = findPendingListingById(listingId);

        if (pendingListing == null) return false;

        pendingListings.remove(listingId);

        return saveListing(pendingListing);
    }

    @Override
    public boolean reviewListing(String listingId, int value) {

        StoreListingEntity oldListing = findListingById(listingId);
        if (oldListing == null) return false;

        listings.put(listingId, oldListing.addReview(value));

        return true;
    }

    @Override
    public boolean reportListing(String listingId, ReportReason reportReason) {

        StoreListingEntity oldListing = findListingById(listingId);
        if (oldListing == null) return false;

        listings.put(listingId, oldListing.addReport());

        return true;
    }

    @Override
    public StoreListingEntity findListingById(String listingId) {
        return listings.get(listingId);
    }

    @Override
    public StoreListingEntity findPendingListingById(String listingId) {
        return pendingListings.get(listingId);
    }

    @Override
    public List<StoreListingEntity> queryListings(String nameQuery, String sellerUsernameQuery, ListingQueryOrder order) {

        Stream<StoreListingEntity> filteredListings = listings.values().stream().filter(l -> !l.deleted());
        if (nameQuery != null && !nameQuery.isBlank()) {
            String name = nameQuery.toLowerCase();
            filteredListings = filteredListings.filter(l -> l.name().toLowerCase().contains(name));
        }

        if (sellerUsernameQuery != null && !sellerUsernameQuery.isBlank()) {
            filteredListings = filteredListings.filter(l -> l.sellerUsername().equals(sellerUsernameQuery));
        }

        StoreListingEntity[] orderedArray = filteredListings.toArray(StoreListingEntity[]::new);
        if (orderedArray.length == 0) return List.of();

        switch (order) {
            case BY_AVERAGE_RATING_UP -> Utils.quickSort(orderedArray, StoreListingEntity::getAvgRating);
            case BY_AVERAGE_RATING_DOWN -> Utils.quickSort(orderedArray, l -> -l.getAvgRating());
            case BY_NUMBER_OF_RATINGS_UP -> Utils.quickSort(orderedArray, StoreListingEntity::ratingsNumber);
            case BY_NUMBER_OF_RATINGS_DOWN -> Utils.quickSort(orderedArray, l -> -l.ratingsNumber());
            case BY_PRICE_UP -> Utils.quickSort(orderedArray, StoreListingEntity::price);
            case BY_PRICE_DOWN -> Utils.quickSort(orderedArray, l -> -l.price());
        }

        return List.of(orderedArray);
    }

    @Override
    public List<StoreListingEntity> queryReportedListings(String nameQuery) {

        Stream<StoreListingEntity> filteredListings = listings.values().stream().filter(l -> !l.deleted() && l.reports() > 0);
        if (nameQuery != null && !nameQuery.isBlank()) {
            String name = nameQuery.toLowerCase();
            filteredListings = filteredListings.filter(l -> l.name().toLowerCase().contains(name));
        }

        StoreListingEntity[] orderedArray = filteredListings.toArray(StoreListingEntity[]::new);
        if (orderedArray.length == 0) return List.of();

        Utils.quickSort(orderedArray, StoreListingEntity::reports);

        return List.of(orderedArray);
    }


    @Override
    public boolean deleteListing(String listingId) {

        StoreListingEntity oldListing = findListingById(listingId);
        if (oldListing == null) return false;

        listings.put(listingId, oldListing.setDeleted());

        return true;
    }
}
