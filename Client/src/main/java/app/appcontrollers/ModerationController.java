package app.appcontrollers;

import app.entities.ExplorerItemEntity;
import app.entities.ReportedListingEntity;
import app.entities.UserEntity;
import app.exceptions.ModerationException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.moderationmodel.ModerationModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.ModerationError;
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

    /**
     * This function should contact the server to delete a reported listing after a moderator's review
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws ModerationException in case the selected item is not a ReportedListingEntity
     */
    public CompletableFuture<Void> performDeleteSelectedListing() throws ModerationException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof ReportedListingEntity reportedListing)) throw new ModerationException(ModerationServiceError.NOT_A_REPORTED_LISTING);

        return performDeleteListing(reportedListing.getId());
    }

    /**
     * This function should contact the server to delete a reported listing after a moderator's review.
     * @param listingId the listing's id
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performDeleteListing(String listingId) {

        ModeratorDeleteListingRequestDTO request = new ModeratorDeleteListingRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case ModeratorDeleteListingResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error         -> throw new ModerationException((ModerationError) error.error());
                        default                             -> throw new IllegalStateException("Unexpected response");
                    }
                });
    }

    /**
     * This function should contact the server to retrieve a list of reported listings, basing on the nameQuery.
     * @param nameQuery the query on listings name
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performQueryReportedListings(String nameQuery) {

        QueryReportedListingsRequestDTO request = new QueryReportedListingsRequestDTO(
                ConnectionManager.nextRequestId(),
                nameQuery
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case QueryReportedListingsResponseDTO queryReportedListingsResponseDTO -> {

                            List<ReportedListingEntity> reportedListings = new ArrayList<>();

                            for (ReportedListingDTO reportedListingDTO : queryReportedListingsResponseDTO.listings()) {
                                reportedListings.add(
                                        new ReportedListingEntity(
                                            reportedListingDTO.listingDTO().id(),
                                            reportedListingDTO.listingDTO().name(),
                                            reportedListingDTO.listingDTO().sellerUsername(),
                                            reportedListingDTO.listingDTO().price(),
                                            reportedListingDTO.listingDTO().ratingsNumber(),
                                            reportedListingDTO.listingDTO().ratingAverage(),
                                            reportedListingDTO.listingDTO().description(),
                                            reportedListingDTO.listingDTO().reportsNumber(),
                                            reportedListingDTO.reportReasons()
                                        )
                                );
                            }

                            moderationModel.setReportedListing(reportedListings);

                            if (inReportedListingsMode()) explorerModel.setItems(reportedListings);
                        }
                        case ErrorResponseDTO error         -> throw new ModerationException((ModerationError) error.error());
                        default                             -> throw new IllegalStateException("Unexpected response");
                    }
                });
    }

    /**
     * This function should contact the server to query the users list and retrieve a list of UserDTOs with the filtered
     * users.
     * @param nameQuery a string used to filter users by username
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performQueryUsers(String nameQuery) {

        QueryUsersRequestDTO request = new QueryUsersRequestDTO(
                ConnectionManager.nextRequestId(),
                nameQuery
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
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
                        case ErrorResponseDTO error         -> throw new ModerationException((ModerationError) error.error());
                        default                             -> throw new IllegalStateException("Unexpected response");
                    }
                }
                );
    }

    /**
     * This function should contact the server to update a user's role.
     * @param role the new role
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws ModerationException in case the selected user is not a UserEntity
     */
    public CompletableFuture<Void> performChangeSelectedUserRole(Role role) throws ModerationException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof UserEntity user)) throw new ModerationException(ModerationServiceError.NOT_A_USER);

        return performChangeUserRole(user.getName(), role);
    }

    /**
     * This function should contact the server to update a user's role.
     * @param role the new role
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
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
                        case ErrorResponseDTO error         -> throw new ModerationException((ModerationError) error.error());
                        default                             -> throw new IllegalStateException("Unexpected response");
                    }
                });
    }

    private boolean inUsersMode() {
        return explorerModel.getMode() == ExplorerMode.USERS;
    }

    private boolean inReportedListingsMode() {
        return explorerModel.getMode() == ExplorerMode.REPORTED_LISTINGS;
    }
}
