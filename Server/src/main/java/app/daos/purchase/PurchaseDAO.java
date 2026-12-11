package app.daos.purchase;

import app.entities.PurchaseEntity;

public interface PurchaseDAO {
    boolean registerPurchase(PurchaseEntity purchaseEntity);
    boolean hasPurchased(String username, String listingId);
}
