package app.services;

import app.daos.store.StoreDAO;
import app.entities.StoreListingEntity;
import app.exceptions.StoreServiceException;
import app.network.Session;
import dtos.*;
import errors.CreateListingError;
import errors.StoreServiceError;
import permissions.Permission;
import utils.StoreRules;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class StoreService {

    private final StoreDAO storeDAO;

    public StoreService(StoreDAO storeDAO) {
        this.storeDAO = storeDAO;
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
                createListingRequestDTO.listingPrice()
        );

        if (!storeDAO.addPendingListing(pendingListingEntity)) throw new StoreServiceException(StoreServiceError.PENDING_LISTING_ALREADY_EXISTS);

        return new CreateListingResponseDTO(createListingRequestDTO.requestId(), listingId);
    }

    public Response performSaveListing(UploadListingFileRequestDTO uploadListingFileRequestDTO, Session userSession) {

        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.UPLOAD_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_UPLOAD_NOTES);

        StoreListingEntity pendingListing = storeDAO.findPendingListingById(uploadListingFileRequestDTO.listingId());
        if (pendingListing == null || !Objects.equals(userSession.getUsername(), pendingListing.sellerUsername())) throw new StoreServiceException(StoreServiceError.PENDING_LISTING_NOT_FOUND);

        if (!storeDAO.savePendingListing(uploadListingFileRequestDTO.listingId())) throw new StoreServiceException(StoreServiceError.FAILURE_SAVING_LISTING);

        // TODO: save PDF file!!!!

        return new UploadListingFileResponseDTO(uploadListingFileRequestDTO.requestId());
    }

    public Response performListingQueryByName() {
        return null;
    }

    public Response performListingQueryById() {
        return null;
    }
}
