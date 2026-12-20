package app.daos.library;

import app.entities.LibraryFolderEntity;
import app.entities.LibraryNoteEntity;
import app.entities.note.LocalNote;
import app.entities.note.NoteMetadata;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoLibraryDAOTest {

    private final DemoLibraryDAO demoLibraryDAO = new DemoLibraryDAO();

    @Test
    void loadFullLibrary() {
        LibraryFolderEntity rootFolder = demoLibraryDAO.loadFullLibrary("username");
        assertNotNull(rootFolder);
        assertEquals("username", rootFolder.getName());
    }

    @Test
    void createFolder() {
        LibraryFolderEntity newFolder = demoLibraryDAO.createFolder("testFolder", new LibraryFolderEntity("dcc"));
        assertNotNull(newFolder);
        assertEquals("testFolder", newFolder.getName());
    }

    @Test
    void createNote() {
        NoteMetadata metadata = new LocalNote("testPath");
        LibraryNoteEntity newNote = demoLibraryDAO.createNote("testNote", metadata, new LibraryFolderEntity("dcc"));
        assertNotNull(newNote);
        assertEquals("testNote", newNote.getName());
    }

    @Test
    void noOps() {
        LibraryFolderEntity libFolder = new LibraryFolderEntity("name");
        NoteMetadata metadata = new LocalNote("testPath");
        LibraryNoteEntity libNote = new LibraryNoteEntity("name", metadata);
        demoLibraryDAO.deleteFolder(libFolder);
        demoLibraryDAO.deleteNote(libNote);
        demoLibraryDAO.pasteFolder(libFolder, libFolder);
        demoLibraryDAO.pasteNote(libNote, libFolder);
        assertTrue(true);
    }
}