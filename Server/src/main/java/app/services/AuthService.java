package app.services;

import app.daos.user.UserDAO;
import app.daos.wallet.WalletDAO;
import app.entities.UserEntity;
import app.entities.WalletEntity;
import app.exceptions.AuthServiceException;
import app.exceptions.ProfileServiceException;
import app.network.Session;
import dtos.*;
import errors.AuthServiceError;
import errors.PasswordError;
import errors.UsernameError;
import errors.WalletServiceError;
import permissions.Permission;
import permissions.Role;
import utils.AuthRules;
import utils.Hashing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO;
    private final WalletDAO walletDAO;

    public AuthService(UserDAO userDAO, WalletDAO walletDAO) {
        this.userDAO = userDAO;
        this.walletDAO = walletDAO;
    }

    /**
     * This function should actually register a new user. It's reasonable that this function also checks again the
     * username, password and the role.
     * This function also creates the UserEntity that will be saved by the UserDAO.
     * @param registerRequestDTO the received DTO
     * @return the response that will be sent to the client. It will be a RegisterResponseDTO in case of success.
     *         In case of failure, a AuthServiceException(AuthServiceError) is thrown and the MessageHandler should
     *         manage it by creating a ErrorResponseDTO that will be sent to the client.
     * @throws AuthServiceException an exception that specifies the failure cause.
     */
    public Response performRegister(RegisterRequestDTO registerRequestDTO, Session userSession) throws AuthServiceException, ProfileServiceException {

        Optional<UsernameError> usernameError = AuthRules.isUsernameValid(registerRequestDTO.username());
        if (usernameError.isPresent()) {
            throw new AuthServiceException(usernameError.get());
        }

        Optional<PasswordError> passwordError = AuthRules.isPasswordValid(registerRequestDTO.password());
        if (passwordError.isPresent()) {
            throw new AuthServiceException(passwordError.get());
        }

        if (registerRequestDTO.role() == Role.MODERATOR) {
            throw new AuthServiceException(AuthServiceError.INVALID_ROLE);
        }

        String token = java.util.UUID.randomUUID().toString();

        UserEntity entity = new UserEntity(
                registerRequestDTO.username(),
                Hashing.hashString(registerRequestDTO.password()),
                registerRequestDTO.role(),
                token
                );

        if (!userDAO.saveUser(entity)) {
            throw new AuthServiceException(AuthServiceError.USERNAME_TAKEN);
        }

        if (entity.role().hasPermission(Permission.USE_COINS)) {

            WalletEntity walletEntity = new WalletEntity(entity.username(), 100);
            if (!walletDAO.save(walletEntity)) throw new ProfileServiceException(WalletServiceError.WALLET_ALREADY_EXISTS);
        }

        userSession.logIn(registerRequestDTO.username(), registerRequestDTO.role());
        return new RegisterResponseDTO(registerRequestDTO.requestId(), registerRequestDTO.username(), registerRequestDTO.role(), token);
    }

    /**
     * This function should find a user that matches the credentials in LoginRequestDTO.
     * In case of wrong credentials, AuthServiceException is launched.
     * In case of successful login, it returns a LoginResponseDTO to notify the user about the successful login.
     * @param loginRequestDTO the received dto
     * @return a response that has to be sent to the user
     * @throws AuthServiceException an exception that specifies the failure cause.
     */
    public Response performLogin(LoginRequestDTO loginRequestDTO, Session userSession) throws AuthServiceException {

        UserEntity foundUser = userDAO.findUserByUsername(loginRequestDTO.username());

        if (foundUser == null) {
            throw new AuthServiceException(AuthServiceError.USER_NOT_FOUND);
        }

        if (!Hashing.verifyHash(loginRequestDTO.password(), foundUser.hashedPassword())) {
            throw new AuthServiceException(AuthServiceError.WRONG_PASSWORD);
        }

        // Updating the token :D
        String token = java.util.UUID.randomUUID().toString();
        foundUser = userDAO.updateUserToken(foundUser, token);

        userSession.logIn(loginRequestDTO.username(), foundUser.role());

        return new LoginResponseDTO(loginRequestDTO.requestId(), loginRequestDTO.username(), foundUser.role(), token);
    }

    /**
     * This function should log in a user using his access token
     * @param loginUsingTokenRequestDTO the user data
     * @return a response that has to be sent to the user
     */
    public Response performLoginUsingToken(LoginUsingTokenRequestDTO loginUsingTokenRequestDTO, Session userSession) throws AuthServiceException {

        UserEntity foundUser = loginUsingTokenRequestDTO.token() != null ? userDAO.findUserByToken(loginUsingTokenRequestDTO.token()) : null;

        if (foundUser == null) throw new AuthServiceException(AuthServiceError.USER_NOT_FOUND);

        String token = java.util.UUID.randomUUID().toString();
        foundUser = userDAO.updateUserToken(foundUser, token);

        userSession.logIn(foundUser.username(), foundUser.role());

        return new LoginUsingTokenResponseDTO(loginUsingTokenRequestDTO.requestId(), foundUser.username(), foundUser.role(), token);
    }

    public Response performLogout(LogoutRequestDTO logoutRequestDTO, Session userSession) throws AuthServiceException {
        // A client that is logging out should not react to those errors anyway
        if (!userSession.isLoggedIn() || !userDAO.clearUserToken(userSession.getUsername())) throw new AuthServiceException(AuthServiceError.USER_NOT_LOGGED_IN);

        userSession.logOut();

        return new LogoutResponseDTO(logoutRequestDTO.requestId());
    }
}
