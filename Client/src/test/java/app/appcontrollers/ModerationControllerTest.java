package app.appcontrollers;

import app.entities.LibraryNoteEntity;
import app.entities.UserEntity;
import app.entities.note.LocalNote;
import app.exceptions.ModerationException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.moderationmodel.ModerationModel;
import app.network.ConnectionManager;
import dtos.ChangeUserRoleResponseDTO;
import dtos.QueryUsersRequestDTO;
import dtos.QueryUsersResponseDTO;
import dtos.UserDTO;
import errors.ModerationServiceError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import permissions.Role;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ModerationControllerTest {

    private ModerationModel moderationModel;
    private ExplorerModel explorerModel;
    private ModerationController moderationController;

    @BeforeEach
    void setUp() {
        moderationModel = mock(ModerationModel.class);
        explorerModel = mock(ExplorerModel.class);

        moderationController = new ModerationController(explorerModel, moderationModel);
    }

    @Test
    void performQueryUsers() {

        List<UserDTO> dtos = new ArrayList<>();
        UserDTO userDTO = new UserDTO("username", Role.STUDENT);
        dtos.add(userDTO);

        QueryUsersResponseDTO queryUsersResponseDTO = new QueryUsersResponseDTO(1L, dtos);
        when(explorerModel.getMode()).thenReturn(ExplorerMode.USERS);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QueryUsersRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(queryUsersResponseDTO));

            moderationController.performQueryUsers(null);

            ArgumentCaptor<List<UserEntity>> captor = ArgumentCaptor.forClass(List.class);
            verify(moderationModel).setUsers(captor.capture());
            verify(explorerModel).setItems(captor.capture());

            List<UserEntity> captured = captor.getValue();

            assertEquals(1, captured.size());
            UserEntity capturedEntity = captured.getFirst();
            assertEquals(userDTO.username(), capturedEntity.getName());
            assertEquals(userDTO.role(), capturedEntity.getRole());
        }
    }

    @Test
    void performChangeSelectedUserRole() {

        UserEntity selectedEntity = new UserEntity("username", Role.STUDENT);
        when(explorerModel.getSelectedItem()).thenReturn(selectedEntity);

        ChangeUserRoleResponseDTO response = new ChangeUserRoleResponseDTO(1L);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QueryUsersRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(() -> moderationController.performChangeSelectedUserRole(Role.MODERATOR));
        }
    }

    @Test
    void performChangeSelectedUserRole_NotAUserEntity() {

        LibraryNoteEntity selectedEntity = new LibraryNoteEntity("username", new LocalNote("path"));
        when(explorerModel.getSelectedItem()).thenReturn(selectedEntity);

        ModerationException e = assertThrows(ModerationException.class, () -> moderationController.performChangeSelectedUserRole(Role.MODERATOR));
        assertEquals(ModerationServiceError.NOT_A_USER, e.getModerationError());
    }
}