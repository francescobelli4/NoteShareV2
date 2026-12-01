package app.models.storemodel;

import app.entities.StoreListingEntity;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;

public class StoreModel {

    private final List<StoreListingEntity> listings = new ArrayList<>();

    private final ListenerHelper<StoreModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(StoreModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setListings(List<StoreListingEntity> listings) {
        this.listings.clear();
        this.listings.addAll(listings);

        listeners.triggerEvent(StoreModelListener::listingsUpdated);
    }

    public List<StoreListingEntity> getListings() {
        return listings;
    }
}
