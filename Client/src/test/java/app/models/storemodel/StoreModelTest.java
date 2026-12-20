package app.models.storemodel;

import app.entities.BoughtNoteEntity;
import app.entities.StoreListingEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class StoreModelTest {

    private static final StoreModel storeModel = new StoreModel();
    private static StoreModelListener storeModelListener;

    private final StoreListingEntity storeListingEntity = new StoreListingEntity(
            "testId",
            "testName",
            "testSeller",
            100,
            4,
            4,
            "testDescription"
    );

    private final BoughtNoteEntity boughtNoteEntity = new BoughtNoteEntity(
            "testId",
            "testName",
            "testSeller",
            100,
            Instant.now()
    );

    @BeforeAll
    static void beforeAll() {
        storeModelListener = mock(StoreModelListener.class);
        storeModel.addListener(storeModelListener);
    }

    @BeforeEach
    void setUp() {
        clearInvocations(storeModelListener);
    }

    @Test
    void setListings() {
        List<StoreListingEntity> list = new ArrayList<>();
        list.add(storeListingEntity);

        storeModel.setListings(list);
        assertEquals(1, storeModel.getListings().size());
        verify(storeModelListener).listingsUpdated();
    }

    @Test
    void setMyListings() {
        List<StoreListingEntity> list = new ArrayList<>();
        list.add(storeListingEntity);

        storeModel.setMyListings(list);
        assertEquals(1, storeModel.getMyListings().size());
        verify(storeModelListener).myListingsUpdated();
    }

    @Test
    void setBoughtNotes() {
        List<BoughtNoteEntity> list = new ArrayList<>();
        list.add(boughtNoteEntity);

        storeModel.setBoughtNotes(list);
        assertEquals(1, storeModel.getBoughtNotes().size());
        verify(storeModelListener).boughtNotesUpdated();
    }

    @Test
    void deleteListing() {
        List<StoreListingEntity> list = new ArrayList<>();
        list.add(storeListingEntity);

        storeModel.setMyListings(list);
        storeModel.deleteListing("testId");
        assertEquals(0, storeModel.getMyListings().size());
    }

    @Test
    void reset() {
        storeModel.reset();

        assertTrue(storeModel.getListings().isEmpty());
        assertTrue(storeModel.getMyListings().isEmpty());
        assertTrue(storeModel.getBoughtNotes().isEmpty());
    }
}