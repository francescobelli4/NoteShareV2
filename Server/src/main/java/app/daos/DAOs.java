package app.daos;

import app.daos.store.StoreDAO;
import app.daos.user.UserDAO;
import app.daos.wallet.WalletDAO;

import java.util.Objects;

public record DAOs(UserDAO userDAO, WalletDAO walletDAO, StoreDAO storeDAO) {

    public DAOs {
        Objects.requireNonNull(userDAO);
        Objects.requireNonNull(walletDAO);
        Objects.requireNonNull(storeDAO);
    }
}
