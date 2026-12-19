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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;

class DemoNoteFileDAOTest {

    @TempDir
    Path tempDir;
    private final DemoNoteFileDAO demoNoteFileDAO = new DemoNoteFileDAO();

    @Test
    void getFile_LocalNote_Exists() throws IOException, ExecutionException, InterruptedException {

        Path pdfFile = Files.writeString(tempDir.resolve("temp.pdf"), "x");
        LibraryNoteEntity libraryNoteEntity = new LibraryNoteEntity("name", new LocalNote(pdfFile.toString()));

        assertEquals(pdfFile.toFile(), demoNoteFileDAO.getFile(libraryNoteEntity).get());
    }

    @Test
    void getFile_LocalNote_NotExists() {
        LibraryNoteEntity libraryNoteEntity = new LibraryNoteEntity("name", new LocalNote("notexists.pdf"));

        CompletableFuture<File> fileFuture = demoNoteFileDAO.getFile(libraryNoteEntity);
        CompletionException ex = assertThrows(CompletionException.class, fileFuture::join);

        LibraryException cause = assertInstanceOf(LibraryException.class, ex.getCause());
        assertEquals(LibraryError.COULD_NOT_GET_FILE, cause.getLibraryError());
    }

    @Test
    void getFile_PurchasedNote_Exists() throws IOException, ExecutionException, InterruptedException {

        Path pdfFile = Files.writeString(tempDir.resolve("temp.pdf"), "x");
        LibraryNoteEntity libraryNoteEntity = new LibraryNoteEntity("name", new PurchasedNote("listingId", pdfFile.toString()));

        assertEquals(pdfFile.toFile(), demoNoteFileDAO.getFile(libraryNoteEntity).get());
    }

    @Test
    void getFile_PurchasedNote_NotExists() throws IOException {

        LibraryNoteEntity libraryNoteEntity = new LibraryNoteEntity("name", new PurchasedNote("listingId", "notexists.pdf"));
        byte[] f = new byte[1];
        f[0] = 5;
        GetBoughtNoteFileResponseDTO response = new GetBoughtNoteFileResponseDTO(
                1L,
                "listingId",
                f
        );

        try (
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class);
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class, /* Making sure the file gets created in tempDir...*/InvocationOnMock::callRealMethod)
        ) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetBoughtNoteFileRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));
            mockedUtils.when(Utils::getTempDir).thenReturn(tempDir);

            CompletableFuture<File> fileFuture = demoNoteFileDAO.getFile(libraryNoteEntity);
            File file = fileFuture.join();
            assertEquals("listingId.pdf", file.getName());
            assertArrayEquals(f, Files.readAllBytes(file.toPath()));
        }
    }

    @Test
    void getFile_PurchasedNote_NotExists_Failure() {

        LibraryNoteEntity libraryNoteEntity = new LibraryNoteEntity("name", new PurchasedNote("listingId", "notexists.pdf"));
        byte[] f = new byte[1];
        f[0] = 5;
        GetBoughtNoteFileResponseDTO response = new GetBoughtNoteFileResponseDTO(
                1L,
                "listingId",
                f
        );

        try (
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class);
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class, /* Making sure the file gets created in tempDir...*/InvocationOnMock::callRealMethod)
        ) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetBoughtNoteFileRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));
            mockedUtils.when(Utils::getTempDir).thenReturn(tempDir);
            mockedUtils.when(() -> Utils.createFile(any(Path.class), any(byte[].class))).thenThrow(new IOException("_"));

            CompletableFuture<File> fileFuture = demoNoteFileDAO.getFile(libraryNoteEntity);
            CompletionException e = assertThrows(CompletionException.class, fileFuture::join);

            LibraryException libraryException = assertInstanceOf(LibraryException.class, e.getCause());
            assertEquals(LibraryError.COULD_NOT_GET_FILE, libraryException.getLibraryError());
        }
    }

    @Test
    void saveFile() {
        assertTrue(demoNoteFileDAO.saveFile(tempDir.resolve("a.pdf"), new byte[1]));
    }
}