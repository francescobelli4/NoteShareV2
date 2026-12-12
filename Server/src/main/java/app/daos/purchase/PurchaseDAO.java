package app.daos.purchase;

import app.entities.PurchaseEntity;

public interface PurchaseDAO {
    boolean register(PurchaseEntity purchaseEntity);
    boolean delete(String username, String listingId);
    boolean hasPurchased(String username, String listingId);
}
