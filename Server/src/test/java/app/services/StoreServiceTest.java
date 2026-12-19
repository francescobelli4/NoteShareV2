package app.services;

import app.daos.listing.ListingFileDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.wallet.WalletDAO;
import app.entities.StoreListingEntity;
import app.exceptions.StoreServiceException;
import app.network.Session;
import app.network.UserNotifier;
import dtos.*;
import errors.CreateListingError;
import errors.StoreServiceError;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import permissions.Role;
import utils.ListingQueryOrder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StoreServiceTest {

    private static StoreDAO mockedStoreDAO;
    private static ListingFileDAO mockedListingFileDAO;
    private static WalletDAO mockedWalletDAO;
    private static PurchaseDAO purchaseDAO;
    private static StoreService storeService;
    private static UserNotifier userNotifier;

    @BeforeAll
    static void beforeAll() {
        mockedStoreDAO = mock(StoreDAO.class);
        mockedListingFileDAO = mock(ListingFileDAO.class);
        mockedWalletDAO = mock(WalletDAO.class);
        purchaseDAO = mock(PurchaseDAO.class);
        userNotifier = mock(UserNotifier.class);
        storeService = new StoreService(mockedStoreDAO, mockedListingFileDAO, mockedWalletDAO, purchaseDAO, userNotifier);
    }

    @Test
    void allowSaveListing() throws StoreServiceException {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testName",
                100,
                "testDescription"
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        ArgumentCaptor<StoreListingEntity> captor = ArgumentCaptor.forClass(StoreListingEntity.class);
        when(mockedStoreDAO.addPendingListing(captor.capture())).thenReturn(true);

        assertInstanceOf(CreateListingResponseDTO.class, storeService.allowSaveListing(createListingRequestDTO, userSession));

        StoreListingEntity capturedEnt = captor.getValue();
        assertEquals("testName", capturedEnt.name());
        assertEquals("testUsername", capturedEnt.sellerUsername());
        assertEquals("testDescription", capturedEnt.description());
        assertEquals(100, capturedEnt.price());
    }

    @Test
    void allowSaveListing_NotLoggedIn() {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testName",
                100,
                "testDescription"
        );

        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.allowSaveListing(createListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void allowSaveListing_CantSellNotes() {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testName",
                100,
                "testDescription"
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.TEACHER);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.allowSaveListing(createListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_SELL_NOTES, e.getStoreError());
    }

    @Test
    void allowSaveListing_NameError() {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testNameeeeeeeeeeeeeeeeeeeeeeee",
                100,
                "testDescription"
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.allowSaveListing(createListingRequestDTO, userSession));
        assertEquals(CreateListingError.NAME_TOO_LONG, e.getStoreError());
    }

    @Test
    void allowSaveListing_PriceError() {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testName",
                99999999,
                "testDescription"
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.allowSaveListing(createListingRequestDTO, userSession));
        assertEquals(CreateListingError.PRICE_TOO_HIGH, e.getStoreError());
    }

    @Test
    void allowSaveListing_PendingListingAlreadyExists() {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(
                1L,
                "testName",
                100,
                "testDescription"
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        ArgumentCaptor<StoreListingEntity> captor = ArgumentCaptor.forClass(StoreListingEntity.class);
        when(mockedStoreDAO.addPendingListing(captor.capture())).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.allowSaveListing(createListingRequestDTO, userSession));
        assertEquals(StoreServiceError.PENDING_LISTING_ALREADY_EXISTS, e.getStoreError());
    }

    @Test
    void performSaveListing() throws StoreServiceException {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity pending = new StoreListingEntity(
                "testId",
                "testName",
                "testUsername",
                "testDescription",
                100,
                4,
                4
        );
        when(mockedStoreDAO.findPendingListingById("testId")).thenReturn(pending);

        when(mockedStoreDAO.savePendingListing("testId")).thenReturn(true);

        when(mockedListingFileDAO.saveListingFile(anyString(), any())).thenReturn(true);

        UploadListingFileResponseDTO resp = assertInstanceOf(UploadListingFileResponseDTO.class, storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(1L, resp.requestId());
    }

    @Test
    void performSaveListing_NotLoggedIn() {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performSaveListing_NotAllowed() {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.MODERATOR);

        StoreListingEntity pending = new StoreListingEntity(
                "testId",
                "testName",
                "testUsername",
                "testDescription",
                100,
                4,
                4
        );
        when(mockedStoreDAO.findPendingListingById("testId")).thenReturn(pending);

        when(mockedStoreDAO.savePendingListing("testId")).thenReturn(true);

        when(mockedListingFileDAO.saveListingFile(anyString(), any())).thenReturn(true);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_UPLOAD_NOTES, e.getStoreError());
    }

    @Test
    void performSaveListing_DifferentUser() {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity pending = new StoreListingEntity(
                "testId",
                "testName",
                "fonehwoigwei",
                "testDescription",
                100,
                4,
                4
        );
        when(mockedStoreDAO.findPendingListingById("testId")).thenReturn(pending);

        when(mockedStoreDAO.savePendingListing("testId")).thenReturn(true);

        when(mockedListingFileDAO.saveListingFile(anyString(), any())).thenReturn(true);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(StoreServiceError.PENDING_LISTING_NOT_FOUND, e.getStoreError());
    }

    @Test
    void performSaveListing_NullPending() {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedStoreDAO.findPendingListingById("testId")).thenReturn(null);

        when(mockedStoreDAO.savePendingListing("testId")).thenReturn(true);

        when(mockedListingFileDAO.saveListingFile(anyString(), any())).thenReturn(true);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(StoreServiceError.PENDING_LISTING_NOT_FOUND, e.getStoreError());
    }

    @Test
    void performSaveListing_FailureSavingNote() {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(
                1L,
                "testId",
                new byte[2]
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity pending = new StoreListingEntity(
                "testId",
                "testName",
                "testUsername",
                "testDescription",
                100,
                4,
                4
        );
        when(mockedStoreDAO.findPendingListingById("testId")).thenReturn(pending);

        when(mockedStoreDAO.savePendingListing("testId")).thenReturn(true);

        when(mockedListingFileDAO.saveListingFile(anyString(), any())).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performSaveListing(uploadListingFileRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_SAVING_FILE, e.getStoreError());
        verify(mockedStoreDAO).deleteListing(anyString());
    }

    @Test
    void performListingQuery() throws StoreServiceException {

        QueryListingsRequestDTO queryListingsRequestDTO = new QueryListingsRequestDTO(
                1L,
                "testName",
                "testUsername",
                ListingQueryOrder.BY_AVERAGE_RATING_DOWN
        );

        Session userSession = new Session();
        userSession.logIn("testUsername", Role.STUDENT);
        List<StoreListingEntity> listings = new ArrayList<>();
        listings.add(new StoreListingEntity(
                "testId",
                "testName",
                "testUsername",
                "testDescription",
                100,
                4,
                4
        ));

        when(mockedStoreDAO.queryListings(anyString(), anyString(), any())).thenReturn(listings);

        QueryListingsResponseDTO resp = assertInstanceOf(QueryListingsResponseDTO.class, storeService.performListingQuery(queryListingsRequestDTO, userSession));
        assertEquals(1, resp.listings().size());
        assertEquals("testId", resp.listings().getFirst().id());
        assertEquals("testName", resp.listings().getFirst().name());
        assertEquals("testUsername", resp.listings().getFirst().sellerUsername());
        assertEquals("testDescription", resp.listings().getFirst().description());
        assertEquals(100, resp.listings().getFirst().price());
        assertEquals(4, resp.listings().getFirst().ratingsNumber());
        assertEquals(1, resp.listings().getFirst().ratingAverage());
    }

    @Test
    void performListingQuery_NotLoggedIn() {

        QueryListingsRequestDTO queryListingsRequestDTO = new QueryListingsRequestDTO(
                1L,
                "testName",
                "testUsername",
                ListingQueryOrder.BY_AVERAGE_RATING_DOWN
        );

        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performListingQuery(queryListingsRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performDeleteListing() throws StoreServiceException {
        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedStoreDAO.deleteListing("testId")).thenReturn(true);

        DeleteListingResponseDTO resp = assertInstanceOf(DeleteListingResponseDTO.class, storeService.performDeleteListing(deleteListingRequestDTO, userSession));
        assertEquals(1L, resp.requestId());
        assertEquals("testId", resp.listingId());
    }

    @Test
    void performDeleteListing_NotLoggedIn() {
        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performDeleteListing(deleteListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performDeleteListing_NotAllowed() {
        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.MODERATOR);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performDeleteListing(deleteListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_UPLOAD_NOTES, e.getStoreError());
    }

    @Test
    void performDeleteListing_ListingNotFound() {
        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedStoreDAO.deleteListing("testId")).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performDeleteListing(deleteListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_NOT_FOUND, e.getStoreError());
    }
}