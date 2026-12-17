package app.daos.notefile;

import app.entities.LibraryNoteEntity;

import java.io.File;
import java.util.concurrent.CompletableFuture;

public interface NoteFileDAO {
    CompletableFuture<File> getFile(LibraryNoteEntity libraryNoteEntity);
}
