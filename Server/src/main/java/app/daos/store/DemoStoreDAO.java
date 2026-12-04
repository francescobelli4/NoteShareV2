package app.daos.store;

import app.entities.StoreListingEntity;
import utils.ListingQueryOrder;
import utils.Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
    public StoreListingEntity findListingById(String listingId) {
        return listings.get(listingId);
    }

    @Override
    public StoreListingEntity findPendingListingById(String listingId) {
        return pendingListings.get(listingId);
    }

    @Override
    public List<StoreListingEntity> findListingByName(String listingName) {

        List<StoreListingEntity> foundListings = new ArrayList<>();

        listings.forEach((_, listing) -> {
            if (listing.name().toLowerCase().contains(listingName.toLowerCase())) foundListings.add(listing);
        });

        return List.copyOf(foundListings);
    }

    @Override
    public List<StoreListingEntity> findListingBySeller(String sellerUsername) {

        List<StoreListingEntity> foundListings = new ArrayList<>();

        listings.forEach((_, listing) -> {
            if (listing.sellerUsername().toLowerCase().contains(sellerUsername.toLowerCase())) foundListings.add(listing);
        });

        return List.copyOf(foundListings);
    }

    @Override
    public List<StoreListingEntity> queryListings(String nameQuery, ListingQueryOrder order) {

        List<StoreListingEntity> filteredListings = listings.values().stream().toList();
        if (nameQuery != null && !nameQuery.isBlank()) {
            filteredListings = findListingByName(nameQuery);
        }

        StoreListingEntity[] orderedArray = filteredListings.toArray(new StoreListingEntity[0]);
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
    public boolean deleteListing(String listingId) {
        return listings.remove(listingId) != null;
    }
}
