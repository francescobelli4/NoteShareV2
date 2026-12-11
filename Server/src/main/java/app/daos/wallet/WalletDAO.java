package app.daos.wallet;

import app.entities.WalletEntity;

public interface WalletDAO {

    WalletEntity updateWalletBalanceForUsername(String username, int balance);

    boolean saveWallet(WalletEntity walletEntity);

    int getWalletBalanceByUsername(String username);
}