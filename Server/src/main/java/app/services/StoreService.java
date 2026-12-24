package app.services;

import app.daos.listing.ListingFileDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.StoreDAO;
import app.daos.wallet.WalletDAO;
import app.entities.PurchaseEntity;
import app.entities.StoreListingEntity;
import app.exceptions.ProfileServiceException;
import app.exceptions.StoreServiceException;
import app.network.Session;
import app.network.UserNotifier;
import dtos.*;
import errors.CreateListingError;
import errors.StoreServiceError;
import errors.WalletServiceError;
import permissions.Permission;
import utils.StoreRules;

import java.util.*;

public class StoreService {

    private final StoreDAO storeDAO;
    private final ListingFileDAO listingFileDAO;
    private final WalletDAO walletDAO;
    private final PurchaseDAO purchaseDAO;
    private final UserNotifier userNotifier;

    public StoreService(StoreDAO storeDAO, ListingFileDAO listingFileDAO, WalletDAO walletDAO, PurchaseDAO purchaseDAO, UserNotifier userNotifier) {
        this.storeDAO = storeDAO;
        this.listingFileDAO = listingFileDAO;
        this.walletDAO = walletDAO;
        this.purchaseDAO = purchaseDAO;
        this.userNotifier = userNotifier;
    }

    /**
     * This function should send the note's PDF file to the requesting user, if he bought that note.
     * @param getBoughtNoteFileRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a GetBoughtNoteFileResponseDTO that contains the file as byte[]
     * @throws StoreServiceException an exception that contains the error's cause
     */
    public Response performGetBoughtNoteFile(GetBoughtNoteFileRequestDTO getBoughtNoteFileRequestDTO, Session userSession) throws StoreServiceException {
        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.BUY_NOTES) && !userSession.hasPermission(Permission.VIEW_REPORTED_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_BUY_NOTES);

        PurchaseEntity purchase = purchaseDAO.getPurchase(userSession.getUsername(), getBoughtNoteFileRequestDTO.listingId());
        if (purchase == null && !userSession.hasPermission(Permission.VIEW_REPORTED_NOTES)) throw new StoreServiceException(StoreServiceError.USER_DID_NOT_BUY_THIS_LISTING);

        byte[] file = listingFileDAO.load(getBoughtNoteFileRequestDTO.listingId());
        if (file == null) throw new StoreServiceException(StoreServiceError.FAILURE_LOADING_FILE);

