package app.appcontrollers;

import app.entities.ExplorerItemEntity;
import app.entities.UserEntity;
import app.exceptions.AuthException;
import app.exceptions.ModerationException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.moderationmodel.ModerationModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.AuthError;
import errors.ModerationServiceError;
import permissions.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ModerationController {

    private final ExplorerModel explorerModel;
    private final ModerationModel moderationModel;

    public ModerationController(ExplorerModel explorerModel, ModerationModel moderationModel) {
        this.explorerModel = explorerModel;
        this.moderationModel = moderationModel;
    }

    public CompletableFuture<Void> performQueryUsers(String nameQuery) {

        QueryUsersRequestDTO request = new QueryUsersRequestDTO(
                ConnectionManager.nextRequestId(),
                nameQuery
        );

        return ConnectionManager.sendAsync(request).thenAccept(response -> {
            switch (response) {
                case QueryUsersResponseDTO queryUsersResponseDTO -> {

                    List<UserEntity> users = new ArrayList<>();
                    for (UserDTO userDTO : queryUsersResponseDTO.users()) {
                        users.add(
                                new UserEntity(
                                        userDTO.username(),
                                        userDTO.role()
                                )
                        );
                    }

                    moderationModel.setUsers(users);

                    if (inUsersMode()) explorerModel.setItems(users);
                }
                case ErrorResponseDTO error         -> throw new AuthException((AuthError) error.error());
                default                             -> throw new IllegalStateException("Unexpected response");
            }
        });
    }

    public CompletableFuture<Void> performChangeSelectedUserRole(Role role) {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof UserEntity user)) throw new ModerationException(ModerationServiceError.NOT_A_USER);

        return performChangeUserRole(user.getName(), role);
    }

    public CompletableFuture<Void> performChangeUserRole(String username, Role role) {

        ChangeUserRoleRequestDTO request = new ChangeUserRoleRequestDTO(
                ConnectionManager.nextRequestId(),
                username,
                role
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case ChangeUserRoleResponseDTO _    -> { /* No-op */ }
                        case ErrorResponseDTO error         -> throw new AuthException((AuthError) error.error());
                        default                             -> throw new IllegalStateException("Unexpected response");
                    }
                });
    }

    private boolean inUsersMode() {
        return explorerModel.getMode() == ExplorerMode.USERS;
    }
}
