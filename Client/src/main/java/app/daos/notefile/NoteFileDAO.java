package app.daos.notefile;

import app.entities.LibraryNoteEntity;

import java.io.File;

public interface NoteFileDAO {
    File getFile(LibraryNoteEntity libraryNoteEntity);
}
