package app.daos.purchase;

import app.entities.PurchaseEntity;

import java.util.List;

public interface PurchaseDAO {
    boolean register(PurchaseEntity purchaseEntity);
    boolean delete(String username, String listingId);
    boolean hasPurchased(String username, String listingId);
    List<PurchaseEntity> get(String username);
}
