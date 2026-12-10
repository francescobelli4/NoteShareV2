package app.services;

import app.daos.listing.ListingFileDAO;
import app.daos.store.StoreDAO;
import app.entities.StoreListingEntity;
import app.exceptions.StoreServiceException;
import app.network.Session;
import dtos.*;
import errors.CreateListingError;
import errors.StoreServiceError;
import permissions.Permission;
import utils.StoreRules;

import java.util.*;

public class StoreService {

    private final StoreDAO storeDAO;
    private final ListingFileDAO listingFileDAO;

    public StoreService(StoreDAO storeDAO, ListingFileDAO listingFileDAO) {
        this.storeDAO = storeDAO;
        this.listingFileDAO = listingFileDAO;
    }

    /**
     * This function should choose if a user can create a new Listing. When the server accepts, a new pending listing
     * is created, which will become a permanent listing only when the PDF file is delivered from the client.
     * @param createListingRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a CreateListingResponseDTO used by the client to know the listingId of the pending listing
     * @throws StoreServiceException an exception that contains the error's cause
     */
    public Response allowSaveListing(CreateListingRequestDTO createListingRequestDTO, Session userSession) throws StoreServiceException {

        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.SELL_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_SELL_NOTES);

        Optional<CreateListingError> nameError = StoreRules.isNameValid(createListingRequestDTO.listingName());
        if (nameError.isPresent()) {
            throw new StoreServiceException(nameError.get());
        }

        Optional<CreateListingError> priceError = StoreRules.isPriceValid(createListingRequestDTO.listingPrice());
        if (priceError.isPresent()) {
            throw new StoreServiceException(priceError.get());
        }

        String listingId = UUID.randomUUID().toString();

        StoreListingEntity pendingListingEntity = new StoreListingEntity(
                listingId,
                createListingRequestDTO.listingName(),
                userSession.getUsername(),
                createListingRequestDTO.description(),
                createListingRequestDTO.listingPrice(),
                0,
                0
        );

        if (!storeDAO.addPendingListing(pendingListingEntity)) throw new StoreServiceException(StoreServiceError.PENDING_LISTING_ALREADY_EXISTS);

        return new CreateListingResponseDTO(createListingRequestDTO.requestId(), listingId);
    }

    /**
     * This function should save the received PDF file, create a new permanent listing and delete the pending one.
     * @param uploadListingFileRequestDTO the received DTO
     * @param userSession this client's session
     * @return a UploadListingFileResponseDTO
     * @throws StoreServiceException an exception that contains the error's cause
     */
    public Response performSaveListing(UploadListingFileRequestDTO uploadListingFileRequestDTO, Session userSession) throws StoreServiceException {

        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.UPLOAD_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_UPLOAD_NOTES);

        StoreListingEntity pendingListing = storeDAO.findPendingListingById(uploadListingFileRequestDTO.listingId());
        if (pendingListing == null || !Objects.equals(userSession.getUsername(), pendingListing.sellerUsername())) throw new StoreServiceException(StoreServiceError.PENDING_LISTING_NOT_FOUND);

        if (!storeDAO.savePendingListing(uploadListingFileRequestDTO.listingId())) throw new StoreServiceException(StoreServiceError.FAILURE_SAVING_LISTING);

        if (!listingFileDAO.saveListingFile(uploadListingFileRequestDTO.listingId(), uploadListingFileRequestDTO.listingFile())) {
            storeDAO.deleteListing(uploadListingFileRequestDTO.listingId());
            throw new StoreServiceException(StoreServiceError.FAILURE_SAVING_FILE);
        }

        return new UploadListingFileResponseDTO(uploadListingFileRequestDTO.requestId());
    }

    /**
     * This function should query the Listings list using the parameters specified in QueryListingsRequestDTO and deliver
     * back the results.
     * @param queryListingsRequestDTO the received DTO
     * @param userSession this client's session
     * @return a QueryListingsResponseDTO that contains the queried ListingDTOs
     * @throws StoreServiceException an exception that contains the error's cause
     */
    public Response performListingQuery(QueryListingsRequestDTO queryListingsRequestDTO, Session userSession) throws StoreServiceException {

        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        List<StoreListingEntity> query =  storeDAO.queryListings(queryListingsRequestDTO.nameQuery(), queryListingsRequestDTO.sellerUsernameQuery(), queryListingsRequestDTO.order());

        List<ListingDTO> result = new ArrayList<>();
        query.forEach(listing -> result.add(new ListingDTO(
                listing.id(),
                listing.name(),
                listing.sellerUsername(),
                listing.price(),
                listing.ratingsNumber(),
                listing.getAvgRating(),
                listing.description()
                ))
        );

        return new QueryListingsResponseDTO(queryListingsRequestDTO.requestId(), result);
    }

    /**
     * This function should delete a listing, specified by the id in DeleteListingRequestDTO.
     * @param deleteListingRequestDTO the received DTO
     * @param userSession this client's session
     * @return a DeleteListingResponseDTO that specifies the deleted listing's id.
     * @throws StoreServiceException an exception that contains the error's cause
     */
    public Response performDeleteListing(DeleteListingRequestDTO deleteListingRequestDTO, Session userSession) throws StoreServiceException {

        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.UPLOAD_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_UPLOAD_NOTES);

        if (!storeDAO.deleteListing(deleteListingRequestDTO.listingId())) {
            throw new StoreServiceException(StoreServiceError.LISTING_NOT_FOUND);
        }

        // The PDF file should not be deleted... Otherwise, the users who bought the note will not be able to download the PDF again

        return new DeleteListingResponseDTO(deleteListingRequestDTO.requestId(), deleteListingRequestDTO.listingId());
    }
}
