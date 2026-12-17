package app.daos.notefile;

import app.entities.LibraryNoteEntity;
import app.entities.note.LocalNote;
import app.entities.note.PurchasedNote;
import app.exceptions.LibraryException;
import app.network.ConnectionManager;
import dtos.GetBoughtNoteFileRequestDTO;
import dtos.GetBoughtNoteFileResponseDTO;
import errors.LibraryError;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class DemoNoteFileDAO implements NoteFileDAO {
    @Override
    public CompletableFuture<File> getFile(LibraryNoteEntity libraryNoteEntity) {

        return switch (libraryNoteEntity.getMetadata()) {

            case LocalNote localNote -> {

                Optional<File> file = getFromLocal(localNote.path());

                if (file.isPresent()) {
                    yield CompletableFuture.completedFuture(file.get());
                } else {
                    yield CompletableFuture.failedFuture(new LibraryException(LibraryError.COULD_NOT_GET_FILE));
                }
            }
            case PurchasedNote purchasedNote -> {

                Optional<File> file = getFromLocal(purchasedNote.path());

                if (file.isPresent()) {
                    yield CompletableFuture.completedFuture(file.get());
                } else {
                    yield getFromServer(purchasedNote.listingId());
                }
            }
        };
    }

    private Optional<File> getFromLocal(String path) {
        if (path == null) return Optional.empty();
        File f = new File(path);
        return f.isFile() ? Optional.of(f) : Optional.empty();
    }

    private CompletableFuture<File> getFromServer(String listingId) {

        GetBoughtNoteFileRequestDTO request = new GetBoughtNoteFileRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(response -> {

                    if (!(response instanceof GetBoughtNoteFileResponseDTO r)) {
                        throw new LibraryException(LibraryError.COULD_NOT_GET_FILE);
                    }

                    try {
                        Path tempFilePath = Files.createTempFile("ns-" + listingId, ".pdf");
                        Files.write(tempFilePath, r.file());
                        return tempFilePath.toFile();
                    } catch (IOException _) {
                        throw new LibraryException(LibraryError.COULD_NOT_GET_FILE);
                    }
                });
    }
}
