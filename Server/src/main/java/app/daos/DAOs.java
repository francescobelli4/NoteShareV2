package app.daos;

import app.daos.classes.ClassesDAO;
import app.daos.classnotes.ClassNotesDAO;
import app.daos.files.FilesDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.user.UserDAO;
import app.daos.wallet.WalletDAO;

import java.util.Objects;

public record DAOs(UserDAO userDAO, WalletDAO walletDAO, StoreDAO storeDAO, FilesDAO filesDAO, PurchaseDAO purchaseDAO, ClassesDAO classesDAO, ClassNotesDAO classNotesDAO) {

    public DAOs {
        Objects.requireNonNull(userDAO);
        Objects.requireNonNull(walletDAO);
        Objects.requireNonNull(storeDAO);
        Objects.requireNonNull(filesDAO);
        Objects.requireNonNull(purchaseDAO);
        Objects.requireNonNull(classesDAO);
        Objects.requireNonNull(classNotesDAO);
    }
}
