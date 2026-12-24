package app.services;

import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.user.UserDAO;
import app.entities.PurchaseEntity;
import app.entities.StoreListingEntity;
import app.entities.UserEntity;
import app.exceptions.ModerationServiceException;
import app.network.Session;
import app.network.UsersManager;
import dtos.*;
import errors.ModerationServiceError;
import permissions.Permission;
import permissions.Role;
import utils.Hashing;
import utils.ReportReason;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModerationService {

    private final UserDAO userDAO;
    private final StoreDAO storeDAO;
    private final PurchaseDAO purchaseDAO;
    private final UsersManager usersManager;

    public ModerationService(UserDAO userDAO, StoreDAO storeDAO, PurchaseDAO purchaseDAO, UsersManager usersManager) {
        this.userDAO = userDAO;
        this.storeDAO = storeDAO;
        this.purchaseDAO = purchaseDAO;
        this.usersManager = usersManager;

        createDefaultModerator();
    }

    /**
     * This function should delete a listing after a moderator's review
     * @param moderatorDeleteListingRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a ModeratorDeleteListingResponseDTO used from the client to confirm the successful deletion
     * @throws ModerationServiceException in case of errors
     */
    public Response performModeratorDeleteListing(ModeratorDeleteListingRequestDTO moderatorDeleteListingRequestDTO, Session userSession) throws ModerationServiceException {
        if (!userSession.isLoggedIn()) throw new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.DELETE_NOTES)) throw new ModerationServiceException(ModerationServiceError.USER_CAN_NOT_DELETE_LISTINGS);

        if (!storeDAO.deleteListing(moderatorDeleteListingRequestDTO.listingId())) {
            throw new ModerationServiceException(ModerationServiceError.LISTING_NOT_FOUND);
        }

        return new ModeratorDeleteListingResponseDTO(moderatorDeleteListingRequestDTO.requestId());
    }

    /**
     * This function should retrieve a list of reported listings basing on queryReportedListingsRequestDTO.nameQuery
     * @param queryReportedListingsRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a QueryReportedListingsResponseDTO that contains the queried listings
     * @throws ModerationServiceException in case of errors
     */
    public Response performQueryReportedListings(QueryReportedListingsRequestDTO queryReportedListingsRequestDTO, Session userSession) throws ModerationServiceException {
        if (!userSession.isLoggedIn()) throw new ModerationServiceException(ModerationServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.VIEW_REPORTED_NOTES)) throw new ModerationServiceException(ModerationServiceError.USER_CAN_NOT_QUERY_REPORTED_LISTINGS);

        List<ReportedListingDTO> reportedListings = new ArrayList<>();
        for (StoreListingEntity listing : storeDAO.queryReportedListings(queryReportedListingsRequestDTO.nameQuery())) {

            Map<ReportReason, Integer> reportReasons = new EnumMap<>(ReportReason.class);
            for (PurchaseEntity purchase : purchaseDAO.getListingPurchases(listing.id())) {
                ReportReason reportReason = purchase.reportReason();

                if (purchase.reportReason() == null) continue;

                Integer reports = reportReasons.computeIfAbsent(reportReason, _ -> 0);

                reportReasons.put(reportReason, reports+1);
            }

            reportedListings.add(new ReportedListingDTO(
                    new ListingDTO(
                        listing.id(),
                        listing.name(),
                        listing.sellerUsername(),
                        listing.price(),
                        listing.ratingsNumber(),
                        listing.getAvgRating(),
                        listing.description(),
                        listing.reports()
                    ),
                    reportReasons
            ));
        }

        return new QueryReportedListingsResponseDTO(queryReportedListingsRequestDTO.requestId(), reportedListings);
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
