package app.daos.purchase;

import app.entities.PurchaseEntity;
import utils.ReportReason;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DemoPurchaseDAO implements PurchaseDAO {

    private final Map<String, List<PurchaseEntity>> purchases = new ConcurrentHashMap<>();

    @Override
    public boolean register(PurchaseEntity purchaseEntity) {

        List<PurchaseEntity> userPurchases = purchases.computeIfAbsent(purchaseEntity.username(), _ -> new ArrayList<>());

        if (!hasPurchased(purchaseEntity.username(), purchaseEntity.listingId())) return userPurchases.add(purchaseEntity);

        return false;
    }

    @Override
    public boolean delete(String username, String listingId) {

        List<PurchaseEntity> userPurchases = purchases.get(username);
        if (userPurchases == null) return false;

        return userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId));
    }

    @Override
    public boolean rate(String username, String listingId, int value) {
        if (!hasPurchased(username, listingId)) return false;

        List<PurchaseEntity> userPurchases = userPurchases(username);
        PurchaseEntity oldPurchase = getPurchase(username, listingId);

        if (oldPurchase == null || oldPurchase.rating() != null) return false;

        if (!userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId))) return false;

        return userPurchases.add(oldPurchase.setRating(value));
    }

    @Override
    public boolean clearRate(String username, String listingId) {
        if (!hasPurchased(username, listingId)) return false;

        List<PurchaseEntity> userPurchases = userPurchases(username);
        PurchaseEntity oldPurchase = getPurchase(username, listingId);

        if (!userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId))) return false;

        return userPurchases.add(oldPurchase.setRating(null));
    }

    @Override
    public boolean report(String username, String listingId, ReportReason reportReason) {
        if (!hasPurchased(username, listingId)) return false;

        List<PurchaseEntity> userPurchases = userPurchases(username);
        PurchaseEntity oldPurchase = getPurchase(username, listingId);

        if (oldPurchase == null || oldPurchase.reportReason() != null) return false;

        if (!userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId))) return false;

        return userPurchases.add(oldPurchase.setReport(reportReason));
    }

    @Override
    public boolean clearReport(String username, String listingId) {
        if (!hasPurchased(username, listingId)) return false;

        List<PurchaseEntity> userPurchases = userPurchases(username);
        PurchaseEntity oldPurchase = getPurchase(username, listingId);

        if (!userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId))) return false;

        return userPurchases.add(oldPurchase.setReport(null));
    }

    @Override
    public boolean hasPurchased(String username, String listingId) {
        return getPurchase(username, listingId) != null;
    }

    @Override
    public List<PurchaseEntity> getUserPurchases(String username) {
        return List.copyOf(purchases.getOrDefault(username, new ArrayList<>()));
    }

    @Override
    public List<PurchaseEntity> getListingPurchases(String listingId) {
        List<PurchaseEntity> purchasesFromListingId = new ArrayList<>();

        purchases.forEach((_, userPurchases) -> {
            for (PurchaseEntity purchase : userPurchases) {
                if (Objects.equals(purchase.listingId(), listingId)) purchasesFromListingId.add(purchase);
            }
        });

        return purchasesFromListingId;
    }

    private List<PurchaseEntity> userPurchases(String username) {
        return purchases.getOrDefault(username, new ArrayList<>());
    }

    @Override
    public PurchaseEntity getPurchase(String username, String listingId) {
        for (PurchaseEntity purchaseEntity : userPurchases(username)) {
            if (Objects.equals(purchaseEntity.listingId(), listingId)) return purchaseEntity;
        }
        return null;
    }
}
