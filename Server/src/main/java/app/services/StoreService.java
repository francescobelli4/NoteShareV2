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
