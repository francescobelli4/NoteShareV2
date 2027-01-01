package app.appcontrollers;

import app.beans.AddNoteBean;
import app.beans.GetClassNoteFileBean;
import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.exceptions.ClassException;
import app.models.classmodel.ClassesModel;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.network.ConnectionManager;
import app.utils.Utils;
import dtos.*;
import errors.AddClassNoteError;
import errors.ClassesServiceError;
import errors.DeleteClassError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.invocation.InvocationOnMock;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClassesControllerTest {

    @TempDir
    Path tempDir;

    private ExplorerModel explorerModel;
    private ClassesModel classesModel;
    private ClassesController classesController;

    @BeforeEach
    void setUp() {
        explorerModel = mock(ExplorerModel.class);
        classesModel = mock(ClassesModel.class);
        classesController = new ClassesController(explorerModel, classesModel);
    }

    @Test
    void performGetClassNoteFile() throws IOException {

        byte[] fileBytes = {0x15, 0x43, 's'};
        GetClassNoteFileResponseDTO response = new GetClassNoteFileResponseDTO(1L, fileBytes);

        try (
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class);
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class, InvocationOnMock::callRealMethod);
        ) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetClassNoteFileRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));
            mockedUtils.when(Utils::getTempDir).thenReturn(tempDir);

            GetClassNoteFileBean getClassNoteFileBean = new GetClassNoteFileBean(
                    "classId",
                    "noteId"
            );

            CompletableFuture<File> fileCompletableFuture = classesController.performGetClassNoteFile(getClassNoteFileBean);
            File file = assertDoesNotThrow(fileCompletableFuture::join);

            assertNotNull(file);
            assertEquals("noteId.pdf", file.getName());
            assertArrayEquals(fileBytes, Files.readAllBytes(file.toPath()));
        }
    }

    @Test
    void performGetClassNoteFile_CreateFileError() {

        byte[] fileBytes = {0x15, 0x43, 's'};
        GetClassNoteFileResponseDTO response = new GetClassNoteFileResponseDTO(1L, fileBytes);

        try (
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class);
                MockedStatic<Utils> mockedUtils = mockStatic(Utils.class);
        ) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetClassNoteFileRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));
            mockedUtils.when(Utils::getTempDir).thenReturn(tempDir);
            mockedUtils.when(() -> Utils.createFile(any(Path.class), any(byte[].class))).thenThrow(new IOException("disk error"));

            GetClassNoteFileBean getClassNoteFileBean = new GetClassNoteFileBean(
                    "classId",
                    "noteId"
            );

            CompletableFuture<File> fileCompletableFuture = classesController.performGetClassNoteFile(getClassNoteFileBean);
            CompletionException e = assertThrows(CompletionException.class, fileCompletableFuture::join);

            ClassException cause = assertInstanceOf(ClassException.class, e.getCause());
            assertEquals(ClassesServiceError.COULD_NOT_SAVE_NOTE_FILE, cause.getClassError());
        }
    }

    @Test
    void performDeleteSelectedClassNote() {

        ClassNoteEntity selectedItem = new ClassNoteEntity(
                "name",
                "id",
                "classId"
        );

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        DeleteClassNoteResponseDTO response = new DeleteClassNoteResponseDTO(
                1L
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(classesModel.getSelectedClass()).thenReturn(selectedClass);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(DeleteClassNoteRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performDeleteSelectedClassNote()::join);
        }
    }

    @Test
    void performDeleteSelectedClassNote_ItemIsNotAClassNote() {

        ClassEntity selectedItem = new ClassEntity(
                "name",
                "id",
                "classId"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        ClassException e = assertThrows(ClassException.class, () -> classesController.performDeleteSelectedClassNote());
        assertEquals(ClassesServiceError.ITEM_IS_NOT_A_CLASS_NOTE, e.getClassError());
    }

    @Test
    void performDeleteSelectedClassNote_NoClassSelected() {

        ClassNoteEntity selectedItem = new ClassNoteEntity(
                "name",
                "id",
                "classId"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);
        when(classesModel.getSelectedClass()).thenReturn(null);

        ClassException e = assertThrows(ClassException.class, () -> classesController.performDeleteSelectedClassNote());
        assertEquals(AddClassNoteError.NO_CLASS_SELECTED, e.getClassError());
    }

    @Test
    void performAddClassNote() {

        byte[] pdfHeader = {'%', 'P', 'D', 'F'};

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        AddClassNoteResponseDTO response = new AddClassNoteResponseDTO(
                1L
        );

        when(classesModel.getSelectedClass()).thenReturn(selectedClass);

        try (
                MockedStatic<Files> mockedFiles = mockStatic(Files.class);
                MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)
        ) {
            mockedFiles.when(() -> Files.readAllBytes(any())).thenReturn(pdfHeader);
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(AddClassNoteRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            AddNoteBean addNoteBean = new AddNoteBean(
                    "name",
                    "path"
            );
            assertDoesNotThrow(classesController.performAddClassNote(addNoteBean)::join);
        }
    }

    @Test
    void performAddClassNote_NoClassSelected() {

        AddNoteBean addNoteBean = new AddNoteBean(
                "name",
                "path"
        );
        when(classesModel.getSelectedClass()).thenReturn(null);

        ClassException e = assertThrows(ClassException.class, () -> classesController.performAddClassNote(addNoteBean));
        assertEquals(AddClassNoteError.NO_CLASS_SELECTED, e.getClassError());
    }

    @Test
    void performAddClassNote_CouldNotReadFile() {


        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        when(classesModel.getSelectedClass()).thenReturn(selectedClass);

        try (
                MockedStatic<Files> mockedFiles = mockStatic(Files.class)
        ) {
            mockedFiles.when(() -> Files.readAllBytes(any())).thenThrow(new IOException("..."));

            AddNoteBean addNoteBean = new AddNoteBean(
                    "name",
                    "path"
            );
            ClassException e = assertThrows(ClassException.class, () -> classesController.performAddClassNote(addNoteBean));
            assertEquals(AddClassNoteError.COULD_NOT_READ_FILE, e.getClassError());
        }
    }

    @Test
    void performAddClassNote_FileNotAPDF() {

        byte[] pdfHeader = {'%', 'P', 'D', 'X'};

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        when(classesModel.getSelectedClass()).thenReturn(selectedClass);

        try (
                MockedStatic<Files> mockedFiles = mockStatic(Files.class)
        ) {
            mockedFiles.when(() -> Files.readAllBytes(any())).thenReturn(pdfHeader);

            AddNoteBean addNoteBean = new AddNoteBean(
                    "name",
                    "path"
            );
            ClassException e = assertThrows(ClassException.class, () -> classesController.performAddClassNote(addNoteBean));
            assertEquals(AddClassNoteError.FILE_NOT_A_PDF, e.getClassError());
        }
    }

    @Test
    void performCreateClass() {

        CreateClassResponseDTO response = new CreateClassResponseDTO(
                1L,
                "classId"
        );

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(CreateClassRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performCreateClass("className")::join);
        }
    }

    @Test
    void performGetClassData() {

        ClassDTO classDTO = new ClassDTO(
                "classId",
                "className",
                "teacher"
        );

        ClassNoteDTO classNoteDTO = new ClassNoteDTO(
                "noteId",
                "classId",
                "name"
        );
        List<ClassNoteDTO> noteDTOS = List.of(classNoteDTO);

        GetClassDataResponseDTO response = new GetClassDataResponseDTO(
                1L,
                classDTO,
                noteDTOS
        );

        when(explorerModel.getMode()).thenReturn(ExplorerMode.MANAGE_CLASSES);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetClassDataRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            ArgumentCaptor<ClassEntity> classCaptor = ArgumentCaptor.forClass(ClassEntity.class);
            ArgumentCaptor<List<ClassNoteEntity>> notesCaptor = ArgumentCaptor.forClass(List.class);

            assertDoesNotThrow(classesController.performGetClassData("classId")::join);

            verify(classesModel).setSelectedClass(classCaptor.capture(), notesCaptor.capture());
            verify(explorerModel).setItems(notesCaptor.capture());

            ClassEntity selectedClass = classCaptor.getValue();
            assertEquals(classDTO.id(), selectedClass.getId());
            assertEquals(classDTO.name(), selectedClass.getName());
            assertEquals(classDTO.teacherUsername(), selectedClass.getTeacherUsername());

            List<ClassNoteEntity> notes = notesCaptor.getValue();
            assertEquals(1, notes.size());
            ClassNoteEntity note = notes.getFirst();
            assertEquals(classNoteDTO.classId(), note.getClassId());
            assertEquals(classNoteDTO.id(), note.getId());
            assertEquals(classNoteDTO.name(), note.getName());
        }
    }

    @Test
    void performGetCreatedClasses() {

        ClassDTO classDTO = new ClassDTO(
                "id",
                "name",
                "teacher"
        );
        List<ClassDTO> classDTOS = List.of(classDTO);

        GetCreatedClassesResponseDTO response = new GetCreatedClassesResponseDTO(
                1L,
                classDTOS
        );

        when(explorerModel.getMode()).thenReturn(ExplorerMode.MANAGE_CLASSES);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetCreatedClassesRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performGetCreatedClasses()::join);

            ArgumentCaptor<List<ClassEntity>> captor = ArgumentCaptor.forClass(List.class);

            verify(classesModel).setClasses(captor.capture());
            verify(explorerModel).setItems(captor.capture());

            List<ClassEntity> createdClasses = captor.getValue();
            assertEquals(1, createdClasses.size());
            ClassEntity createdClass = createdClasses.getFirst();
            assertEquals(classDTO.id(), createdClass.getId());
            assertEquals(classDTO.name(), createdClass.getName());
            assertEquals(classDTO.teacherUsername(), createdClass.getTeacherUsername());
        }
    }

    @Test
    void performDeleteSelectedClass() {
        ClassEntity selectedItem = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        DeleteClassResponseDTO response = new DeleteClassResponseDTO(1L);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(DeleteClassRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performDeleteSelectedClass()::join);
        }
    }

    @Test
    void performDeleteSelectedClass_ItemIsNotAClassEntity() {
        ClassNoteEntity selectedItem = new ClassNoteEntity(
                "id",
                "name",
                "teacher"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        ClassException e = assertThrows(ClassException.class, () -> classesController.performDeleteSelectedClass());
        assertEquals(DeleteClassError.ITEM_IS_NOT_CLASSENTITY, e.getClassError());
    }

    @Test
    void performJoinClass() {

        JoinClassResponseDTO response = new JoinClassResponseDTO(1L);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {
            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(JoinClassRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performJoinClass("classId")::join);
        }
    }

    @Test
    void performQuitSelectedClass() {

        ClassEntity selectedItem = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        QuitClassResponseDTO response = new QuitClassResponseDTO(1L);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(QuitClassRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performQuitSelectedClass()::join);
        }
    }

    @Test
    void performQuitSelectedClass_ItemIsNotAClassEntity() {

        ClassNoteEntity selectedItem = new ClassNoteEntity(
                "id",
                "name",
                "teacher"
        );

        when(explorerModel.getSelectedItem()).thenReturn(selectedItem);

        ClassException e = assertThrows(ClassException.class, () -> classesController.performQuitSelectedClass());
        assertEquals(ClassesServiceError.ITEM_IS_NOT_A_CLASS_ENTITY, e.getClassError());
    }

    @Test
    void performGetJoinedClasses() {
        ClassDTO classDTO = new ClassDTO(
                "id",
                "name",
                "teacher"
        );
        List<ClassDTO> classDTOS = List.of(classDTO);

        GetJoinedClassesResponseDTO response = new GetJoinedClassesResponseDTO(
                1L,
                classDTOS
        );

        when(explorerModel.getMode()).thenReturn(ExplorerMode.MY_CLASSES);

        try (MockedStatic<ConnectionManager> mockedCM = mockStatic(ConnectionManager.class)) {

            mockedCM.when(ConnectionManager::nextRequestId).thenReturn(1L);
            mockedCM.when(() -> ConnectionManager.sendAsync(any(GetJoinedClassesRequestDTO.class))).thenReturn(CompletableFuture.completedFuture(response));

            assertDoesNotThrow(classesController.performGetJoinedClasses()::join);

            ArgumentCaptor<List<ClassEntity>> captor = ArgumentCaptor.forClass(List.class);

            verify(classesModel).setClasses(captor.capture());
            verify(explorerModel).setItems(captor.capture());

            List<ClassEntity> createdClasses = captor.getValue();
            assertEquals(1, createdClasses.size());
            ClassEntity createdClass = createdClasses.getFirst();
            assertEquals(classDTO.id(), createdClass.getId());
            assertEquals(classDTO.name(), createdClass.getName());
            assertEquals(classDTO.teacherUsername(), createdClass.getTeacherUsername());
        }
    }

    @Test
    void resetSelectedClass() {
        classesController.resetSelectedClass();
        verify(classesModel).reset();
    }

    @Test
    void getSelectedClassId() {

        ClassEntity selectedItem = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        when(classesModel.getSelectedClass()).thenReturn(selectedItem);

        assertEquals(selectedItem.getId(), classesController.getSelectedClassId());

        when(classesModel.getSelectedClass()).thenReturn(null);

        assertNull(classesController.getSelectedClassId());
    }
}