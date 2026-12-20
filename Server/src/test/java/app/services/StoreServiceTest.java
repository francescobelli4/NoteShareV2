package app.services;

import app.daos.listing.ListingFileDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.wallet.WalletDAO;
import app.entities.PurchaseEntity;
import app.entities.StoreListingEntity;
import app.exceptions.ProfileServiceException;
import app.exceptions.StoreServiceException;
import app.network.Session;
import app.network.UserNotifier;
import dtos.*;
import errors.CreateListingError;
import errors.StoreServiceError;
import errors.WalletServiceError;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import permissions.Role;
import utils.ListingQueryOrder;
import utils.ReportReason;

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

    @Test
    void performGetBoughtNoteFile() throws StoreServiceException {
        GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        PurchaseEntity purchase = new PurchaseEntity("testUsername", "testId", 5);
        when(purchaseDAO.getPurchase("testUsername", "testId")).thenReturn(purchase);

        when(mockedListingFileDAO.load("testId")).thenReturn(new byte[2]);

        GetBoughtNoteFileResponseDTO response = assertInstanceOf(GetBoughtNoteFileResponseDTO.class, storeService.performGetBoughtNoteFile(getBoughtNoteFileRequestDTO, userSession));
        assertEquals("testId", response.listingId());
    }

    @Test
    void performGetBoughtNoteFile_NotLoggedIn() {
        GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "testId");
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNoteFile(getBoughtNoteFileRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performGetBoughtNoteFile_UserCanNotBuyNotes() {
        GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.MODERATOR);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNoteFile(getBoughtNoteFileRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_BUY_NOTES, e.getStoreError());
    }

    @Test
    void performGetBoughtNoteFile_UserDidNotBuyThisListing() {
        GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(purchaseDAO.getPurchase(userSession.getUsername(), "testId")).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNoteFile(getBoughtNoteFileRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_DID_NOT_BUY_THIS_LISTING, e.getStoreError());
    }

    @Test
    void performGetBoughtNoteFile_FailureLoadingFile() {
        GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        PurchaseEntity purchase = new PurchaseEntity("testUsername", "testId", 5);
        when(purchaseDAO.getPurchase("testUsername", "testId")).thenReturn(purchase);

        when(mockedListingFileDAO.load("testId")).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNoteFile(getBoughtNoteFileRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_LOADING_FILE, e.getStoreError());
    }

    @Test
    void performReportListing() throws StoreServiceException {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.report(userSession.getUsername(), storeListing.id(), ReportReason.NOT_AS_DESCRIBED)).thenReturn(true);
        when(mockedStoreDAO.reportListing(storeListing.id(), ReportReason.NOT_AS_DESCRIBED)).thenReturn(true);

        ReportListingResponseDTO response = assertInstanceOf(ReportListingResponseDTO.class, storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(storeListing.id(), response.listingId());
    }

    @Test
    void performReportListing_NotLoggedIn() {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performReportListing_ListingNotFound() {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedStoreDAO.findListingById("testId")).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_NOT_FOUND, e.getStoreError());
    }

    @Test
    void performReportListing_ListingDeleted() {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0, true, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_DELETED, e.getStoreError());
    }

    @Test
    void performReportListing_FailureReportingListing() {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.report(userSession.getUsername(), storeListing.id(), ReportReason.NOT_AS_DESCRIBED)).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_REPORTING_LISTING, e.getStoreError());
    }

    @Test
    void performReportListing_FailureReportingListing2() {
        ReportListingRequestDTO reportListingRequestDTO = new ReportListingRequestDTO(1L, "testId", ReportReason.NOT_AS_DESCRIBED);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.report(userSession.getUsername(), storeListing.id(), ReportReason.NOT_AS_DESCRIBED)).thenReturn(true);
        when(mockedStoreDAO.reportListing(storeListing.id(), ReportReason.NOT_AS_DESCRIBED)).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReportListing(reportListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_REPORTING_LISTING, e.getStoreError());
    }

    @Test
    void performReviewListing() throws StoreServiceException {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.rate(userSession.getUsername(), storeListing.id(), 2)).thenReturn(true);
        when(mockedStoreDAO.reviewListing(storeListing.id(), 2)).thenReturn(true);

        ReviewListingResponseDTO response = assertInstanceOf(ReviewListingResponseDTO.class, storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(storeListing.id(), response.listingId());
    }

    @Test
    void performReviewListing_NotLoggedIn() {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performReviewListing_ListingNotFound() {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedStoreDAO.findListingById("testId")).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_NOT_FOUND, e.getStoreError());
    }

    @Test
    void performReviewListing_ListingDeleted() {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0, true, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_DELETED, e.getStoreError());
    }

    @Test
    void performReviewListing_FailureReviewingListing() {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.rate(userSession.getUsername(), storeListing.id(), 2)).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_REVIEWING_LISTING, e.getStoreError());
    }

    @Test
    void performReviewListing_FailureReviewingListing2() {
        ReviewListingRequestDTO reviewListingRequestDTO = new ReviewListingRequestDTO(1L, "testId", 2);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        StoreListingEntity storeListing = new StoreListingEntity("testId", "name", "sellerUsername", "description", 5, 0, 0);
        when(mockedStoreDAO.findListingById(storeListing.id())).thenReturn(storeListing);

        when(purchaseDAO.rate(userSession.getUsername(), storeListing.id(), 2)).thenReturn(true);
        when(mockedStoreDAO.reviewListing(storeListing.id(), 2)).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performReviewListing(reviewListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_REVIEWING_LISTING, e.getStoreError());
    }

    @Test
    void performBuyListing() throws ProfileServiceException, StoreServiceException {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(100);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(100);

        when(purchaseDAO.hasPurchased(userSession.getUsername(), buyingListing.id())).thenReturn(false);

        when(purchaseDAO.register(any())).thenReturn(true);

        when(mockedWalletDAO.transfer(userSession.getUsername(), buyingListing.sellerUsername(), buyingListing.price())).thenReturn(true);

        BuyListingResponseDTO response = assertInstanceOf(BuyListingResponseDTO.class, storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(buyListingRequestDTO.listingId(), response.listingId());

        verify(userNotifier, times(2)).notifyUser(anyString(), any());
    }

    @Test
    void performBuyListing_NotLoggedIn() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performBuyListing_UserCanNotBuyNotes() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.MODERATOR);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_BUY_NOTES, e.getStoreError());
    }

    @Test
    void performBuyListing_FailureLoadingFile() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_LOADING_FILE, e.getStoreError());
    }

    @Test
    void performBuyListing_ListingNotFound() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(null);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.LISTING_NOT_FOUND, e.getStoreError());
    }

    @Test
    void performBuyListing_CanNotBuyYourNote() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "testUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.CAN_NOT_BUY_YOUR_NOTE, e.getStoreError());
    }

    @Test
    void performBuyListing_CouldNotGetBalanceBuyer() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(-1);

        ProfileServiceException e = assertThrows(ProfileServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(WalletServiceError.COULD_NOT_GET_BALANCE, e.getProfileError());
    }

    @Test
    void performBuyListing_CouldNotGetBalanceSeller() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(100);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(-1);

        ProfileServiceException e = assertThrows(ProfileServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(WalletServiceError.COULD_NOT_GET_BALANCE, e.getProfileError());
    }

    @Test
    void performBuyListing_UserHasNotEnoughCoins() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(1);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(100);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_HAS_NOT_ENOUGH_COINS, e.getStoreError());
    }

    @Test
    void performBuyListing_UserAlreadyBoughtThisNote() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(100);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(100);

        when(purchaseDAO.hasPurchased(userSession.getUsername(), buyingListing.id())).thenReturn(true);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_ALREADY_BOUGHT_THIS_NOTE, e.getStoreError());
    }

    @Test
    void performBuyListing_FailureBuyingListing() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(100);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(100);

        when(purchaseDAO.hasPurchased(userSession.getUsername(), buyingListing.id())).thenReturn(false);

        when(purchaseDAO.register(any())).thenReturn(false);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(StoreServiceError.FAILURE_BUYING_LISTING, e.getStoreError());
    }

    @Test
    void performBuyListing_CouldNotGetBalance() {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        when(mockedListingFileDAO.load(buyListingRequestDTO.listingId())).thenReturn(new byte[1]);

        StoreListingEntity buyingListing = new StoreListingEntity(
                buyListingRequestDTO.listingId(),
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(buyingListing.id())).thenReturn(buyingListing);

        when(mockedWalletDAO.getBalance(userSession.getUsername())).thenReturn(100);
        when(mockedWalletDAO.getBalance(buyingListing.sellerUsername())).thenReturn(100);

        when(purchaseDAO.hasPurchased(userSession.getUsername(), buyingListing.id())).thenReturn(false);

        when(purchaseDAO.register(any())).thenReturn(true);

        when(mockedWalletDAO.transfer(userSession.getUsername(), buyingListing.sellerUsername(), buyingListing.price())).thenReturn(false);

        ProfileServiceException e = assertThrows(ProfileServiceException.class, () -> storeService.performBuyListing(buyListingRequestDTO, userSession));
        assertEquals(WalletServiceError.COULD_NOT_GET_BALANCE, e.getProfileError());

        verify(purchaseDAO).delete(anyString(), anyString());
    }

    @Test
    void performGetBoughtNotes() throws StoreServiceException {

        GetBoughtNotesRequestDTO getBoughtNotesRequestDTO = new GetBoughtNotesRequestDTO(1L);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.STUDENT);

        PurchaseEntity purchaseEntity = new PurchaseEntity(
                userSession.getUsername(),
                "listingId",
                5
        );
        when(purchaseDAO.getUserPurchases(userSession.getUsername())).thenReturn(List.of(purchaseEntity));

        StoreListingEntity associatedListing = new StoreListingEntity(
                "listingId",
                "name",
                "sellerUsername",
                "desc",
                5,
                1,
                1
        );
        when(mockedStoreDAO.findListingById(associatedListing.id())).thenReturn(associatedListing);

        GetBoughtNotesResponseDTO response = assertInstanceOf(GetBoughtNotesResponseDTO.class, storeService.performGetBoughtNotes(getBoughtNotesRequestDTO, userSession));
        assertEquals(getBoughtNotesRequestDTO.requestId(), response.requestId());

        assertEquals(1, response.notes().size());
        BoughtNoteDTO boughtNoteDTO = response.notes().getFirst();
        assertEquals(associatedListing.id(), boughtNoteDTO.listingId());
        assertEquals(associatedListing.name(), boughtNoteDTO.listingName());
        assertEquals(associatedListing.sellerUsername(), boughtNoteDTO.sellerUsername());
        assertEquals(associatedListing.price(), boughtNoteDTO.price());
        assertEquals(purchaseEntity.date(), boughtNoteDTO.date());
    }

    @Test
    void performGetBoughtNotes_NotLoggedIn() {
        GetBoughtNotesRequestDTO getBoughtNotesRequestDTO = new GetBoughtNotesRequestDTO(1L);
        Session userSession = new Session();

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNotes(getBoughtNotesRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_NOT_LOGGED_IN, e.getStoreError());
    }

    @Test
    void performGetBoughtNotes_UserCanNotBuyNotes() {
        GetBoughtNotesRequestDTO getBoughtNotesRequestDTO = new GetBoughtNotesRequestDTO(1L);
        Session userSession = new Session();

        userSession.logIn("testUsername", Role.MODERATOR);

        StoreServiceException e = assertThrows(StoreServiceException.class, () -> storeService.performGetBoughtNotes(getBoughtNotesRequestDTO, userSession));
        assertEquals(StoreServiceError.USER_CAN_NOT_BUY_NOTES, e.getStoreError());
    }
}