package app.network;

import app.exceptions.*;
import app.services.*;
import dtos.*;
import errors.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import permissions.Role;
import utils.ListingQueryOrder;
import utils.ReportReason;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class MessageHandlerTest {

    private static AuthService authService;
    private static WalletService walletService;
    private static StoreService storeService;
    private static ModerationService moderationService;
    private static ClassesService classesService;
    private static Session session;
    private static MessageHandler messageHandler;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        walletService = mock(WalletService.class);
        storeService = mock(StoreService.class);
        moderationService = mock(ModerationService.class);
        classesService = mock(ClassesService.class);
        Services services = new Services(authService, walletService, storeService, moderationService, classesService);
        session = new Session();

        messageHandler = new MessageHandler(services);
    }

    @Test
    void handleMessage_WrongMessage() {
        ErrorResponseDTO loginRequestDTO = new ErrorResponseDTO(1L, PasswordError.TOO_SHORT);

        Response resp = messageHandler.handleMessage(loginRequestDTO, session);
        assertNull(resp);
    }

    @Test
    void handleMessage_LoginReq() throws AuthServiceException {

        LoginRequestDTO loginRequestDTO = new LoginRequestDTO(1L, "username", "password");
        when(authService.performLogin(loginRequestDTO, session)).thenReturn(new LoginResponseDTO(
                1L,
                "username",
                Role.STUDENT,
                "token"
        ));

        Response resp = messageHandler.handleMessage(loginRequestDTO, session);

        verify(authService).performLogin(loginRequestDTO, session);
        assertInstanceOf(LoginResponseDTO.class, resp);
    }

    @Test
    void handleMessage_LoginReqError() throws AuthServiceException {

        LoginRequestDTO loginRequestDTO = new LoginRequestDTO(1L, "username", "password");
        when(authService.performLogin(loginRequestDTO, session)).thenThrow(new AuthServiceException(
                PasswordError.TOO_SHORT
        ));

        Response resp = messageHandler.handleMessage(loginRequestDTO, session);

        verify(authService).performLogin(loginRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_RegisterReq() throws AuthServiceException, ProfileServiceException {

        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO(1L, "username", "password", Role.STUDENT);
        when(authService.performRegister(registerRequestDTO, session)).thenReturn(new RegisterResponseDTO(
                1L,
                "username",
                Role.STUDENT,
                "token"
        ));

        Response resp = messageHandler.handleMessage(registerRequestDTO, session);

        verify(authService).performRegister(registerRequestDTO, session);
        assertInstanceOf(RegisterResponseDTO.class, resp);
    }

    @Test
    void handleMessage_RegisterReqError() throws AuthServiceException, ProfileServiceException {

        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO(1L, "username", "password", Role.STUDENT);
        when(authService.performRegister(registerRequestDTO, session)).thenThrow(new AuthServiceException(
                AuthServiceError.WRONG_PASSWORD
        ));

        Response resp = messageHandler.handleMessage(registerRequestDTO, session);

        verify(authService).performRegister(registerRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_LoginUsingTokenReq() throws AuthServiceException {

        LoginUsingTokenRequestDTO loginUsingTokenRequestDTO = new LoginUsingTokenRequestDTO(1L, "token");
        when(authService.performLoginUsingToken(loginUsingTokenRequestDTO, session)).thenReturn(new LoginUsingTokenResponseDTO(
                1L,
                "username",
                Role.STUDENT,
                "token"
        ));

        Response resp = messageHandler.handleMessage(loginUsingTokenRequestDTO, session);

        verify(authService).performLoginUsingToken(loginUsingTokenRequestDTO, session);
        assertInstanceOf(LoginUsingTokenResponseDTO.class, resp);
    }

    @Test
    void handleMessage_LoginUsingTokenReqError() throws AuthServiceException {

        LoginUsingTokenRequestDTO loginUsingTokenRequestDTO = new LoginUsingTokenRequestDTO(1L, "token");
        when(authService.performLoginUsingToken(loginUsingTokenRequestDTO, session)).thenThrow(new AuthServiceException(AuthServiceError.WRONG_PASSWORD));

        Response resp = messageHandler.handleMessage(loginUsingTokenRequestDTO, session);

        verify(authService).performLoginUsingToken(loginUsingTokenRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetWalletBalance() throws ProfileServiceException {

        GetWalletBalanceRequestDTO getWalletBalanceRequestDTO = new GetWalletBalanceRequestDTO(1L);

        when(walletService.getWalletBalance(getWalletBalanceRequestDTO, session)).thenReturn(new GetWalletBalanceResponseDTO(1L, 100));

        Response resp = messageHandler.handleMessage(getWalletBalanceRequestDTO, session);

        verify(walletService).getWalletBalance(getWalletBalanceRequestDTO, session);
        assertInstanceOf(GetWalletBalanceResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetWalletBalanceError() throws ProfileServiceException {

        GetWalletBalanceRequestDTO getWalletBalanceRequestDTO = new GetWalletBalanceRequestDTO(1L);

        when(walletService.getWalletBalance(getWalletBalanceRequestDTO, session)).thenThrow(new ProfileServiceException(WalletServiceError.COULD_NOT_GET_BALANCE));

        Response resp = messageHandler.handleMessage(getWalletBalanceRequestDTO, session);

        verify(walletService).getWalletBalance(getWalletBalanceRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_CreateListing() throws StoreServiceException {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(1L, "testName", 100, "testDescription");

        when(storeService.allowSaveListing(createListingRequestDTO, session)).thenReturn(new CreateListingResponseDTO(1L, "testId"));

        Response resp = messageHandler.handleMessage(createListingRequestDTO, session);

        verify(storeService).allowSaveListing(createListingRequestDTO, session);
        assertInstanceOf(CreateListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_CreateListingError() throws StoreServiceException {

        CreateListingRequestDTO createListingRequestDTO = new CreateListingRequestDTO(1L, "testName", 100, "testDescription");

        when(storeService.allowSaveListing(createListingRequestDTO, session)).thenThrow(new StoreServiceException(CreateListingError.NOT_A_NOTE));

        Response resp = messageHandler.handleMessage(createListingRequestDTO, session);

        verify(storeService).allowSaveListing(createListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_UploadListingFile() throws StoreServiceException {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(1L, "testId", new byte[1]);

        when(storeService.performSaveListing(uploadListingFileRequestDTO, session)).thenReturn(new UploadListingFileResponseDTO(1L));

        Response resp = messageHandler.handleMessage(uploadListingFileRequestDTO, session);

        verify(storeService).performSaveListing(uploadListingFileRequestDTO, session);
        assertInstanceOf(UploadListingFileResponseDTO.class, resp);
    }

    @Test
    void handleMessage_UploadListingFileError() throws StoreServiceException {

        UploadListingFileRequestDTO uploadListingFileRequestDTO = new UploadListingFileRequestDTO(1L, "testId", new byte[1]);

        when(storeService.performSaveListing(uploadListingFileRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_SAVING_FILE));

        Response resp = messageHandler.handleMessage(uploadListingFileRequestDTO, session);

        verify(storeService).performSaveListing(uploadListingFileRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryListings() throws StoreServiceException {

        QueryListingsRequestDTO queryListingsRequestDTO = new QueryListingsRequestDTO(1L, "testName", "", ListingQueryOrder.BY_AVERAGE_RATING_DOWN);

        when(storeService.performListingQuery(queryListingsRequestDTO, session)).thenReturn(new QueryListingsResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(queryListingsRequestDTO, session);

        verify(storeService).performListingQuery(queryListingsRequestDTO, session);
        assertInstanceOf(QueryListingsResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryListingsError() throws StoreServiceException {

        QueryListingsRequestDTO queryListingsRequestDTO = new QueryListingsRequestDTO(1L, "testName", "", ListingQueryOrder.BY_AVERAGE_RATING_DOWN);

        when(storeService.performListingQuery(queryListingsRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.LISTING_NOT_FOUND));

        Response resp = messageHandler.handleMessage(queryListingsRequestDTO, session);

        verify(storeService).performListingQuery(queryListingsRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteListing() throws StoreServiceException {

        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");

        when(storeService.performDeleteListing(deleteListingRequestDTO, session)).thenReturn(new DeleteListingResponseDTO(1L, "testId"));

        Response resp = messageHandler.handleMessage(deleteListingRequestDTO, session);

        verify(storeService).performDeleteListing(deleteListingRequestDTO, session);
        assertInstanceOf(DeleteListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteListingError() throws StoreServiceException {

        DeleteListingRequestDTO deleteListingRequestDTO = new DeleteListingRequestDTO(1L, "testId");

        when(storeService.performDeleteListing(deleteListingRequestDTO, session)).thenThrow(new StoreServiceException(DeleteListingError.NOT_A_LISTING));

        Response resp = messageHandler.handleMessage(deleteListingRequestDTO, session);

        verify(storeService).performDeleteListing(deleteListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_BuyListing() throws StoreServiceException, ProfileServiceException {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");

        when(storeService.performBuyListing(buyListingRequestDTO, session)).thenReturn(new BuyListingResponseDTO(1L, "testId"));

        Response resp = messageHandler.handleMessage(buyListingRequestDTO, session);

        verify(storeService).performBuyListing(buyListingRequestDTO, session);
        assertInstanceOf(BuyListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_BuyListingError() throws StoreServiceException, ProfileServiceException {

        BuyListingRequestDTO buyListingRequestDTO = new BuyListingRequestDTO(1L, "testId");

        when(storeService.performBuyListing(buyListingRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING));

        Response resp = messageHandler.handleMessage(buyListingRequestDTO, session);

        verify(storeService).performBuyListing(buyListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetBoughtNotes() throws StoreServiceException {

        GetBoughtNotesRequestDTO getBoughtNotesRequestDTO = new GetBoughtNotesRequestDTO(1L);

        when(storeService.performGetBoughtNotes(getBoughtNotesRequestDTO, session)).thenReturn(new GetBoughtNotesResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(getBoughtNotesRequestDTO, session);

        verify(storeService).performGetBoughtNotes(getBoughtNotesRequestDTO, session);
        assertInstanceOf(GetBoughtNotesResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetBoughtNotesError() throws StoreServiceException {

        GetBoughtNotesRequestDTO getBoughtNotesRequestDTO = new GetBoughtNotesRequestDTO(1L);

        when(storeService.performGetBoughtNotes(getBoughtNotesRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING));

        Response resp = messageHandler.handleMessage(getBoughtNotesRequestDTO, session);

        verify(storeService).performGetBoughtNotes(getBoughtNotesRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ReportListing() throws StoreServiceException {

        ReportListingRequestDTO getReportListingRequestDTO = new ReportListingRequestDTO(1L, "listingId", ReportReason.NOT_AS_DESCRIBED);

        when(storeService.performReportListing(getReportListingRequestDTO, session)).thenReturn(new ReportListingResponseDTO(1L, "listingId"));

        Response resp = messageHandler.handleMessage(getReportListingRequestDTO, session);

        verify(storeService).performReportListing(getReportListingRequestDTO, session);
        assertInstanceOf(ReportListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ReportListingError() throws StoreServiceException {

        ReportListingRequestDTO getReportListingRequestDTO = new ReportListingRequestDTO(1L, "listingId", ReportReason.NOT_AS_DESCRIBED);

        when(storeService.performReportListing(getReportListingRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING));

        Response resp = messageHandler.handleMessage(getReportListingRequestDTO, session);

        verify(storeService).performReportListing(getReportListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ReviewListing() throws StoreServiceException {

        ReviewListingRequestDTO getReviewListingRequestDTO = new ReviewListingRequestDTO(1L, "listingId", 3);

        when(storeService.performReviewListing(getReviewListingRequestDTO, session)).thenReturn(new ReviewListingResponseDTO(1L, "listingId"));

        Response resp = messageHandler.handleMessage(getReviewListingRequestDTO, session);

        verify(storeService).performReviewListing(getReviewListingRequestDTO, session);
        assertInstanceOf(ReviewListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ReviewListingError() throws StoreServiceException {

        ReviewListingRequestDTO getReviewListingRequestDTO = new ReviewListingRequestDTO(1L, "listingId", 3);

        when(storeService.performReviewListing(getReviewListingRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING));

        Response resp = messageHandler.handleMessage(getReviewListingRequestDTO, session);

        verify(storeService).performReviewListing(getReviewListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetBoughtNoteFile() throws StoreServiceException {

        GetBoughtNoteFileRequestDTO getGetBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "listingId");

        when(storeService.performGetBoughtNoteFile(getGetBoughtNoteFileRequestDTO, session)).thenReturn(new GetBoughtNoteFileResponseDTO(1L, "listingId", new byte[3]));

        Response resp = messageHandler.handleMessage(getGetBoughtNoteFileRequestDTO, session);

        verify(storeService).performGetBoughtNoteFile(getGetBoughtNoteFileRequestDTO, session);
        assertInstanceOf(GetBoughtNoteFileResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetBoughtNoteFileError() throws StoreServiceException {

        GetBoughtNoteFileRequestDTO getGetBoughtNoteFileRequestDTO = new GetBoughtNoteFileRequestDTO(1L, "listingId");

        when(storeService.performGetBoughtNoteFile(getGetBoughtNoteFileRequestDTO, session)).thenThrow(new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING));

        Response resp = messageHandler.handleMessage(getGetBoughtNoteFileRequestDTO, session);

        verify(storeService).performGetBoughtNoteFile(getGetBoughtNoteFileRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_Logout() throws AuthServiceException {

        LogoutRequestDTO getLogoutRequestDTO = new LogoutRequestDTO(1L);

        when(authService.performLogout(getLogoutRequestDTO, session)).thenReturn(new LogoutResponseDTO(1L));

        Response resp = messageHandler.handleMessage(getLogoutRequestDTO, session);

        verify(authService).performLogout(getLogoutRequestDTO, session);
        assertInstanceOf(LogoutResponseDTO.class, resp);
    }

    @Test
    void handleMessage_LogoutError() throws AuthServiceException {

        LogoutRequestDTO getLogoutRequestDTO = new LogoutRequestDTO(1L);

        when(authService.performLogout(getLogoutRequestDTO, session)).thenThrow(new AuthServiceException(AuthServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(getLogoutRequestDTO, session);

        verify(authService).performLogout(getLogoutRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ChangeUserRole() throws ModerationServiceException {

        ChangeUserRoleRequestDTO getChangeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "username", Role.MODERATOR);

        when(moderationService.performChangeUserRole(getChangeUserRoleRequestDTO, session)).thenReturn(new ChangeUserRoleResponseDTO(1L));

        Response resp = messageHandler.handleMessage(getChangeUserRoleRequestDTO, session);

        verify(moderationService).performChangeUserRole(getChangeUserRoleRequestDTO, session);
        assertInstanceOf(ChangeUserRoleResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ChangeUserRoleError() throws ModerationServiceException {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "username", Role.MODERATOR);

        when(moderationService.performChangeUserRole(changeUserRoleRequestDTO, session)).thenThrow(new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(changeUserRoleRequestDTO, session);

        verify(moderationService).performChangeUserRole(changeUserRoleRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryUsers() throws ModerationServiceException {

        QueryUsersRequestDTO queryUsersRequestDTO = new QueryUsersRequestDTO(1L, null);

        when(moderationService.performQueryUsers(queryUsersRequestDTO, session)).thenReturn(new QueryUsersResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(queryUsersRequestDTO, session);

        verify(moderationService).performQueryUsers(queryUsersRequestDTO, session);
        assertInstanceOf(QueryUsersResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryUsersError() throws ModerationServiceException {

        QueryUsersRequestDTO queryUsersRequestDTO = new QueryUsersRequestDTO(1L, null);

        when(moderationService.performQueryUsers(queryUsersRequestDTO, session)).thenThrow(new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(queryUsersRequestDTO, session);

        verify(moderationService).performQueryUsers(queryUsersRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryReportedListings() throws ModerationServiceException {

        QueryReportedListingsRequestDTO queryReportedListingsRequestDTO = new QueryReportedListingsRequestDTO(1L, null);

        when(moderationService.performQueryReportedListings(queryReportedListingsRequestDTO, session)).thenReturn(new QueryReportedListingsResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(queryReportedListingsRequestDTO, session);

        verify(moderationService).performQueryReportedListings(queryReportedListingsRequestDTO, session);
        assertInstanceOf(QueryReportedListingsResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QueryReportedListingsError() throws ModerationServiceException {

        QueryReportedListingsRequestDTO queryReportedListingsRequestDTO = new QueryReportedListingsRequestDTO(1L, null);

        when(moderationService.performQueryReportedListings(queryReportedListingsRequestDTO, session)).thenThrow(new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(queryReportedListingsRequestDTO, session);

        verify(moderationService).performQueryReportedListings(queryReportedListingsRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ModeratorDeleteListing() throws ModerationServiceException {

        ModeratorDeleteListingRequestDTO moderatorDeleteListingRequestDTO = new ModeratorDeleteListingRequestDTO(1L, "listingId");

        when(moderationService.performModeratorDeleteListing(moderatorDeleteListingRequestDTO, session)).thenReturn(new ModeratorDeleteListingResponseDTO(1L));

        Response resp = messageHandler.handleMessage(moderatorDeleteListingRequestDTO, session);

        verify(moderationService).performModeratorDeleteListing(moderatorDeleteListingRequestDTO, session);
        assertInstanceOf(ModeratorDeleteListingResponseDTO.class, resp);
    }

    @Test
    void handleMessage_ModeratorDeleteListingError() throws ModerationServiceException {

        ModeratorDeleteListingRequestDTO moderatorDeleteListingRequestDTO = new ModeratorDeleteListingRequestDTO(1L, "listingId");

        when(moderationService.performModeratorDeleteListing(moderatorDeleteListingRequestDTO, session)).thenThrow(new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(moderatorDeleteListingRequestDTO, session);

        verify(moderationService).performModeratorDeleteListing(moderatorDeleteListingRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_CreateClass() throws ClassesServiceException {

        CreateClassRequestDTO createClassRequestDTO = new CreateClassRequestDTO(1L, "className");

        when(classesService.performCreateClass(createClassRequestDTO, session)).thenReturn(new CreateClassResponseDTO(1L, "id"));

        Response resp = messageHandler.handleMessage(createClassRequestDTO, session);

        verify(classesService).performCreateClass(createClassRequestDTO, session);
        assertInstanceOf(CreateClassResponseDTO.class, resp);
    }

    @Test
    void handleMessage_CreateClassError() throws ClassesServiceException {

        CreateClassRequestDTO createClassRequestDTO = new CreateClassRequestDTO(1L, "className");

        when(classesService.performCreateClass(createClassRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(createClassRequestDTO, session);

        verify(classesService).performCreateClass(createClassRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetCreatedClasses() throws ClassesServiceException {

        GetCreatedClassesRequestDTO getCreatedClassesRequestDTO = new GetCreatedClassesRequestDTO(1L);

        when(classesService.performGetCreatedClasses(getCreatedClassesRequestDTO, session)).thenReturn(new GetCreatedClassesResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(getCreatedClassesRequestDTO, session);

        verify(classesService).performGetCreatedClasses(getCreatedClassesRequestDTO, session);
        assertInstanceOf(GetCreatedClassesResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetCreatedClassesError() throws ClassesServiceException {

        GetCreatedClassesRequestDTO getCreatedClassesRequestDTO = new GetCreatedClassesRequestDTO(1L);

        when(classesService.performGetCreatedClasses(getCreatedClassesRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(getCreatedClassesRequestDTO, session);

        verify(classesService).performGetCreatedClasses(getCreatedClassesRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteClass() throws ClassesServiceException {

        DeleteClassRequestDTO deleteClassRequestDTO = new DeleteClassRequestDTO(1L, "classId");

        when(classesService.performDeleteClass(deleteClassRequestDTO, session)).thenReturn(new DeleteClassResponseDTO(1L));

        Response resp = messageHandler.handleMessage(deleteClassRequestDTO, session);

        verify(classesService).performDeleteClass(deleteClassRequestDTO, session);
        assertInstanceOf(DeleteClassResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteClassError() throws ClassesServiceException {

        DeleteClassRequestDTO deleteClassRequestDTO = new DeleteClassRequestDTO(1L, "classId");

        when(classesService.performDeleteClass(deleteClassRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(deleteClassRequestDTO, session);

        verify(classesService).performDeleteClass(deleteClassRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetClassData() throws ClassesServiceException {

        GetClassDataRequestDTO getClassDataRequestDTO = new GetClassDataRequestDTO(1L, "className");

        when(classesService.performGetClassData(getClassDataRequestDTO, session)).thenReturn(new GetClassDataResponseDTO(1L, mock(ClassDTO.class), new ArrayList<>()));

        Response resp = messageHandler.handleMessage(getClassDataRequestDTO, session);

        verify(classesService).performGetClassData(getClassDataRequestDTO, session);
        assertInstanceOf(GetClassDataResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetClassDataError() throws ClassesServiceException {

        GetClassDataRequestDTO getClassDataRequestDTO = new GetClassDataRequestDTO(1L, "className");

        when(classesService.performGetClassData(getClassDataRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(getClassDataRequestDTO, session);

        verify(classesService).performGetClassData(getClassDataRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_AddClassNote() throws ClassesServiceException {

        AddClassNoteRequestDTO addClassNoteRequestDTO = new AddClassNoteRequestDTO(1L, "classId", "note", new byte[1]);

        when(classesService.performAddClassNote(addClassNoteRequestDTO, session)).thenReturn(new AddClassNoteResponseDTO(1L));

        Response resp = messageHandler.handleMessage(addClassNoteRequestDTO, session);

        verify(classesService).performAddClassNote(addClassNoteRequestDTO, session);
        assertInstanceOf(AddClassNoteResponseDTO.class, resp);
    }

    @Test
    void handleMessage_AddClassNoteError() throws ClassesServiceException {

        AddClassNoteRequestDTO addClassNoteRequestDTO = new AddClassNoteRequestDTO(1L, "classId", "note", new byte[1]);

        when(classesService.performAddClassNote(addClassNoteRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(addClassNoteRequestDTO, session);

        verify(classesService).performAddClassNote(addClassNoteRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteClassNote() throws ClassesServiceException {

        DeleteClassNoteRequestDTO deleteClassNoteRequestDTO = new DeleteClassNoteRequestDTO(1L, "classId", "note");

        when(classesService.performDeleteClassNote(deleteClassNoteRequestDTO, session)).thenReturn(new DeleteClassNoteResponseDTO(1L));

        Response resp = messageHandler.handleMessage(deleteClassNoteRequestDTO, session);

        verify(classesService).performDeleteClassNote(deleteClassNoteRequestDTO, session);
        assertInstanceOf(DeleteClassNoteResponseDTO.class, resp);
    }

    @Test
    void handleMessage_DeleteClassNoteError() throws ClassesServiceException {

        DeleteClassNoteRequestDTO deleteClassNoteRequestDTO = new DeleteClassNoteRequestDTO(1L, "classId", "note");

        when(classesService.performDeleteClassNote(deleteClassNoteRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(deleteClassNoteRequestDTO, session);

        verify(classesService).performDeleteClassNote(deleteClassNoteRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetClassNoteFile() throws ClassesServiceException {

        GetClassNoteFileRequestDTO getClassNoteFileRequestDTO = new GetClassNoteFileRequestDTO(1L, "classId", "note");

        when(classesService.performGetClassNoteFile(getClassNoteFileRequestDTO, session)).thenReturn(new GetClassNoteFileResponseDTO(1L, new byte[1]));

        Response resp = messageHandler.handleMessage(getClassNoteFileRequestDTO, session);

        verify(classesService).performGetClassNoteFile(getClassNoteFileRequestDTO, session);
        assertInstanceOf(GetClassNoteFileResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetClassNoteFileError() throws ClassesServiceException {

        GetClassNoteFileRequestDTO getClassNoteFileRequestDTO = new GetClassNoteFileRequestDTO(1L, "classId", "note");

        when(classesService.performGetClassNoteFile(getClassNoteFileRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(getClassNoteFileRequestDTO, session);

        verify(classesService).performGetClassNoteFile(getClassNoteFileRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_JoinClass() throws ClassesServiceException {

        JoinClassRequestDTO joinClassRequestDTO = new JoinClassRequestDTO(1L, "classId");

        when(classesService.performJoinClass(joinClassRequestDTO, session)).thenReturn(new JoinClassResponseDTO(1L));

        Response resp = messageHandler.handleMessage(joinClassRequestDTO, session);

        verify(classesService).performJoinClass(joinClassRequestDTO, session);
        assertInstanceOf(JoinClassResponseDTO.class, resp);
    }

    @Test
    void handleMessage_JoinClassError() throws ClassesServiceException {

        JoinClassRequestDTO joinClassRequestDTO = new JoinClassRequestDTO(1L, "classId");

        when(classesService.performJoinClass(joinClassRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(joinClassRequestDTO, session);

        verify(classesService).performJoinClass(joinClassRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetJoinedClasses() throws ClassesServiceException {

        GetJoinedClassesRequestDTO getJoinedClassesRequestDTO = new GetJoinedClassesRequestDTO(1L);

        when(classesService.performGetJoinedClasses(getJoinedClassesRequestDTO, session)).thenReturn(new GetJoinedClassesResponseDTO(1L, new ArrayList<>()));

        Response resp = messageHandler.handleMessage(getJoinedClassesRequestDTO, session);

        verify(classesService).performGetJoinedClasses(getJoinedClassesRequestDTO, session);
        assertInstanceOf(GetJoinedClassesResponseDTO.class, resp);
    }

    @Test
    void handleMessage_GetJoinedClassesError() throws ClassesServiceException {

        GetJoinedClassesRequestDTO getJoinedClassesRequestDTO = new GetJoinedClassesRequestDTO(1L);

        when(classesService.performGetJoinedClasses(getJoinedClassesRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(getJoinedClassesRequestDTO, session);

        verify(classesService).performGetJoinedClasses(getJoinedClassesRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QuitClass() throws ClassesServiceException {

        QuitClassRequestDTO quitClassRequestDTO = new QuitClassRequestDTO(1L, "classId");

        when(classesService.performQuitClass(quitClassRequestDTO, session)).thenReturn(new QuitClassResponseDTO(1L));

        Response resp = messageHandler.handleMessage(quitClassRequestDTO, session);

        verify(classesService).performQuitClass(quitClassRequestDTO, session);
        assertInstanceOf(QuitClassResponseDTO.class, resp);
    }

    @Test
    void handleMessage_QuitClassError() throws ClassesServiceException {

        QuitClassRequestDTO quitClassRequestDTO = new QuitClassRequestDTO(1L, "classId");

        when(classesService.performQuitClass(quitClassRequestDTO, session)).thenThrow(new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN));

        Response resp = messageHandler.handleMessage(quitClassRequestDTO, session);

        verify(classesService).performQuitClass(quitClassRequestDTO, session);
        assertInstanceOf(ErrorResponseDTO.class, resp);
    }
}