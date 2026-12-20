package app.daos.library;

import app.entities.LibraryFolderEntity;
import app.entities.LibraryNoteEntity;
import app.entities.note.NoteMetadata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DemoLibraryDAO implements LibraryDAO {

    // In DEMO mode, this variable is needed to keep in memory the root folder for every user this client logs in as
    private final Map<String, LibraryFolderEntity> temporaryAppFolder = new ConcurrentHashMap<>();


    /**
     * This function should load the full library. In demo mode, it's always made only of the root folder,
     * named after the user's username.
     * @param username in case the user is not logged in, it should be "guest"
     * @return the library's root folder
     */
    @Override
    public LibraryFolderEntity loadFullLibrary(String username) {

        LibraryFolderEntity thisUserRootFolder = getRootFolder(username);

        if (thisUserRootFolder == null) {
            thisUserRootFolder = new LibraryFolderEntity(username);
            temporaryAppFolder.put(username, thisUserRootFolder);
        }

        return thisUserRootFolder;
    }

    /**
     * This function should create a new folder (IN PERSISTENT MEMORY) in a specified parent folder. In demo mode,
     * persistent memory is not used, so it should only return a new LibraryFolderEntity
     * @param name the new folder's name
     * @param parentFolder the new folder's parent folder
     * @return the LibraryFolderEntity associated with the new folder that was created.
     */
    @Override
    public LibraryFolderEntity createFolder(String name, LibraryFolderEntity parentFolder) {
        return new LibraryFolderEntity(name);
    }

    /**
     * This function should create a new note (IN PERSISTENT MEMORY) in a specified parent folder. In demo mode,
     * persistent memory is not used, so it should only return a new LibraryNoteEntity
     * @param name the new note's name
     * @param metadata the new note's metadata, used to distinguish between local note and purchased note
     * @param parentFolder the new note's parent folder
     * @return the LibraryNoteEntity associated with the new note that was created.
     */
    @Override
    public LibraryNoteEntity createNote(String name, NoteMetadata metadata, LibraryFolderEntity parentFolder) {
        return new LibraryNoteEntity(name, metadata);
    }

    @Override
    public void pasteFolder(LibraryFolderEntity folder, LibraryFolderEntity parentFolder) {
        // No-op in DEMO
    }

    @Override
    public void pasteNote(LibraryNoteEntity note, LibraryFolderEntity parentFolder) {
        // No-op in DEMO
    }

    @Override
    public void deleteFolder(LibraryFolderEntity folderEntity) {
        // No-op in DEMO
    }

    @Override
    public void deleteNote(LibraryNoteEntity noteEntity) {
        // No-op in DEMO
    }

    private LibraryFolderEntity getRootFolder(String username) {
        return temporaryAppFolder.get(username);
    }
}
