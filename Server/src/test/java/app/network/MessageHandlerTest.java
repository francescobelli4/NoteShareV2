package app.network;

import app.exceptions.AuthServiceException;
import app.exceptions.ProfileServiceException;
import app.exceptions.StoreServiceException;
import app.services.AuthService;
import app.services.Services;
import app.services.StoreService;
import app.services.WalletService;
import dtos.*;
import errors.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import permissions.Role;
import utils.ListingQueryOrder;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class MessageHandlerTest {

    private static AuthService authService;
    private static WalletService walletService;
    private static StoreService storeService;
    private static Session session;
    private static MessageHandler messageHandler;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        walletService = mock(WalletService.class);
        storeService = mock(StoreService.class);
        Services services = new Services(authService, walletService, storeService);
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
}