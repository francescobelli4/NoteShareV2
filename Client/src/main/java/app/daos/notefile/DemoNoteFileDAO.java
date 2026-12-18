package app.daos.notefile;

import app.entities.LibraryNoteEntity;
import app.entities.note.LocalNote;
import app.entities.note.PurchasedNote;
import app.exceptions.LibraryException;
import app.network.ConnectionManager;
import app.utils.Utils;
import dtos.GetBoughtNoteFileRequestDTO;
import dtos.GetBoughtNoteFileResponseDTO;
import errors.LibraryError;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class DemoNoteFileDAO implements NoteFileDAO {
    @Override
    public CompletableFuture<File> getFile(LibraryNoteEntity libraryNoteEntity) {

        return switch (libraryNoteEntity.getMetadata()) {

            case LocalNote(String path) -> {

                Optional<File> file = getFromLocal(path);

                if (file.isPresent()) {
                    yield CompletableFuture.completedFuture(file.get());
                } else {
                    yield CompletableFuture.failedFuture(new LibraryException(LibraryError.COULD_NOT_GET_FILE));
                }
            }
            case PurchasedNote(String listingId, String path) -> {

                Optional<File> file = getFromLocal(path);

                if (file.isPresent()) {
                    yield CompletableFuture.completedFuture(file.get());
                } else {
                    yield getFromServer(listingId);
                }
            }
        };
    }

    @Override
    public boolean saveFile(Path path, byte[] file) {
        try {
            Utils.createFile(path, file);
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    private Optional<File> getFromLocal(String path) {
        if (path == null) return Optional.empty();
        File f = new File(path);
        return f.isFile() ? Optional.of(f) : Optional.empty();
    }

    public CompletableFuture<File> getFromServer(String listingId) {

        GetBoughtNoteFileRequestDTO request = new GetBoughtNoteFileRequestDTO(
                ConnectionManager.nextRequestId(),
                listingId
        );

        return ConnectionManager.sendAsync(request).orTimeout(60, TimeUnit.SECONDS)
                .thenApply(response -> {

                    if (!(response instanceof GetBoughtNoteFileResponseDTO r)) {
                        throw new LibraryException(LibraryError.COULD_NOT_GET_FILE);
                    }

                    try {
                        Path path = Utils.getTempDir().resolve(listingId + ".pdf");
                        Utils.createFile(path, r.file());
                        return path.toFile();
                    } catch (IOException _) {
                        throw new LibraryException(LibraryError.COULD_NOT_GET_FILE);
                    }
                });
    }
}
