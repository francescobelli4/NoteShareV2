package app.appcontrollers;

import app.beans.CreateListingBean;
import app.beans.QueryListingsBean;
import app.entities.*;
import app.entities.note.LocalNote;
import app.entities.note.NoteMetadata;
import app.exceptions.StoreException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.CreateListingError;
import errors.DeleteListingError;
import errors.ReviewListingError;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import utils.ReportReason;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StoreControllerTest {

    private static StoreModel mockedStoreModel;
    private static ExplorerModel mockedExplorerModel;
    private static UserModel mockedUserModel;
    private static StoreController storeController;

    @BeforeAll
    static void beforeAll() {
        mockedStoreModel = mock(StoreModel.class);
        mockedExplorerModel = mock(ExplorerModel.class);
        mockedUserModel = mock(UserModel.class);

        storeController = new StoreController(mockedStoreModel, mockedExplorerModel, mockedUserModel);
    }

    @BeforeEach
    void setUp() {
        clearInvocations(mockedExplorerModel);
        when(mockedExplorerModel.getMode()).thenReturn(ExplorerMode.STORE);
    }

    @Test
    void performQueryListings() {

        QueryListingsBean mockedBean = mock(QueryListingsBean.class);
        QueryListingsResponseDTO response = new QueryListingsResponseDTO(1L, new ArrayList<>());

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QueryListingsRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            storeController.performQueryListings(mockedBean);
            verify(mockedStoreModel).setListings(anyList());
            verify(mockedExplorerModel).setItems(anyList());
        }
    }

    @Test
    void performQueryMyListings() {

        when(mockedExplorerModel.getMode()).thenReturn(ExplorerMode.MY_LISTINGS);

        QueryListingsBean mockedBean = mock(QueryListingsBean.class);
        List<ListingDTO> list = new ArrayList<>();
        list.add(new ListingDTO("testId", "testName", "testSeller", 100, 4, 4, "testDescription", 0));
        QueryListingsResponseDTO response = new QueryListingsResponseDTO(1L, list);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QueryListingsRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            storeController.performQueryMyListings(mockedBean);

            // https://stackoverflow.com/questions/36253040/example-of-mockitos-argumentcaptor
            // ArgumentCaptor can capture the argument a function was called with
            ArgumentCaptor<List<StoreListingEntity>> captor = ArgumentCaptor.forClass(List.class);
            verify(mockedStoreModel).setMyListings(captor.capture());
            verify(mockedExplorerModel).setItems(captor.capture());

            List<StoreListingEntity> saved = captor.getValue();
            assertEquals(1, saved.size());

            StoreListingEntity entity = saved.getFirst();
            assertEquals("testId", entity.getId());
            assertEquals("testName", entity.getName());
            assertEquals("testSeller", entity.getSellerUsername());
            assertEquals(100, entity.getPrice());
            assertEquals(4, entity.getRatingsNumber());
            assertEquals(4, entity.getAverageRating());
            assertEquals("testDescription", entity.getDescription());
        }
    }

    @Test
    void performDeleteSelectedListing_NotAListing() {

        ExplorerItemEntity selectedItem = mock(LibraryNoteEntity.class);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        StoreException e = assertThrows(StoreException.class, () -> storeController.performDeleteSelectedListing());
        assertEquals(DeleteListingError.NOT_A_LISTING, e.getStoreError());
    }

    @Test
    void performDeleteSelectedListing() {

        when(mockedExplorerModel.getMode()).thenReturn(ExplorerMode.MY_LISTINGS);

        DeleteListingResponseDTO response = mock(DeleteListingResponseDTO.class);
        StoreListingEntity selectedItem = mock(StoreListingEntity.class);

        when(response.listingId()).thenReturn("testId");
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(selectedItem.getId()).thenReturn("testId");

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(DeleteListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            storeController.performDeleteSelectedListing();
            verify(mockedStoreModel).deleteListing(anyString());
            verify(mockedStoreModel).getMyListings();
            verify(mockedExplorerModel).setItems(anyList());
        }
    }

    @Test
    void performCreateListing_NotANote() {

        CreateListingBean createListingBean = new CreateListingBean("testName", 100, "testDesc");
        ExplorerItemEntity selectedItem = mock(LibraryFolderEntity.class);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);

            StoreException e = assertThrows(StoreException.class, () -> storeController.performCreateListing(createListingBean));
            assertEquals(CreateListingError.NOT_A_NOTE, e.getStoreError());
        }
    }

    // This is the best way I found to test performCreateListing and uploadListingFile... :(
    @Test
    void performCreateListing() {

        CreateListingResponseDTO response = new CreateListingResponseDTO(1L, "testId");
        UploadListingFileResponseDTO uploadResponse = new UploadListingFileResponseDTO(1L);

        CreateListingBean createListingBean = new CreateListingBean("testName", 100, "testDesc");

        LibraryNoteEntity selectedItem = mock(LibraryNoteEntity.class);
        NoteMetadata noteMetadata = new LocalNote("testPath");
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(selectedItem.getMetadata()).thenReturn(noteMetadata);

        try (
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class);
                MockedStatic<Files> mockedFiles = mockStatic(Files.class)
        ) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(CreateListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));
            mockedCM.when(() -> ConnectionManager.sendAsync(any(UploadListingFileRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(uploadResponse));

            byte[] file = {'%', 'P', 'D', 'F', 'x'};
            mockedFiles.when(() -> Files.readAllBytes(any(Path.class))).thenReturn(file);

            CompletableFuture<Void> r = storeController.performCreateListing(createListingBean);

            assertDoesNotThrow(r::join);
        }
    }

    @Test
    void performReviewSelectedListing() {

        ReviewListingResponseDTO response = mock(ReviewListingResponseDTO.class);
        BoughtNoteEntity selectedItem = new BoughtNoteEntity(
                "listingId",
                "name",
                "sellerUsername",
                5,
                Instant.now()
        );

        when(response.listingId()).thenReturn("testId");
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(ReviewListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> future = storeController.performReviewSelectedListing(2);
            assertDoesNotThrow(future::join);
        }
    }

    @Test
    void performReviewSelectedListing_NotABoughtNote() {

        StoreListingEntity selectedItem = mock(StoreListingEntity.class);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        StoreException e = assertThrows(StoreException.class, () -> storeController.performReviewSelectedListing(2));
        assertEquals(ReviewListingError.NOT_A_BOUGHT_NOTE, e.getStoreError());
    }

    @Test
    void performReportSelectedListing() {

        ReportListingResponseDTO response = mock(ReportListingResponseDTO.class);
        BoughtNoteEntity selectedItem = new BoughtNoteEntity(
                "listingId",
                "name",
                "sellerUsername",
                5,
                Instant.now()
        );

        when(response.listingId()).thenReturn("testId");
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(ReportListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> future = storeController.performReportSelectedListing(ReportReason.NOT_AS_DESCRIBED);
            assertDoesNotThrow(future::join);
        }
    }

    @Test
    void performReportSelectedListing_NotABoughtNote() {

        StoreListingEntity selectedItem = mock(StoreListingEntity.class);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        StoreException e = assertThrows(StoreException.class, () -> storeController.performReportSelectedListing(ReportReason.NOT_AS_DESCRIBED));
        assertEquals(ReviewListingError.NOT_A_BOUGHT_NOTE, e.getStoreError());
    }

    @Test
    void performBuyNote() {

        BuyListingResponseDTO response = mock(BuyListingResponseDTO.class);
        StoreListingEntity selectedItem = new StoreListingEntity(
                "listingId",
                "name",
                "sellerUsername",
                5,
                1,
                1,
                "dsadada adsad a"
        );

        when(response.listingId()).thenReturn("testId");
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(BuyListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> future = storeController.performBuyNote(selectedItem.getId());
            assertDoesNotThrow(future::join);
        }
    }

    @Test
    void performGetBoughtNotes() {

        when(mockedExplorerModel.getMode()).thenReturn(ExplorerMode.BOUGHT_NOTES);
        GetBoughtNotesResponseDTO response = new GetBoughtNotesResponseDTO(
                1L,
                List.of(new BoughtNoteDTO(
                        "listingId",
                        "name",
                        "sellerUsername",
                        5,
                        Instant.MAX
                ))
        );

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetBoughtNotesRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            storeController.performGetBoughtNotes();

            ArgumentCaptor<List<BoughtNoteEntity>> captor = ArgumentCaptor.forClass(List.class);
            verify(mockedStoreModel).setBoughtNotes(captor.capture());
            verify(mockedExplorerModel).setItems(captor.capture());

            List<BoughtNoteEntity> saved = captor.getValue();
            assertEquals(1, saved.size());

            BoughtNoteEntity entity = saved.getFirst();
            assertEquals("listingId", entity.getListingId());
            assertEquals("name", entity.getName());
            assertEquals("sellerUsername", entity.getSellerUsername());
            assertEquals(5, entity.getPrice());
            assertEquals(Instant.MAX, entity.getDate());
        }
    }
}