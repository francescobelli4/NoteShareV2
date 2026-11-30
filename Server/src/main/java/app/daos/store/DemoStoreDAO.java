package app.daos.store;

import app.entities.StoreListingEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DemoStoreDAO implements StoreDAO {

    private final Map<String, StoreListingEntity> pendingListings = new HashMap<>();
    private final Map<String, StoreListingEntity> listings = new HashMap<>();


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
}
