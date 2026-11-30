package app.appcontrollers;

import app.beans.CreateListingBean;
import app.entities.LibraryNoteEntity;
import app.exceptions.StoreException;
import app.models.explorermodel.ExplorerModel;
import app.models.storemodel.StoreModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.CreateListingError;
import errors.StoreError;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class StoreController {

    private final StoreModel storeModel;
    private final ExplorerModel explorerModel;

    public StoreController(StoreModel storeModel, ExplorerModel explorerModel) {
        this.storeModel = storeModel;
        this.explorerModel = explorerModel;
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
                ).thenAccept(response -> {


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
}
