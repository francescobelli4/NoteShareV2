package app.models.storemodel;

import app.entities.StoreListingEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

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

    @BeforeAll
    static void beforeAll() {
        storeModelListener = mock(StoreModelListener.class);
        storeModel.addListener(storeModelListener);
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
    void deleteListing() {
        List<StoreListingEntity> list = new ArrayList<>();
        list.add(storeListingEntity);

        storeModel.setMyListings(list);
        storeModel.deleteListing("testId");
        assertEquals(0, storeModel.getMyListings().size());
    }
}