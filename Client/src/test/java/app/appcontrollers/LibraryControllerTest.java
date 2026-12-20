package app.appcontrollers;

import app.daos.library.DemoLibraryDAO;
import app.daos.notefile.DemoNoteFileDAO;
import app.entities.BoughtNoteEntity;
import app.entities.LibraryFolderEntity;
import app.entities.LibraryNoteEntity;
import app.entities.StoreListingEntity;
import app.entities.note.LocalNote;
import app.entities.note.NoteMetadata;
import app.entities.note.PurchasedNote;
import app.exceptions.LibraryException;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.librarymodel.LibraryModel;
import app.models.usermodel.UserModel;
import app.utils.Utils;
import errors.LibraryError;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import permissions.Role;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LibraryControllerTest {

    @TempDir Path tempDir;

    private static LibraryController libraryController;
    private static ExplorerModel mockedExplorerModel;
    private static LibraryModel libraryModel;
    private static DemoLibraryDAO mockedLibraryDAO;
    private static DemoNoteFileDAO mockedNoteFileDAO;
    private static LibraryFolderEntity rootFolder;

    @BeforeAll
    static void beforeAll() {

        UserModel userModel = new UserModel();
        userModel.logIn("username", Role.STUDENT);

        mockedExplorerModel = mock(ExplorerModel.class);
        when(mockedExplorerModel.getMode()).thenReturn(ExplorerMode.LIBRARY);

        libraryModel = new LibraryModel();

        rootFolder = new LibraryFolderEntity("username");
        mockedLibraryDAO = mock(DemoLibraryDAO.class);
        mockedNoteFileDAO = mock(DemoNoteFileDAO.class);

        when(mockedLibraryDAO.loadFullLibrary("username")).thenReturn(rootFolder);
        when(mockedLibraryDAO.createFolder(eq("newFolder"), any())).thenReturn(new LibraryFolderEntity("newFolder"));
        NoteMetadata metadata = new LocalNote("newPath");
        when(mockedLibraryDAO.createNote(eq("newNote"), any(), any())).thenReturn(new LibraryNoteEntity("newNote", metadata));


        libraryController = new LibraryController(userModel, mockedExplorerModel, libraryModel, mockedLibraryDAO, mockedNoteFileDAO);
    }

    @BeforeEach
    void setUp() {
        clearInvocations(mockedExplorerModel);
    }

    @Test
    void loadLibrary() {
        libraryController.loadLibrary();

        assertEquals(rootFolder, libraryModel.getRootFolder());
        assertEquals(rootFolder, libraryModel.getActiveFolder());
        verify(mockedExplorerModel, times(1)).setItems(anyList());
    }

    @Test
    void setActiveFolder() {
        LibraryFolderEntity newActiveFolder = new LibraryFolderEntity("test");
        libraryController.setActiveFolder(newActiveFolder);

        assertEquals(newActiveFolder, libraryModel.getActiveFolder());

        verify(mockedExplorerModel, times(1)).setItems(anyList());
    }

    @Test
    void goBackToParentFolder() {

        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity parentFolder = new LibraryFolderEntity("parent");
        parentFolder.addSubFolder(activeFolder);

        libraryController.setActiveFolder(activeFolder);
        libraryController.goBackToParentFolder();

        assertEquals(parentFolder, libraryModel.getActiveFolder());
        verify(mockedExplorerModel, times(2)).setItems(anyList());
    }

    @Test
    void goBackToParentFolder_NoParentFolder() {

        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);
        libraryController.goBackToParentFolder();

        assertEquals(activeFolder, libraryModel.getActiveFolder());
    }

    @Test
    void createFolderInActive() {

        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);

        libraryController.createFolderInActive("newFolder");

        assertEquals(1, activeFolder.getSubFolders().size());
        assertEquals("newFolder", activeFolder.getSubFolders().getFirst().getName());

        verify(mockedExplorerModel, times(2)).setItems(anyList());
    }

    @Test
    void createFolderInActive_Duplicate() {

        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);

        libraryController.createFolderInActive("newFolder");

        assertThrows(LibraryException.class, () -> libraryController.createFolderInActive("newFolder"));
    }

    @Test
    void createNoteInActive() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);

        NoteMetadata metadata = new LocalNote("newPath");
        libraryController.createNoteInActive("newNote", metadata);

        assertEquals(1, activeFolder.getNotes().size());
        assertEquals("newNote", activeFolder.getNotes().getFirst().getName());

        verify(mockedExplorerModel, times(2)).setItems(anyList());
    }

    @Test
    void createNoteInActive_Duplicate() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);

        NoteMetadata metadata = new LocalNote("newPath");
        libraryController.createNoteInActive("newNote", metadata);

        assertThrows(LibraryException.class, () -> libraryController.createNoteInActive("newNote", metadata));
    }

    @Test
    void setClipboardItemTest_Success() {
        NoteMetadata metadata = new LocalNote("newPath");
        LibraryNoteEntity selectedItem = new LibraryNoteEntity("name", metadata);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        libraryController.setClipboardItem();
        assertEquals(selectedItem, libraryModel.getClipboardItem());
    }

    @Test
    void setClipboardItemTest_Null() {
        libraryModel.setClipboardItem(null);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(null);

        libraryController.setClipboardItem();
        assertNull(libraryModel.getClipboardItem());
    }

    @Test
    void pasteClipboardIntoActive_ItemNull() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        libraryController.setActiveFolder(activeFolder);
        libraryModel.setClipboardItem(null);
        libraryController.pasteClipboardIntoActive();

        assertEquals(0, activeFolder.getNotes().size());
        assertEquals(0, activeFolder.getSubFolders().size());
    }

    @Test
    void pasteClipboardIntoActive_Folder_Success() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity clipboardItem = new LibraryFolderEntity("name");

        libraryController.setActiveFolder(activeFolder);
        libraryModel.setClipboardItem(clipboardItem);
        libraryController.pasteClipboardIntoActive();

        verify(mockedLibraryDAO).pasteFolder(clipboardItem, activeFolder);
        assertEquals(clipboardItem, activeFolder.getSubFolders().getFirst());
        verify(mockedExplorerModel, times(2)).setItems(anyList());
    }

    @Test
    void pasteClipboardIntoActive_Folder_AlreadyExists() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity clipboardItem = new LibraryFolderEntity("name");

        activeFolder.addSubFolder(clipboardItem);
        libraryController.setActiveFolder(activeFolder);
        libraryModel.setClipboardItem(clipboardItem);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.pasteClipboardIntoActive());
        assertEquals(LibraryError.FOLDER_ALREADY_EXISTS, e.getLibraryError());
    }

    @Test
    void pasteClipboardIntoActive_Folder_IsDescendantOf() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity clipboardItem = new LibraryFolderEntity("name");

        activeFolder.addSubFolder(clipboardItem);
        libraryController.setActiveFolder(clipboardItem);
        libraryModel.setClipboardItem(clipboardItem);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.pasteClipboardIntoActive());
        assertEquals(LibraryError.PASTE_IN_SAME_OR_DESCENDANT, e.getLibraryError());
    }

    @Test
    void pasteClipboardIntoActive_Note_Success() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        NoteMetadata metadata = new LocalNote("newPath");
        LibraryNoteEntity clipboardItem = new LibraryNoteEntity("name", metadata);

        libraryController.setActiveFolder(activeFolder);
        libraryModel.setClipboardItem(clipboardItem);
        libraryController.pasteClipboardIntoActive();

        verify(mockedLibraryDAO).pasteNote(clipboardItem, activeFolder);
        assertEquals(clipboardItem, activeFolder.getNotes().getFirst());
        verify(mockedExplorerModel, times(2)).setItems(anyList());
    }

    @Test
    void pasteClipboardIntoActive_Note_AlreadyExists() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        NoteMetadata metadata = new LocalNote("newPath");
        LibraryNoteEntity clipboardItem = new LibraryNoteEntity("name", metadata);

        activeFolder.addNote(clipboardItem);
        libraryController.setActiveFolder(activeFolder);
        libraryModel.setClipboardItem(clipboardItem);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.pasteClipboardIntoActive());
        assertEquals(LibraryError.NOTE_ALREADY_EXISTS, e.getLibraryError());
    }

    @Test
    void deleteSelectedItemTest_Null() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity deletingFolder = new LibraryFolderEntity("deletingFolder");

        activeFolder.addSubFolder(deletingFolder);
        when(mockedExplorerModel.getSelectedItem()).thenReturn(null);

        libraryController.deleteSelectedItem();

        assertEquals(1, activeFolder.getSubFolders().size());
    }

    @Test
    void deleteSelectedItemTest_Folder() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        LibraryFolderEntity deletingFolder = new LibraryFolderEntity("deletingFolder");

        activeFolder.addSubFolder(deletingFolder);
        libraryModel.changeActiveFolder(activeFolder);

        when(mockedExplorerModel.getSelectedItem()).thenReturn(deletingFolder);

        libraryController.deleteSelectedItem();

        assertEquals(0, activeFolder.getSubFolders().size());
        verify(mockedExplorerModel).deSelectItem();
        verify(mockedExplorerModel).setItems(anyList());
    }

    @Test
    void deleteSelectedItemTest_Note() {
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");
        NoteMetadata metadata = new LocalNote("newPath");
        LibraryNoteEntity deletingNote = new LibraryNoteEntity("deletingNote", metadata);

        activeFolder.addNote(deletingNote);
        libraryModel.changeActiveFolder(activeFolder);

        when(mockedExplorerModel.getSelectedItem()).thenReturn(deletingNote);

        libraryController.deleteSelectedItem();

        assertEquals(0, activeFolder.getNotes().size());
        verify(mockedExplorerModel).deSelectItem();
        verify(mockedExplorerModel).setItems(anyList());
    }

    @Test
    void addSelectedPurchasedNoteToLibrary() {

        BoughtNoteEntity selectedItem = new BoughtNoteEntity(
                "listingId",
                "name",
                "sellerUsername",
                5,
                Instant.now()
        );
        LibraryNoteEntity itemToNote = new LibraryNoteEntity(
                selectedItem.getName(),
                new PurchasedNote(selectedItem.getListingId(), null)
        );
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(mockedLibraryDAO.createNote(anyString(), any(), any())).thenReturn(itemToNote);

        libraryController.setActiveFolder(activeFolder);

        assertDoesNotThrow(libraryController.addSelectedPurchasedNoteToLibrary()::join);
        assertEquals(itemToNote, activeFolder.getNotes().getFirst());
    }

    @Test
    void addSelectedPurchasedNoteToLibrary_NotABoughtNote() {

        StoreListingEntity selectedItem = new StoreListingEntity(
                "listingId",
                "name",
                "sellerUsername",
                5,
                1,
                1,
                "desc"
        );
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        libraryController.setActiveFolder(activeFolder);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.addSelectedPurchasedNoteToLibrary());
        assertEquals(LibraryError.NOT_A_BOUGHT_NOTE, e.getLibraryError());
    }

    @Test
    void downloadNoteFile() throws IOException {

        LibraryNoteEntity selectedItem = new LibraryNoteEntity("name", new PurchasedNote("listingId", null));
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        Path downloaded = Files.write(tempDir.resolve("tmp.pdf"), new byte[1]);

        when(mockedLibraryDAO.createNote(eq("name"), any(), any())).thenCallRealMethod();
        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(mockedNoteFileDAO.getFromServer(anyString())).thenReturn(CompletableFuture.completedFuture(downloaded.toFile()));
        when(mockedNoteFileDAO.saveFile(any(), any())).thenReturn(true);

        libraryController.setActiveFolder(activeFolder);
        activeFolder.addNote(selectedItem);

        try (
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class);
                MockedStatic<Files> mockedFiles = mockStatic(Files.class)
        )
        {

            mockedUtils.when(() -> Utils.getUserPurchasedNoteDir(anyString())).thenReturn(Path.of("testPath"));
            mockedFiles.when(() -> Files.readAllBytes(any())).thenReturn(new byte[1]);

            assertDoesNotThrow(libraryController.downloadNoteFile()::join);
        }

        assertEquals(1, activeFolder.getNotes().size());
        PurchasedNote metadata = assertInstanceOf(PurchasedNote.class, activeFolder.getNotes().getFirst().getMetadata());
        assertEquals(Path.of("testPath").resolve("listingId.pdf").toString(), metadata.path());
    }

    @Test
    void downloadNoteFile_NotANote() {

        LibraryFolderEntity selectedItem = new LibraryFolderEntity("name");

        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.downloadNoteFile());
        assertEquals(LibraryError.NOT_A_NOTE, e.getLibraryError());
    }

    @Test
    void downloadNoteFile_NotABoughtNote() {

        LibraryNoteEntity selectedItem = new LibraryNoteEntity("name", new LocalNote("testPath"));

        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);

        LibraryException e = assertThrows(LibraryException.class, () -> libraryController.downloadNoteFile());
        assertEquals(LibraryError.NOT_A_BOUGHT_NOTE, e.getLibraryError());
    }

    @Test
    void downloadNoteFile_CouldNotGetFile() throws IOException {

        LibraryNoteEntity selectedItem = new LibraryNoteEntity("name", new PurchasedNote("listingId", null));
        LibraryFolderEntity activeFolder = new LibraryFolderEntity("folder");

        Path downloaded = Files.write(tempDir.resolve("tmp.pdf"), new byte[1]);

        when(mockedExplorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(mockedNoteFileDAO.getFromServer(anyString())).thenReturn(CompletableFuture.completedFuture(downloaded.toFile()));
        when(mockedNoteFileDAO.saveFile(any(), any())).thenReturn(false);

        libraryController.setActiveFolder(activeFolder);
        activeFolder.addNote(selectedItem);

        try (
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class);
                MockedStatic<Files> mockedFiles = mockStatic(Files.class)
        )
        {

            mockedUtils.when(() -> Utils.getUserPurchasedNoteDir(anyString())).thenReturn(Path.of("testPath"));
            mockedFiles.when(() -> Files.readAllBytes(any())).thenReturn(new byte[1]);

            CompletionException e = assertThrows(CompletionException.class, libraryController.downloadNoteFile()::join);
            LibraryException libraryException = assertInstanceOf(LibraryException.class, e.getCause());
            assertEquals(LibraryError.COULD_NOT_GET_FILE, libraryException.getLibraryError());
        }
    }
}