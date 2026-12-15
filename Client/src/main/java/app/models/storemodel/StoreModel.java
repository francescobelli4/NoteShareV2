package app.models.storemodel;

import app.entities.BoughtNoteEntity;
import app.entities.StoreListingEntity;
import app.models.Model;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StoreModel implements Model {

    private final List<StoreListingEntity> listings = new ArrayList<>();
    private final List<StoreListingEntity> myListings = new ArrayList<>();
    private final List<BoughtNoteEntity> boughtNotes = new ArrayList<>();

    private final ListenerHelper<StoreModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(StoreModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setListings(List<StoreListingEntity> listings) {
        this.listings.clear();
        this.listings.addAll(listings);

        listeners.triggerEvent(StoreModelListener::listingsUpdated);
    }

    public void setMyListings(List<StoreListingEntity> myListings) {
        this.myListings.clear();
        this.myListings.addAll(myListings);

        listeners.triggerEvent(StoreModelListener::myListingsUpdated);
    }

    public void setBoughtNotes(List<BoughtNoteEntity> boughtNotes) {
        this.boughtNotes.clear();
        this.boughtNotes.addAll(boughtNotes);

        listeners.triggerEvent(StoreModelListener::boughtNotesUpdated);
    }

    public void deleteListing(String listingId) {
        myListings.removeIf(listing -> Objects.equals(listing.getId(), listingId));

        listeners.triggerEvent(StoreModelListener::myListingsUpdated);
    }

    public List<StoreListingEntity> getListings() {
        return listings;
    }

    public List<StoreListingEntity> getMyListings() {
        return myListings;
    }

    public List<BoughtNoteEntity> getBoughtNotes() {
        return boughtNotes;
    }

    @Override
    public void reset() {
        setListings(new ArrayList<>());
        setMyListings(new ArrayList<>());
        setBoughtNotes(new ArrayList<>());
    }
}
