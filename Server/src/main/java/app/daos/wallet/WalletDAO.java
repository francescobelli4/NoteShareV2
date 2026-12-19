package app.daos.wallet;

import app.entities.WalletEntity;

public interface WalletDAO {

    WalletEntity setBalance(String username, int balance);
    WalletEntity addAmount(String username, int amount);
    WalletEntity removeAmount(String username, int amount);
    boolean transfer(String fromUsername, String toUsername, int amount);
    boolean save(WalletEntity walletEntity);
    int getBalance(String username);
}