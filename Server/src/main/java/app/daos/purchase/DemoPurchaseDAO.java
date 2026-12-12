package app.daos.purchase;

import app.entities.PurchaseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DemoPurchaseDAO implements PurchaseDAO {

    private final Map<String, List<PurchaseEntity>> purchases = new ConcurrentHashMap<>();

    @Override
    public boolean register(PurchaseEntity purchaseEntity) {

        List<PurchaseEntity> previousList = purchases.putIfAbsent(purchaseEntity.username(), new ArrayList<>());
        List<PurchaseEntity> userPurchases = previousList == null ? new ArrayList<>() : previousList;

        return userPurchases.add(purchaseEntity);
    }

    @Override
    public boolean delete(String username, String listingId) {

        List<PurchaseEntity> userPurchases = purchases.get(username);
        if (userPurchases == null) return false;

        return userPurchases.removeIf(purchaseEntity -> Objects.equals(purchaseEntity.listingId(), listingId));
    }

    @Override
    public boolean hasPurchased(String username, String listingId) {

        List<PurchaseEntity> userPurchases = purchases.getOrDefault(username, new ArrayList<>());

        for (PurchaseEntity purchaseEntity : userPurchases) {
            if (Objects.equals(purchaseEntity.listingId(), listingId)) return true;
        }

        return false;
    }
}
