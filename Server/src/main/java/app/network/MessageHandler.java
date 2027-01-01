package app.network;

import app.exceptions.ServiceException;
import app.services.Services;
import dtos.*;

import java.util.logging.Logger;

public class MessageHandler {

    private static final Logger LOGGER = Logger.getLogger("MessageHandler");

    private final Services services;

    public MessageHandler(Services services) {
        this.services = services;
    }

    /**
     * This function should handle the client's request and return a response.
     * A failure response is always a ErrorResponseDTO, which specifies the ErrorCode for that specific error.
     * @param message the received object. It should be handled only if it's a Request object.
     * @return a response that will be sent to the client.
     */
    public Response handleMessage(Message message, Session userSession) {

        if (!(message instanceof Request request)) {
            LOGGER.severe(() -> String.format("Unexpected message: %s", message.getClass().getSimpleName()));
            return null;
        }

        LOGGER.info(() -> String.format("Received %s", message));

        try {
            return handle(request, userSession);
        } catch (ServiceException e) {
            return new ErrorResponseDTO(request.requestId(), e.getErrorCode());
        }
    }

    private Response handle(Request request, Session userSession) throws ServiceException {
        return switch (request) {
            case LoginRequestDTO r -> services.authService().performLogin(r, userSession);
            case LogoutRequestDTO r -> services.authService().performLogout(r, userSession);
            case RegisterRequestDTO r -> services.authService().performRegister(r, userSession);
            case LoginUsingTokenRequestDTO r -> services.authService().performLoginUsingToken(r, userSession);
            case GetWalletBalanceRequestDTO r -> services.walletService().getWalletBalance(r, userSession);
            case CreateListingRequestDTO r -> services.storeService().allowSaveListing(r, userSession);
            case UploadListingFileRequestDTO r -> services.storeService().performSaveListing(r, userSession);
            case QueryListingsRequestDTO r -> services.storeService().performListingQuery(r, userSession);
            case DeleteListingRequestDTO r -> services.storeService().performDeleteListing(r, userSession);
            case BuyListingRequestDTO r -> services.storeService().performBuyListing(r, userSession);
            case GetBoughtNotesRequestDTO r -> services.storeService().performGetBoughtNotes(r, userSession);
            case ReviewListingRequestDTO r -> services.storeService().performReviewListing(r, userSession);
            case ReportListingRequestDTO r -> services.storeService().performReportListing(r, userSession);
            case GetBoughtNoteFileRequestDTO r -> services.storeService().performGetBoughtNoteFile(r, userSession);
            case ChangeUserRoleRequestDTO r -> services.moderationService().performChangeUserRole(r, userSession);
            case QueryUsersRequestDTO r -> services.moderationService().performQueryUsers(r, userSession);
            case QueryReportedListingsRequestDTO r -> services.moderationService().performQueryReportedListings(r, userSession);
            case ModeratorDeleteListingRequestDTO r -> services.moderationService().performModeratorDeleteListing(r, userSession);
            case CreateClassRequestDTO r -> services.classesService().performCreateClass(r, userSession);
            case GetCreatedClassesRequestDTO r -> services.classesService().performGetCreatedClasses(r, userSession);
            case DeleteClassRequestDTO r -> services.classesService().performDeleteClass(r, userSession);
            case GetClassDataRequestDTO r -> services.classesService().performGetClassData(r, userSession);
            case AddClassNoteRequestDTO r -> services.classesService().performAddClassNote(r, userSession);
            case DeleteClassNoteRequestDTO r -> services.classesService().performDeleteClassNote(r, userSession);
            case GetClassNoteFileRequestDTO r -> services.classesService().performGetClassNoteFile(r, userSession);
            case JoinClassRequestDTO r -> services.classesService().performJoinClass(r, userSession);
            case GetJoinedClassesRequestDTO r -> services.classesService().performGetJoinedClasses(r, userSession);
            case QuitClassRequestDTO r -> services.classesService().performQuitClass(r, userSession);
        };
    }
}
