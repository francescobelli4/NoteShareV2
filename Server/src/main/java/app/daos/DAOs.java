package app.daos;

import app.daos.classes.ClassesDAO;
import app.daos.listing.ListingFileDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.user.UserDAO;
import app.daos.wallet.WalletDAO;

import java.util.Objects;

public record DAOs(UserDAO userDAO, WalletDAO walletDAO, StoreDAO storeDAO, ListingFileDAO listingFileDAO, PurchaseDAO purchaseDAO, ClassesDAO classesDAO) {

    public DAOs {
        Objects.requireNonNull(userDAO);
        Objects.requireNonNull(walletDAO);
        Objects.requireNonNull(storeDAO);
        Objects.requireNonNull(listingFileDAO);
        Objects.requireNonNull(purchaseDAO);
        Objects.requireNonNull(classesDAO);
    }
}