        return new GetBoughtNoteFileResponseDTO(getBoughtNoteFileRequestDTO.requestId(), getBoughtNoteFileRequestDTO.listingId(), file);
    }

    /**
     * This function should add a report to a listing.
     * @param reportListingRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a ReportListingResponseDTO to confirm the successful report to the client
     * @throws StoreServiceException in case of errors...
     */
    public Response performReportListing(ReportListingRequestDTO reportListingRequestDTO, Session userSession) throws StoreServiceException {
        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.BUY_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_BUY_NOTES);

        StoreListingEntity buyingListing = storeDAO.findListingById(reportListingRequestDTO.listingId());
        if (buyingListing == null) throw new StoreServiceException(StoreServiceError.LISTING_NOT_FOUND);
        if (buyingListing.deleted()) throw new StoreServiceException(StoreServiceError.LISTING_DELETED);

        if (!purchaseDAO.report(userSession.getUsername(), reportListingRequestDTO.listingId(), reportListingRequestDTO.reportReason())) throw new StoreServiceException(StoreServiceError.FAILURE_REPORTING_LISTING);

        if (!storeDAO.reportListing(reportListingRequestDTO.listingId(), reportListingRequestDTO.reportReason())) {
            purchaseDAO.clearReport(userSession.getUsername(), reportListingRequestDTO.listingId());
            throw new StoreServiceException(StoreServiceError.FAILURE_REPORTING_LISTING);
        }

        return new ReportListingResponseDTO(reportListingRequestDTO.requestId(), reportListingRequestDTO.listingId());
    }

    /**
     * This function should add a review to a listing.
     * @param reviewListingRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a ReviewListingResponseDTO to confirm the successful review to the client
     * @throws StoreServiceException in case of errors...
     */
    public Response performReviewListing(ReviewListingRequestDTO reviewListingRequestDTO, Session userSession) throws StoreServiceException {
        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.BUY_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_BUY_NOTES);

        StoreListingEntity buyingListing = storeDAO.findListingById(reviewListingRequestDTO.listingId());
        if (buyingListing == null) throw new StoreServiceException(StoreServiceError.LISTING_NOT_FOUND);
        if (buyingListing.deleted()) throw new StoreServiceException(StoreServiceError.LISTING_DELETED);

        if (!purchaseDAO.rate(userSession.getUsername(), reviewListingRequestDTO.listingId(), reviewListingRequestDTO.value())) throw new StoreServiceException(StoreServiceError.FAILURE_REVIEWING_LISTING);

        if (!storeDAO.reviewListing(reviewListingRequestDTO.listingId(), reviewListingRequestDTO.value())) {
            purchaseDAO.clearRate(userSession.getUsername(), reviewListingRequestDTO.listingId());
            throw new StoreServiceException(StoreServiceError.FAILURE_REVIEWING_LISTING);
        }

        return new ReviewListingResponseDTO(reviewListingRequestDTO.requestId(), reviewListingRequestDTO.listingId());
    }

    /**
     * This function should add a new PurchaseEntity to this user's purchases
     * @param buyListingRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a BuyListingResponseDTO to confirm the successful purchase to the client
     * @throws StoreServiceException in case of store errors
     * @throws ProfileServiceException in case of profile errors
     */
    public Response performBuyListing(BuyListingRequestDTO buyListingRequestDTO, Session userSession) throws StoreServiceException, ProfileServiceException {
        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.BUY_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_BUY_NOTES);

        if (listingFileDAO.load(buyListingRequestDTO.listingId()) == null) throw new StoreServiceException(StoreServiceError.FAILURE_LOADING_FILE);

        StoreListingEntity buyingListing = storeDAO.findListingById(buyListingRequestDTO.listingId());
        if (buyingListing == null) throw new StoreServiceException(StoreServiceError.LISTING_NOT_FOUND);
        if (Objects.equals(buyingListing.sellerUsername(), userSession.getUsername())) throw new StoreServiceException(StoreServiceError.CAN_NOT_BUY_YOUR_NOTE);

        int thisUserBalance = walletDAO.getBalance(userSession.getUsername());
        if (thisUserBalance == -1) throw new ProfileServiceException(WalletServiceError.COULD_NOT_GET_BALANCE);

        int sellerBalance = walletDAO.getBalance(buyingListing.sellerUsername());
        if (sellerBalance == -1) throw new ProfileServiceException(WalletServiceError.COULD_NOT_GET_BALANCE);

        thisUserBalance -= buyingListing.price();
        if (thisUserBalance < 0) throw new StoreServiceException(StoreServiceError.USER_HAS_NOT_ENOUGH_COINS);
        sellerBalance += buyingListing.price();

        if (purchaseDAO.hasPurchased(userSession.getUsername(), buyListingRequestDTO.listingId())) throw new StoreServiceException(StoreServiceError.USER_ALREADY_BOUGHT_THIS_NOTE);

        PurchaseEntity purchaseEntity = new PurchaseEntity(
                userSession.getUsername(),
                buyListingRequestDTO.listingId(),
                buyingListing.price()
        );

        if (!purchaseDAO.register(purchaseEntity)) throw new StoreServiceException(StoreServiceError.FAILURE_BUYING_LISTING);

        if (!walletDAO.transfer(userSession.getUsername(), buyingListing.sellerUsername(), buyingListing.price())) {
            purchaseDAO.delete(userSession.getUsername(), buyListingRequestDTO.listingId());
            throw new ProfileServiceException(WalletServiceError.COULD_NOT_GET_BALANCE);
        }

        userNotifier.notifyUser(buyingListing.sellerUsername(), new OnBalanceUpdatedEventDTO(sellerBalance, true));
        userNotifier.notifyUser(userSession.getUsername(), new OnBalanceUpdatedEventDTO(thisUserBalance, false));

        return new BuyListingResponseDTO(buyListingRequestDTO.requestId(), buyListingRequestDTO.listingId());
    }

    /**
     * This function should send the list of this user's bought notes to the client.
     * @param getBoughtNotesRequestDTO the received DTO
     * @param userSession the session associated with this client
     * @return a GetBoughtNotesResponseDTO that contains the list
     * @throws StoreServiceException in case of errors
     */
    public Response performGetBoughtNotes(GetBoughtNotesRequestDTO getBoughtNotesRequestDTO, Session userSession) throws StoreServiceException {
        if (!userSession.isLoggedIn()) throw new StoreServiceException(StoreServiceError.USER_NOT_LOGGED_IN);

        if (!userSession.hasPermission(Permission.BUY_NOTES)) throw new StoreServiceException(StoreServiceError.USER_CAN_NOT_BUY_NOTES);

        List<PurchaseEntity> userPurchases = purchaseDAO.getUserPurchases(userSession.getUsername());

        List<BoughtNoteDTO> notes = new ArrayList<>();
        userPurchases.forEach(purchaseEntity -> {

            StoreListingEntity associatedListing = storeDAO.findListingById(purchaseEntity.listingId());

            notes.add(new BoughtNoteDTO(
                    associatedListing.id(),
                    associatedListing.name(),
                    associatedListing.sellerUsername(),
                    purchaseEntity.price(),
                    purchaseEntity.date()
            ));
        });

        return new GetBoughtNotesResponseDTO(getBoughtNotesRequestDTO.requestId(), notes);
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
                listing.description(),
                listing.reports()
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
