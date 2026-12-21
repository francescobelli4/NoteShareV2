package app.services;

import app.daos.user.UserDAO;
import app.entities.UserEntity;
import app.exceptions.ModerationServiceException;
import app.network.Session;
import app.network.UsersManager;
import dtos.*;
import errors.ModerationServiceError;
import permissions.Permission;
import permissions.Role;
import utils.Hashing;

import java.util.ArrayList;
import java.util.List;

public class ModerationService {

    private final UserDAO userDAO;
    private final UsersManager usersManager;

    public ModerationService(UserDAO userDAO, UsersManager usersManager) {
        this.userDAO = userDAO;
        this.usersManager = usersManager;

        createDefaultModerator();
    }

    /**
     * This function should filter the users list by queryUsersRequestDTO.nameQuery to retrieve it to the requesting
     * client.
     * @param queryUsersRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a QueryUsersResponseDTO that contains the queried list
     * @throws ModerationServiceException in case of errors
     */
    public Response performQueryUsers(QueryUsersRequestDTO queryUsersRequestDTO, Session userSession) throws ModerationServiceException {
        if (!userSession.isLoggedIn()) throw new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.VIEW_ALL_USERS)) throw new ModerationServiceException(ModerationServiceError.USER_CAN_NOT_QUERY_USERS);

        List<UserDTO> users = new ArrayList<>();
        for (UserEntity user : userDAO.queryUsers(queryUsersRequestDTO.nameQuery())) {
            users.add(new UserDTO(
                    user.username(),
                    user.role()
            ));
        }

        return new QueryUsersResponseDTO(queryUsersRequestDTO.requestId(), users);
    }

    /**
     * This function should update a UserEntity's role.
     * @param changeUserRoleRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a ChangeUserRoleResponseDTO used to confirm the successful update to the client
     * @throws ModerationServiceException in case of errors
     */
    public Response performChangeUserRole(ChangeUserRoleRequestDTO changeUserRoleRequestDTO, Session userSession) throws ModerationServiceException {
        if (!userSession.isLoggedIn()) throw new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.VIEW_ALL_USERS)) throw new ModerationServiceException(ModerationServiceError.USER_CAN_NOT_EDIT_USERS);

        UserEntity oldUserEntity = userDAO.findUserByUsername(changeUserRoleRequestDTO.username());
        if (oldUserEntity == null) throw new ModerationServiceException(ModerationServiceError.USER_NOT_FOUND);

        if (usersManager.getLoggedInUser(oldUserEntity.username()) != null) throw new ModerationServiceException(ModerationServiceError.TARGET_USER_IS_NOT_OFFLINE);

        if (userDAO.updateUserRole(oldUserEntity, changeUserRoleRequestDTO.newRole()) == null) throw new ModerationServiceException(ModerationServiceError.FAILED_UPDATING_ROLE);

        return new ChangeUserRoleResponseDTO(changeUserRoleRequestDTO.requestId());
    }

    private void createDefaultModerator() {

        // Obviously these credentials should be saved somewhere else... :D
        UserEntity moderatorEntity = new UserEntity(
                "moderator",
                Hashing.hashString("moderator"),
                Role.MODERATOR,
                null
        );
        userDAO.saveUser(moderatorEntity);
    }
}
