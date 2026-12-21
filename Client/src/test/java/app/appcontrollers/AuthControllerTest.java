package app.appcontrollers;

import app.beans.LoginBean;
import app.beans.LoginUsingTokenBean;
import app.beans.RegisterBean;
import app.exceptions.AuthException;
import app.models.explorermodel.ExplorerModel;
import app.models.usermodel.UserModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.AuthServiceError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import permissions.Role;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private UserModel userModel;
    private AuthController authController;
    private ExplorerModel explorerModel;

    @BeforeEach
    void setUp() {
        userModel = mock(UserModel.class);
        explorerModel = mock(ExplorerModel.class);
        authController = new AuthController(userModel);
    }

    @Test
    void performLogin_Success() {

        LoginBean loginBean = new LoginBean("username", "password");
        LoginResponseDTO response = new LoginResponseDTO(123L, "username", Role.STUDENT, "abc");

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            // We want ConnectionManager.sendAsync to return a "fake" future that is already completed. In this way,
            // authController.performLogin receives this future as response.
            mockedCM.when(() -> ConnectionManager.sendAsync(any(LoginRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> _ = authController.performLogin(loginBean);

            verify(userModel, times(1)).logIn("username", Role.STUDENT);
        }
    }

    @Test
    void performLogin_LoginFailed() {

        LoginBean loginBean = new LoginBean("username", "password");
        ErrorResponseDTO response = new ErrorResponseDTO(123L, AuthServiceError.USERNAME_TAKEN);

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            // We want ConnectionManager.sendAsync to return a "fake" future that is already completed. In this way,
            // authController.performLogin receives this future as response.
            mockedCM.when(() -> ConnectionManager.sendAsync(any(LoginRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> resp = authController.performLogin(loginBean);

            verify(userModel, times(0)).logIn("username", Role.STUDENT);

            resp.exceptionally(ex -> {
                assertInstanceOf(AuthException.class, ex.getCause());
                return null;
            }).join();
        }
    }

    @Test
    void performRegister_Success() {

        RegisterBean registerBean = new RegisterBean("username", "password", Role.STUDENT);
        RegisterResponseDTO response = new RegisterResponseDTO(123L, "username", Role.STUDENT, "abc");

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            // We want ConnectionManager.sendAsync to return a "fake" future that is already completed. In this way,
            // authController.performRegister receives this future as response.
            mockedCM.when(() -> ConnectionManager.sendAsync(any(RegisterRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> _ = authController.performRegister(registerBean);

            verify(userModel, times(1)).logIn("username", Role.STUDENT);
        }
    }

    @Test
    void performRegister_RegisterFailed() {

        RegisterBean registerBean = new RegisterBean("username", "password", Role.STUDENT);
        ErrorResponseDTO response = new ErrorResponseDTO(123L, AuthServiceError.USERNAME_TAKEN);

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            // We want ConnectionManager.sendAsync to return a "fake" future that is already completed. In this way,
            // authController.performLogin receives this future as response.
            mockedCM.when(() -> ConnectionManager.sendAsync(any(RegisterRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            CompletableFuture<Void> resp = authController.performRegister(registerBean);

            verify(userModel, times(0)).logIn("username", Role.STUDENT);

            resp.exceptionally(ex -> {
                assertInstanceOf(AuthException.class, ex.getCause());
                return null;
            }).join();
        }
    }

    @Test
    void performLoginUsingToken_Success() {

        LoginUsingTokenBean loginBean = new LoginUsingTokenBean("token");
        LoginUsingTokenResponseDTO response = new LoginUsingTokenResponseDTO(123L, "username", Role.STUDENT, "abc");

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            // We want ConnectionManager.sendAsync to return a "fake" future that is already completed. In this way,
            // authController.performLoginUsingToken receives this future as response.
            mockedCM.when(() -> ConnectionManager.sendAsync(any(LoginUsingTokenRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            authController.performLoginUsingToken(loginBean);

            verify(userModel, times(1)).logIn("username", Role.STUDENT);
        }
    }

    @Test
    void performLogout() {

        LogoutResponseDTO response = new LogoutResponseDTO(123L);

        // Mocking the connection manager and crafting a mocked response
        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            // Returning the right requestId
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(123L);

            mockedCM.when(() -> ConnectionManager.sendAsync(any(LogoutRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            authController.performLogout();

            verify(userModel, times(1)).logOut();
        }
    }
}