package app.appcontrollers;

import app.entities.LibraryNoteEntity;
import app.entities.ReportedListingEntity;
import app.entities.StoreListingEntity;
import app.entities.UserEntity;
import app.entities.note.LocalNote;
import app.exceptions.ModerationException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.moderationmodel.ModerationModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.ModerationServiceError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import permissions.Role;
import utils.ReportReason;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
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
    void performDeleteSelectedListing() {

        ReportedListingEntity selectedItem = mock(ReportedListingEntity.class);
        when(selectedItem.getId()).thenReturn("listingId");
        ModeratorDeleteListingResponseDTO response = new ModeratorDeleteListingResponseDTO(1L);

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(ModeratorDeleteListingRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(() -> moderationController.performDeleteSelectedListing());
        }
    }

    @Test
    void performDeleteSelectedListing_NotAReportedListing() {

        StoreListingEntity selectedItem = mock(StoreListingEntity.class);
        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        ModerationException e = assertThrows(ModerationException.class, () -> moderationController.performDeleteSelectedListing());
        assertEquals(ModerationServiceError.NOT_A_REPORTED_LISTING, e.getModerationError());
    }

    @Test
    void performQueryReportedListings() {

        List<ReportedListingDTO> dtos = new ArrayList<>();
        Map<ReportReason, Integer> reportReasons = new EnumMap<>(ReportReason.class);
        reportReasons.put(ReportReason.NOT_AS_DESCRIBED, 1);
        ReportedListingDTO reportedListingDTO = new ReportedListingDTO(
                new ListingDTO(
                        "testId",
                        "testName",
                        "testSeller",
                        5,
                        1,
                        1,
                        "desc",
                        3
                ),
                reportReasons
        );
        QueryReportedListingsResponseDTO response = new QueryReportedListingsResponseDTO(
                1L,
                dtos
        );

        dtos.add(reportedListingDTO);

        when(explorerModel.getMode()).thenReturn(ExplorerMode.REPORTED_LISTINGS);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QueryReportedListingsRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(() -> moderationController.performQueryReportedListings("testId"));

            ArgumentCaptor<List<ReportedListingEntity>> captor = ArgumentCaptor.forClass(List.class);

            verify(moderationModel).setReportedListing(captor.capture());
            verify(explorerModel).setItems(captor.capture());

            List<ReportedListingEntity> entities = captor.getValue();
            assertEquals(1, entities.size());
            ReportedListingEntity reportedListing = entities.getFirst();
            assertEquals(reportedListingDTO.listingDTO().id(), reportedListing.getId());
            assertEquals(reportedListingDTO.listingDTO().name(), reportedListing.getName());
            assertEquals(reportedListingDTO.listingDTO().sellerUsername(), reportedListing.getSellerUsername());
            assertEquals(reportedListingDTO.listingDTO().price(), reportedListing.getPrice());
            assertEquals(reportedListingDTO.listingDTO().ratingsNumber(), reportedListing.getRatingsNumber());
            assertEquals(reportedListingDTO.listingDTO().ratingAverage(), reportedListing.getAverageRating());
            assertEquals(reportedListingDTO.listingDTO().description(), reportedListing.getDescription());
            assertEquals(reportedListingDTO.listingDTO().reportsNumber(), reportedListing.getReports());
            assertEquals(1, reportedListing.getReportReasons().size());
            assertEquals(1, reportedListing.getReportReasons().get(ReportReason.NOT_AS_DESCRIBED));
        }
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