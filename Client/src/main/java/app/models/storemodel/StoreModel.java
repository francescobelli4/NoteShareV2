package app.models.storemodel;

import app.utils.ListenerHelper;
import app.utils.Subscription;

public class StoreModel {

    private final ListenerHelper<StoreModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(StoreModelListener listener) {
        return listeners.subscribe(listener);
    }
}
