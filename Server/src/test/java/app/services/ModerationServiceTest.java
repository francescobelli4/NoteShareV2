package app.services;

import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.user.UserDAO;
import app.entities.UserEntity;
import app.exceptions.ModerationServiceException;
import app.network.NetworkUser;
import app.network.Session;
import app.network.UsersManager;
import dtos.ChangeUserRoleRequestDTO;
import dtos.ChangeUserRoleResponseDTO;
import dtos.QueryUsersRequestDTO;
import dtos.QueryUsersResponseDTO;
import errors.ModerationServiceError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import permissions.Role;
import utils.Hashing;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ModerationServiceTest {

    private UserDAO userDAO;
    private StoreDAO storeDAO;
    private PurchaseDAO purchaseDAO;
    private UsersManager usersManager;

    private ModerationService moderationService;

    @BeforeEach
    void setUp() {
        userDAO = mock(UserDAO.class);
        storeDAO = mock(StoreDAO.class);
        purchaseDAO = mock(PurchaseDAO.class);
        usersManager = mock(UsersManager.class);

        moderationService = new ModerationService(userDAO, storeDAO, purchaseDAO, usersManager);

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userDAO).saveUser(captor.capture());
        UserEntity moderator = captor.getValue();
        assertEquals("moderator", moderator.username());
        assertTrue(Hashing.verifyHash("moderator", moderator.hashedPassword()));
        assertEquals(Role.MODERATOR, moderator.role());
        assertNull(moderator.token());
    }

    @Test
    void performQueryUsers() throws ModerationServiceException {

        QueryUsersRequestDTO queryUsersRequestDTO = new QueryUsersRequestDTO(1L, "user");
        Session userSession = new Session();

        userSession.logIn("username", Role.MODERATOR);

        UserEntity user = new UserEntity("testUser", "password", Role.STUDENT, "token");
        when(userDAO.queryUsers(anyString())).thenReturn(List.of(user));

        QueryUsersResponseDTO resp = assertInstanceOf(QueryUsersResponseDTO.class, moderationService.performQueryUsers(queryUsersRequestDTO, userSession));
        assertEquals(queryUsersRequestDTO.requestId(), resp.requestId());
        assertEquals(1, resp.users().size());
        assertEquals(user.username(), resp.users().getFirst().username());
        assertEquals(user.role(), resp.users().getFirst().role());
    }

    @Test
    void performQueryUsers_UserNotLoggedIn() {

        QueryUsersRequestDTO queryUsersRequestDTO = new QueryUsersRequestDTO(1L, "user");
        Session userSession = new Session();

        ModerationServiceException resp = assertThrows(ModerationServiceException.class, () -> moderationService.performQueryUsers(queryUsersRequestDTO, userSession));
        assertEquals(ModerationServiceError.USER_NOT_LOGGED_IN, resp.getModerationError());
    }

    @Test
    void performQueryUsers_UserCanNotQueryUsers() {

        QueryUsersRequestDTO queryUsersRequestDTO = new QueryUsersRequestDTO(1L, "user");
        Session userSession = new Session();

        userSession.logIn("username", Role.STUDENT);

        ModerationServiceException resp = assertThrows(ModerationServiceException.class, () -> moderationService.performQueryUsers(queryUsersRequestDTO, userSession));
        assertEquals(ModerationServiceError.USER_CAN_NOT_QUERY_USERS, resp.getModerationError());
    }

    @Test
    void performChangeUserRole() throws ModerationServiceException {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        userSession.logIn("username", Role.MODERATOR);

        UserEntity oldUserEntity = new UserEntity(changeUserRoleRequestDTO.username(), "password", Role.STUDENT, "token");
        when(userDAO.findUserByUsername(changeUserRoleRequestDTO.username())).thenReturn(oldUserEntity);

        when(usersManager.getLoggedInUser(oldUserEntity.username())).thenReturn(null);

        UserEntity newUserEntity = new UserEntity(changeUserRoleRequestDTO.username(), "password", Role.MODERATOR, "token");
        when(userDAO.updateUserRole(oldUserEntity, changeUserRoleRequestDTO.newRole())).thenReturn(newUserEntity);

        ChangeUserRoleResponseDTO response = assertInstanceOf(ChangeUserRoleResponseDTO.class, moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(changeUserRoleRequestDTO.requestId(), response.requestId());
    }

    @Test
    void performChangeUserRole_UserNotLoggedIn() {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        ModerationServiceException e = assertThrows(ModerationServiceException.class, () -> moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(ModerationServiceError.USER_NOT_LOGGED_IN, e.getModerationError());
    }

    @Test
    void performChangeUserRole_UserCanNotEditUsers() {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        userSession.logIn("username", Role.STUDENT);

        ModerationServiceException e = assertThrows(ModerationServiceException.class, () -> moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(ModerationServiceError.USER_CAN_NOT_EDIT_USERS, e.getModerationError());
    }

    @Test
    void performChangeUserRole_UserNotFound() {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        userSession.logIn("username", Role.MODERATOR);

        when(userDAO.findUserByUsername(changeUserRoleRequestDTO.username())).thenReturn(null);

        ModerationServiceException e = assertThrows(ModerationServiceException.class, () -> moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(ModerationServiceError.USER_NOT_FOUND, e.getModerationError());
    }

    @Test
    void performChangeUserRole_TargetUserIsNotOffline() {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        userSession.logIn("username", Role.MODERATOR);

        UserEntity oldUserEntity = new UserEntity(changeUserRoleRequestDTO.username(), "password", Role.STUDENT, "token");
        when(userDAO.findUserByUsername(changeUserRoleRequestDTO.username())).thenReturn(oldUserEntity);

        NetworkUser mockedNetworkUser = mock(NetworkUser.class);
        when(usersManager.getLoggedInUser(oldUserEntity.username())).thenReturn(mockedNetworkUser);

        ModerationServiceException e = assertThrows(ModerationServiceException.class, () -> moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(ModerationServiceError.TARGET_USER_IS_NOT_OFFLINE, e.getModerationError());
    }

    @Test
    void performChangeUserRole_FailedUpdatingRole() {

        ChangeUserRoleRequestDTO changeUserRoleRequestDTO = new ChangeUserRoleRequestDTO(1L, "testUser", Role.STUDENT);
        Session userSession = new Session();

        userSession.logIn("username", Role.MODERATOR);

        UserEntity oldUserEntity = new UserEntity(changeUserRoleRequestDTO.username(), "password", Role.STUDENT, "token");
        when(userDAO.findUserByUsername(changeUserRoleRequestDTO.username())).thenReturn(oldUserEntity);

        when(usersManager.getLoggedInUser(oldUserEntity.username())).thenReturn(null);

        when(userDAO.updateUserRole(oldUserEntity, changeUserRoleRequestDTO.newRole())).thenReturn(null);

        ModerationServiceException e = assertThrows(ModerationServiceException.class, () -> moderationService.performChangeUserRole(changeUserRoleRequestDTO, userSession));
        assertEquals(ModerationServiceError.FAILED_UPDATING_ROLE, e.getModerationError());
    }
}