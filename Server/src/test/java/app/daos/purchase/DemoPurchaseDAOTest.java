package app.daos.purchase;

import app.entities.PurchaseEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.ReportReason;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemoPurchaseDAOTest {

    private DemoPurchaseDAO demoPurchaseDAO;
    private final PurchaseEntity testPurchase = new PurchaseEntity(
            "username",
            "listingId",
            5
    );

    @BeforeEach
    void setUp() {
         demoPurchaseDAO = new DemoPurchaseDAO();
    }

    @Test
    void register() {
        assertTrue(demoPurchaseDAO.register(testPurchase));
    }

    @Test
    void register_AlreadyBought() {
        assertTrue(demoPurchaseDAO.register(testPurchase));
        assertFalse(demoPurchaseDAO.register(testPurchase));
    }

    @Test
    void delete() {
        demoPurchaseDAO.register(testPurchase);
        List<PurchaseEntity> userPurchases = demoPurchaseDAO.getUserPurchases("username");
        assertEquals(1, userPurchases.size());
        assertEquals(testPurchase, userPurchases.getFirst());

        assertTrue(demoPurchaseDAO.delete("username", "listingId"));
        assertEquals(0, demoPurchaseDAO.getUserPurchases("username").size());
    }

    @Test
    void delete_NoUserPurchases() {
        assertFalse(demoPurchaseDAO.delete("username", "listingId"));
    }

    @Test
    void delete_ListingIdNotFound() {
        demoPurchaseDAO.register(testPurchase);
        List<PurchaseEntity> userPurchases = demoPurchaseDAO.getUserPurchases("username");
        assertEquals(1, userPurchases.size());
        assertEquals(testPurchase, userPurchases.getFirst());

        assertFalse(demoPurchaseDAO.delete("username", "test"));
        assertEquals(1, demoPurchaseDAO.getUserPurchases("username").size());
    }

    @Test
    void rate() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.rate("username", "listingId", 3));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(3, purchaseEntity.rating());
    }

    @Test
    void rate_NotPurchased() {
        assertFalse(demoPurchaseDAO.rate("username", "listingId", 3));
    }

    @Test
    void rate_AlreadyRated() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.rate("username", "listingId", 3));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(3, purchaseEntity.rating());

        assertFalse(demoPurchaseDAO.rate("username", "listingId", 1));
    }

    @Test
    void clearRate() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.rate("username", "listingId", 3));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(3, purchaseEntity.rating());

        assertTrue(demoPurchaseDAO.clearRate("username", "listingId"));
        purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertNull(purchaseEntity.rating());
    }

    @Test
    void clearRate_NotPurchased() {
        assertFalse(demoPurchaseDAO.clearRate("username", "listingId"));
    }

    @Test
    void report() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.report("username", "listingId", ReportReason.NOT_AS_DESCRIBED));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(ReportReason.NOT_AS_DESCRIBED, purchaseEntity.reportReason());
    }

    @Test
    void report_NotPurchased() {
        assertFalse(demoPurchaseDAO.report("username", "listingId", ReportReason.NOT_AS_DESCRIBED));
    }

    @Test
    void report_AlreadyReported() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.report("username", "listingId", ReportReason.NOT_AS_DESCRIBED));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(ReportReason.NOT_AS_DESCRIBED, purchaseEntity.reportReason());

        assertFalse(demoPurchaseDAO.report("username", "listingId", ReportReason.NOT_AS_DESCRIBED));
    }

    @Test
    void clearReport() {
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.report("username", "listingId", ReportReason.NOT_AS_DESCRIBED));

        PurchaseEntity purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertEquals(ReportReason.NOT_AS_DESCRIBED, purchaseEntity.reportReason());

        assertTrue(demoPurchaseDAO.clearReport("username", "listingId"));
        purchaseEntity = demoPurchaseDAO.getPurchase("username", "listingId");
        assertNull(purchaseEntity.reportReason());
    }

    @Test
    void clearReport_NotPurchased() {
        assertFalse(demoPurchaseDAO.clearReport("username", "listingId"));
    }

    @Test
    void hasPurchased() {
        assertFalse(demoPurchaseDAO.hasPurchased("username", "listingId"));
        demoPurchaseDAO.register(testPurchase);
        assertTrue(demoPurchaseDAO.hasPurchased("username", "listingId"));
    }

    @Test
    void getUserPurchases() {
        assertEquals(0, demoPurchaseDAO.getUserPurchases("username").size());
        demoPurchaseDAO.register(testPurchase);
        assertEquals(1, demoPurchaseDAO.getUserPurchases("username").size());
    }

    @Test
    void getListingPurchases() {
        demoPurchaseDAO.register(testPurchase);

        List<PurchaseEntity> listingPurchases = demoPurchaseDAO.getListingPurchases(testPurchase.listingId());
        assertEquals(1, listingPurchases.size());
        assertEquals(testPurchase, listingPurchases.getFirst());
    }

    @Test
    void getPurchase() {
        assertNull(demoPurchaseDAO.getPurchase("username", "listingId"));
        demoPurchaseDAO.register(testPurchase);
        assertEquals(testPurchase, demoPurchaseDAO.getPurchase("username", "listingId"));
    }
}