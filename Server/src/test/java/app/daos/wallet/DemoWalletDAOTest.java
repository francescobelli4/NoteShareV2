package app.daos.wallet;

import app.entities.WalletEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoWalletDAOTest {

    private DemoWalletDAO demoWalletDAO;
    private WalletEntity testWallet;

    @BeforeEach
    void setUp() {
        demoWalletDAO = new DemoWalletDAO();
        testWallet = new WalletEntity(
                "username",
                100
        );
        demoWalletDAO.save(testWallet);
    }

    @Test
    void updateWalletBalance() {
        testWallet = demoWalletDAO.setBalance("username", 50);
        assertEquals(50, testWallet.balance());
        assertEquals(50, demoWalletDAO.getBalance(testWallet.username()));
    }

    @Test
    void getWalletBalanceByUsername_Fail() {
        assertEquals(-1, demoWalletDAO.getBalance("pippo"));
    }

    @Test
    void saveWallet() {
        WalletEntity newWallet = new WalletEntity("pluto", 10);

        assertFalse(demoWalletDAO.save(testWallet));
        assertTrue(demoWalletDAO.save(newWallet));
        assertTrue(demoWalletDAO.getWallets().containsKey(newWallet.username()));
    }

    @Test
    void addAmount() {
        WalletEntity newWallet = assertInstanceOf(WalletEntity.class, demoWalletDAO.addAmount("username", 5));
        assertEquals(105, newWallet.balance());
        assertEquals(newWallet, demoWalletDAO.getWallets().get("username"));
    }

    @Test
    void addAmount_Fail() {
        assertNull(demoWalletDAO.addAmount("test", 5));
    }

    @Test
    void removeAmount() {
        WalletEntity newWallet = assertInstanceOf(WalletEntity.class, demoWalletDAO.removeAmount("username", 5));
        assertEquals(95, newWallet.balance());
        assertEquals(newWallet, demoWalletDAO.getWallets().get("username"));
    }

    @Test
    void removeAmount_Fail() {
        assertNull(demoWalletDAO.removeAmount("test", 5));
    }

    @Test
    void transfer() {
        demoWalletDAO.save(new WalletEntity("test", 50));

        assertTrue(demoWalletDAO.transfer("username", "test", 10));
        assertEquals(90, demoWalletDAO.getBalance("username"));
        assertEquals(60, demoWalletDAO.getBalance("test"));
    }
}