package app.daos.store;

import app.entities.StoreListingEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    void findListingById() {
        assertTrue(demoStoreDAO.saveListing(testStoreListingEntity));
        assertEquals(testStoreListingEntity, demoStoreDAO.findListingById("testId"));
    }

    @Test
    void findListingById_NotFound() {
        assertNull(demoStoreDAO.findListingById("testId"));
    }

    @Test
    void findPendingListingById() {
        assertTrue(demoStoreDAO.addPendingListing(testStoreListingEntity));
        assertEquals(testStoreListingEntity, demoStoreDAO.findPendingListingById("testId"));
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
        assertNull(demoStoreDAO.findListingById("testId"));
    }
}