package app.daos.notefile;

import app.entities.LibraryNoteEntity;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public interface NoteFileDAO {
    CompletableFuture<File> getFile(LibraryNoteEntity libraryNoteEntity);
    CompletableFuture<File> getFromServer(String listingId);

    boolean saveFile(Path path, byte[] file);
}
