package app.services;

import app.daos.store.StoreDAO;
import dtos.Response;

public class StoreService {

    private final StoreDAO storeDAO;

    public StoreService(StoreDAO storeDAO) {
        this.storeDAO = storeDAO;
    }

    public Response performSaveListing() {
        return null;
    }

    public Response performListingQueryByName() {
        return null;
    }

    public Response performListingQueryById() {
        return null;
    }
}
