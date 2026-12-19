package app.daos.wallet;

import app.entities.WalletEntity;
import app.services.WalletService;

import java.util.HashMap;
import java.util.Map;

public class DemoWalletDAO implements WalletDAO {

    private final Map<String, WalletEntity> wallets = new HashMap<>();

    @Override
    public WalletEntity setBalance(String username, int balance) {

        WalletEntity oldWallet = getWallet(username);
        if (oldWallet == null) return null;

        WalletEntity newWallet = oldWallet.updateBalance(balance);
        wallets.put(oldWallet.username(), newWallet);

        return newWallet;
    }

    @Override
    public WalletEntity addAmount(String username, int amount) {

        int oldBalance = getBalance(username);
        if (oldBalance == -1) return null;

        return setBalance(username, oldBalance + amount);
    }

    @Override
    public WalletEntity removeAmount(String username, int amount) {

        int oldBalance = getBalance(username);
        if (oldBalance == -1) return null;

        return setBalance(username, oldBalance - amount);
    }

    @Override
    public boolean transfer(String fromUsername, String toUsername, int amount) {

        WalletEntity fromWallet = removeAmount(fromUsername, amount);
        WalletEntity toWallet = addAmount(toUsername, amount);

        return fromWallet != null && toWallet != null;
    }

    @Override
    public int getBalance(String username) {
        WalletEntity walletEntity = wallets.get(username);

        if (walletEntity == null) return -1;
        return walletEntity.balance();
    }

    @Override
    public boolean save(WalletEntity walletEntity) {
        return wallets.putIfAbsent(walletEntity.username(), walletEntity) == null;
    }

    private WalletEntity getWallet(String username) {
        return wallets.get(username);
    }

    public Map<String, WalletEntity> getWallets() {
        return wallets;
    }
}
