package app.daos.library;

import app.entities.LibraryFolderEntity;
import app.entities.LibraryNoteEntity;
import app.entities.note.NoteMetadata;

public interface LibraryDAO {
    LibraryFolderEntity loadFullLibrary(String username);
    LibraryFolderEntity createFolder(String name, LibraryFolderEntity parentFolder);
    LibraryNoteEntity createNote(String name, NoteMetadata metadata, LibraryFolderEntity parentFolder);

    void pasteFolder(LibraryFolderEntity folder, LibraryFolderEntity parentFolder);
    void pasteNote(LibraryNoteEntity note, LibraryFolderEntity parentFolder);
    void deleteFolder(LibraryFolderEntity folderEntity);
    void deleteNote(LibraryNoteEntity noteEntity);
}
