package app.appcontrollers;

import app.beans.CreateListingBean;
import app.beans.QueryListingsBean;
import app.entities.ExplorerItemEntity;
import app.entities.LibraryFolderEntity;
import app.entities.LibraryNoteEntity;
import app.entities.StoreListingEntity;
import app.exceptions.StoreException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.storemodel.StoreModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.CreateListingError;
import errors.StoreError;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class StoreController {

    private final StoreModel storeModel;
    private final ExplorerModel explorerModel;

    public StoreController(StoreModel storeModel, ExplorerModel explorerModel) {
        this.storeModel = storeModel;
        this.explorerModel = explorerModel;
    }

    public CompletableFuture<Void>
    performQueryListings(QueryListingsBean queryListingsBean) {

        QueryListingsRequestDTO request = new QueryListingsRequestDTO(
                ConnectionManager.nextRequestId(),
                queryListingsBean.nameQuery(),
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
                                    l.ratingAverage()
                            )));

                            storeModel.setListings(listings);

                            if (shouldUpdateExplorer()) explorerModel.setItems(listings);
                        }
                        case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    public CompletableFuture<Void> performCreateListing(CreateListingBean createListingBean) throws StoreException {

        CreateListingRequestDTO request = new CreateListingRequestDTO(
                ConnectionManager.nextRequestId(),
                createListingBean.listingName(),
                createListingBean.listingPrice()
        );

        String path;
        if (explorerModel.getSelectedItem() instanceof LibraryNoteEntity noteEntity) {
            path = noteEntity.getPath();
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
                ).thenAccept(_ -> {
                    //TODO: notification
                });
    }

    private CompletableFuture<UploadListingFileResponseDTO> uploadListingFile(String listingId, String path) throws StoreException {

        byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(Path.of(path));
        } catch (IOException _) {
            throw new StoreException(CreateListingError.COULD_NOT_READ_FILE);
        }

        UploadListingFileRequestDTO request = new UploadListingFileRequestDTO(ConnectionManager.nextRequestId(), listingId, fileBytes);

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(response ->
                        switch (response) {
                            case UploadListingFileResponseDTO uploaded -> uploaded;
                            case ErrorResponseDTO error -> throw new StoreException((StoreError) error.error());
                            default -> throw new IllegalStateException("Unexpected Response");
                        });
    }

    /* UTILS */

    private boolean shouldUpdateExplorer() {
        return explorerModel.getMode() == ExplorerMode.STORE;
    }
}
