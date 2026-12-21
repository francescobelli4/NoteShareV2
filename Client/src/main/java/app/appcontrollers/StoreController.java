package app.appcontrollers;

import app.beans.CreateListingBean;
import app.beans.QueryListingsBean;
import app.entities.BoughtNoteEntity;
import app.entities.ExplorerItemEntity;
import app.entities.LibraryNoteEntity;
import app.entities.StoreListingEntity;
import app.entities.note.LocalNote;
import app.exceptions.StoreException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.*;
import utils.ReportReason;
import utils.StoreRules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class StoreController {

    private final StoreModel storeModel;
    private final ExplorerModel explorerModel;
    private final UserModel userModel;

    public StoreController(StoreModel storeModel, ExplorerModel explorerModel, UserModel userModel) {
        this.storeModel = storeModel;
        this.explorerModel = explorerModel;
        this.userModel = userModel;
    }

    /**
     * This function should contact the server to add a report to a purchased note
     * @param reportReason The reason for that report
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws StoreException in case the selected item is not a BoughtNoteEntity
     */
    public CompletableFuture<Void> performReportSelectedListing(ReportReason reportReason) throws StoreException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (selectedItem instanceof BoughtNoteEntity boughtNoteEntity) {
            return performReportListing(boughtNoteEntity.getListingId(), reportReason);
        }

        throw new StoreException(ReviewListingError.NOT_A_BOUGHT_NOTE);
    }

    /**
     * This function should contact the server to report a note basing on its listingId.
     * @param listingId the note's id
     * @param reportReason the reason for that report
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performReportListing(String listingId, ReportReason reportReason) {

        ReportListingRequestDTO request = new ReportListingRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId,
                reportReason
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case ReportListingResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should contact the server to add a review to a purchased note.
     * @param value the review value
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws StoreException in case the selected item is not a BoughtNoteEntity
     */
    public CompletableFuture<Void> performReviewSelectedListing(int value) throws StoreException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (selectedItem instanceof BoughtNoteEntity boughtNoteEntity) {
            return performReviewListing(boughtNoteEntity.getListingId(), value);
        }

        throw new StoreException(ReviewListingError.NOT_A_BOUGHT_NOTE);
    }

    /**
     * This function should contact the server to add a review to a note basing on its listingId.
     * @param listingId the note's listingId
     * @param value the review value
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performReviewListing(String listingId, int value) {

        ReviewListingRequestDTO request = new ReviewListingRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId,
                value
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case ReviewListingResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should contact the server to buy a note, basing on its listingId. If the future is completed with
     * no exceptions, the note was successfully bought.
     * @param listingId the note's listingId
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performBuyNote(String listingId) {

        BuyListingRequestDTO request = new BuyListingRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case BuyListingResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should contact the server to retrieve this user's bought notes. It should also update the
     * storeModel and the explorerModel to display the results.
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performGetBoughtNotes() {

        GetBoughtNotesRequestDTO request = new GetBoughtNotesRequestDTO(
                ConnectionManager.nextRequestId()
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case GetBoughtNotesResponseDTO getBoughtNotesResponseDTO -> {

                            List<BoughtNoteEntity> notes = new ArrayList<>();
                            getBoughtNotesResponseDTO.notes().forEach(l -> notes.add(new BoughtNoteEntity(
                                    l.listingId(),
                                    l.listingName(),
                                    l.sellerUsername(),
                                    l.price(),
                                    l.date()
                            )));

                            storeModel.setBoughtNotes(notes);

                            if (inBoughtNotesMode()) explorerModel.setItems(notes);
                        }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should retrieve a list of Listings from the server, basing on the listing's name, the seller's
     * username and the order.
     * Every parameter in QueryListingBean is optional, the order is set by default.
     * @param queryListingsBean a bean with the parameters of the query
     * @param consumer a Consumer that specifies what to do with the queried listings
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    private CompletableFuture<Void> performQueryListings(QueryListingsBean queryListingsBean, Consumer<List<StoreListingEntity>> consumer) {

        QueryListingsRequestDTO request = new QueryListingsRequestDTO(
                ConnectionManager.nextRequestId(),
                queryListingsBean.nameQuery(),
                queryListingsBean.thisUsername() ? userModel.getUsername() : queryListingsBean.sellerUsernameQuery(),
                queryListingsBean.listingQueryOrder()
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case QueryListingsResponseDTO queryListingsResponseDTO -> {
                            List<StoreListingEntity> listings = new ArrayList<>();
                            queryListingsResponseDTO.listings().forEach(l -> listings.add(new StoreListingEntity(
                                    l.id(),
                                    l.name(),
                                    l.sellerUsername(),
                                    l.price(),
                                    l.ratingsNumber(),
                                    l.ratingAverage(),
                                    l.description()
                            )));

                            consumer.accept(listings);
                        }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should update the store model with the queried listings and, if the explorer is in Store Mode, it
     * should update the explorer model.
     * @param queryListingsBean a bean with the parameters of the query
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performQueryListings(QueryListingsBean queryListingsBean) {
        return performQueryListings(queryListingsBean, listings -> {
            storeModel.setListings(listings);
            if (inStoreMode()) explorerModel.setItems(listings);
        });
    }

    /**
     * This function should update the store model with this user's listings and, if the explorer is in My Listings
     * Mode, it should update the explorer model.
     * @param queryListingsBean a bean with the parameters of the query
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performQueryMyListings(QueryListingsBean queryListingsBean) {
        return performQueryListings(queryListingsBean, listings -> {
            storeModel.setMyListings(listings);
            if (inMyListingsMode()) explorerModel.setItems(listings);
        });
    }

    /**
     * This function should delete the selected listing.
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws StoreException if the selected item is not a Listing
     */
    public CompletableFuture<Void> performDeleteSelectedListing() throws StoreException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (selectedItem instanceof StoreListingEntity storeListingEntity) {
            return performDeleteListing(storeListingEntity.getId());
        }

        throw new StoreException(DeleteListingError.NOT_A_LISTING);
    }

    /**
     * This function should delete the listing with listingId from the server, and update the store model if the
     * listing was successfully deleted.
     * @param listingId the id of the listing the user wants to delete
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     */
    public CompletableFuture<Void> performDeleteListing(String listingId) {

        DeleteListingRequestDTO request = new DeleteListingRequestDTO(ConnectionManager.nextRequestId(), listingId);

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case DeleteListingResponseDTO deleteListingResponseDTO -> {

                            storeModel.deleteListing(deleteListingResponseDTO.listingId());
                            if (inMyListingsMode()) explorerModel.setItems(storeModel.getMyListings());
                        }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should create a new listing in the server using the selected note. The actual PDF file should be
     * uploaded only if the server answers with a CreateListingResponseDTO.
     * @param createListingBean a bean that contains all the necessary info to create a listing
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws StoreException in case the selected item is not a note
     */
    public CompletableFuture<Void> performCreateListing(CreateListingBean createListingBean) throws StoreException {

        CreateListingRequestDTO request = new CreateListingRequestDTO(
                ConnectionManager.nextRequestId(),
                createListingBean.listingName(),
                createListingBean.listingPrice(),
                createListingBean.description()
        );

        String path;
        if (explorerModel.getSelectedItem() instanceof LibraryNoteEntity noteEntity) {

            if (noteEntity.getMetadata() instanceof LocalNote(String localPath)) {
                path = localPath;
            } else {
                throw new StoreException(CreateListingError.NOT_A_LOCAL_NOTE);
            }
        }else {
            throw new StoreException(CreateListingError.NOT_A_NOTE);
        }

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenCompose(response ->
                    switch (response) {
                        case CreateListingResponseDTO createListingResponseDTO -> uploadListingFile(createListingResponseDTO.listingId(), path);
                        case ErrorResponseDTO error -> CompletableFuture.failedFuture(new StoreException((StoreError) error.error()));
                        default -> CompletableFuture.failedFuture(new IllegalStateException("Unexpected Response"));
                    }
                );
    }

    /**
     * This function should upload the PDF file associated to a Path to the server, using the provided listingId.
     * @param listingId the id the server provided in CreateListingResponseDTO.
     * @param path the PDF file's path
     * @return a CompletableFuture<Void> used by the view to display an error if there's one.
     * @throws StoreException in case of a failure reading the PDF file.
     */
    private CompletableFuture<Void> uploadListingFile(String listingId, String path) throws StoreException {

        byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(Path.of(path));
        } catch (IOException _) {
            throw new StoreException(CreateListingError.COULD_NOT_READ_FILE);
        }

        Optional<UploadListingError> fileError = StoreRules.isFileValid(fileBytes);
        if (fileError.isPresent()) throw new StoreException(fileError.get());

        UploadListingFileRequestDTO request = new UploadListingFileRequestDTO(ConnectionManager.nextRequestId(), listingId, fileBytes);

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case UploadListingFileResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /* UTILS */

    private boolean inStoreMode() {
        return explorerModel.getMode() == ExplorerMode.STORE;
    }
    private boolean inMyListingsMode() {
        return explorerModel.getMode() == ExplorerMode.MY_LISTINGS;
    }
    private boolean inBoughtNotesMode() {
        return explorerModel.getMode() == ExplorerMode.BOUGHT_NOTES;
    }
}
