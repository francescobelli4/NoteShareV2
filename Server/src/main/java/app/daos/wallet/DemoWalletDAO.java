package app.daos.wallet;

import app.entities.WalletEntity;

import java.util.HashMap;
import java.util.Map;

public class DemoWalletDAO implements WalletDAO {

    private final Map<String, WalletEntity> wallets = new HashMap<>();

    @Override
    public WalletEntity updateWalletBalanceForUsername(String username, int balance) {

        WalletEntity oldWallet = getWallet(username);
        if (oldWallet == null) return null;

        WalletEntity newWallet = oldWallet.updateBalance(balance);
        wallets.put(oldWallet.username(), newWallet);

        return newWallet;
    }

    @Override
    public int getWalletBalanceByUsername(String username) {
        WalletEntity walletEntity = wallets.get(username);

        if (walletEntity == null) return -1;
        return walletEntity.balance();
    }

    @Override
    public boolean saveWallet(WalletEntity walletEntity) {
        return wallets.putIfAbsent(walletEntity.username(), walletEntity) == null;
    }

    private WalletEntity getWallet(String username) {
        return wallets.get(username);
    }

    public Map<String, WalletEntity> getWallets() {
        return wallets;
    }
}
