package app.daos.store;

import app.entities.StoreListingEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.ReportReason;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemoStoreDAOTest {

    private DemoStoreDAO demoStoreDAO;
    private final StoreListingEntity testStoreListingEntity = new StoreListingEntity(
            "testId",
            "testName",
            "testSeller",
            "testDescription",
            100,
            5,
            3
    );

    @BeforeEach
    void setUp() {
        demoStoreDAO = new DemoStoreDAO();
    }

    @Test
    void addPendingListing() {
        assertTrue(demoStoreDAO.addPendingListing(testStoreListingEntity));
        assertEquals(testStoreListingEntity, demoStoreDAO.findPendingListingById("testId"));
    }

    @Test
    void addPendingListing_AlreadyExists() {
        assertTrue(demoStoreDAO.addPendingListing(testStoreListingEntity));
        assertFalse(demoStoreDAO.addPendingListing(testStoreListingEntity));
    }

    @Test
    void saveListing() {
        assertTrue(demoStoreDAO.saveListing(testStoreListingEntity));
        assertEquals(testStoreListingEntity, demoStoreDAO.findListingById("testId"));
    }

    @Test
    void saveListing_AlreadyExists() {
        assertTrue(demoStoreDAO.saveListing(testStoreListingEntity));
        assertFalse(demoStoreDAO.saveListing(testStoreListingEntity));
    }

    @Test
    void savePendingListing() {
        assertTrue(demoStoreDAO.addPendingListing(testStoreListingEntity));
        assertTrue(demoStoreDAO.savePendingListing("testId"));
        assertNull(demoStoreDAO.findPendingListingById("testId"));
    }

    @Test
    void savePendingListing_ListingNotFound() {
        assertFalse(demoStoreDAO.savePendingListing("testId"));
    }

    @Test
    void findListingById_NotFound() {
        assertNull(demoStoreDAO.findListingById("testId"));
    }

    @Test
    void findPendingListingById_NotFound() {
        assertNull(demoStoreDAO.findPendingListingById("testId"));
    }

    @Test
    void deleteListing() {
        assertFalse(demoStoreDAO.deleteListing("testId"));
        assertTrue(demoStoreDAO.saveListing(testStoreListingEntity));
        assertTrue(demoStoreDAO.deleteListing("testId"));
        assertTrue(demoStoreDAO.findListingById("testId").deleted());
    }

    @Test
    void reviewListing() {
        demoStoreDAO.saveListing(testStoreListingEntity);

        assertTrue(demoStoreDAO.reviewListing("testId", 2));

        assertEquals(6, demoStoreDAO.findListingById("testId").ratingsNumber());
        assertEquals(5, demoStoreDAO.findListingById("testId").ratingsSum());
    }

    @Test
    void reviewListing_Fail() {
        demoStoreDAO.saveListing(testStoreListingEntity);

        assertFalse(demoStoreDAO.reviewListing("aasdasdad", 2));
    }

    @Test
    void reportListing() {
        demoStoreDAO.saveListing(testStoreListingEntity);

        assertTrue(demoStoreDAO.reportListing("testId", ReportReason.NOT_AS_DESCRIBED));

        assertEquals(1, demoStoreDAO.findListingById("testId").reports());
    }

    @Test
    void reportListing_Fail() {
        demoStoreDAO.saveListing(testStoreListingEntity);

        assertFalse(demoStoreDAO.reportListing("aasdasdad", ReportReason.NOT_AS_DESCRIBED));
    }

    @Test
    void queryReportedListings() {
        StoreListingEntity reportedListing = testStoreListingEntity.addReport();
        demoStoreDAO.saveListing(reportedListing);
        List<StoreListingEntity> reportedListings = demoStoreDAO.queryReportedListings(testStoreListingEntity.name());

        assertEquals(1, reportedListings.size());
        assertEquals(reportedListing, reportedListings.getFirst());
    }
}