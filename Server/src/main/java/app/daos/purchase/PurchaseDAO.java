package app.daos.purchase;

import app.entities.PurchaseEntity;
import utils.ReportReason;

import java.util.List;

public interface PurchaseDAO {
    boolean register(PurchaseEntity purchaseEntity);
    boolean delete(String username, String listingId);
    boolean rate(String username, String listingId, int value);
    boolean clearRate(String username, String listingId);
    boolean report(String username, String listingId, ReportReason reportReason);
    boolean clearReport(String username, String listingId);
    boolean hasPurchased(String username, String listingId);
    List<PurchaseEntity> getUserPurchases(String username);
    List<PurchaseEntity> getListingPurchases(String listingId);
    PurchaseEntity getPurchase(String username, String listingId);
}
