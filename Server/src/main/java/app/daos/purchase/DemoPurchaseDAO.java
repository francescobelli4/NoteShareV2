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
    public boolean hasPurchased(String username, String listingId) {

        List<PurchaseEntity> userPurchases = get(username);

        for (PurchaseEntity purchaseEntity : userPurchases) {
            if (Objects.equals(purchaseEntity.listingId(), listingId)) return true;
        }

        return false;
    }

    @Override
    public List<PurchaseEntity> get(String username) {
        return List.copyOf(purchases.getOrDefault(username, new ArrayList<>()));
    }
}
