package app.services;

import app.daos.classes.ClassesDAO;
import app.daos.classnotes.ClassNotesDAO;
import app.daos.files.FilesDAO;
import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.exceptions.ClassesServiceException;
import app.network.Session;
import dtos.*;
import errors.AddClassNoteError;
import errors.ClassesServiceError;
import errors.CreateClassError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import permissions.Role;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ClassesServiceTest {

    private ClassesDAO classesDAO;
    private ClassNotesDAO classNotesDAO;
    private FilesDAO filesDAO;

    private ClassesService classesService;

    @BeforeEach
    void setUp() {
        classesDAO = mock(ClassesDAO.class);
        classNotesDAO = mock(ClassNotesDAO.class);
        filesDAO = mock(FilesDAO.class);

        classesService = new ClassesService(classesDAO, classNotesDAO, filesDAO);
    }

    @Test
    void performGetClassNoteFile() throws ClassesServiceException {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity noteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(noteEntity);

        byte[] file = new byte[3];
        when(filesDAO.load(anyString())).thenReturn(file);

        GetClassNoteFileResponseDTO response = assertInstanceOf(GetClassNoteFileResponseDTO.class, classesService.performGetClassNoteFile(request, userSession));
        assertEquals(request.requestId(), response.requestId());
        assertEquals(file, response.file());
    }

    @Test
    void performGetClassNoteFile_UserNotLoggedIn() {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassNoteFile(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performGetClassNoteFile_ClassNotFound() {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassNoteFile(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performGetClassNoteFile_UserDoesNotParticipate() {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("otherTeacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassNoteFile(request, userSession));
        assertEquals(ClassesServiceError.USER_DOES_NOT_PARTICIPATE, e.getClassError());
    }

    @Test
    void performGetClassNoteFile_CouldNotFindNote() {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassNoteFile(request, userSession));
        assertEquals(ClassesServiceError.COULD_NOT_FIND_NOTE, e.getClassError());
    }

    @Test
    void performGetClassNoteFile_CouldNotFindNoteFile() {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity noteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(noteEntity);

        when(filesDAO.load(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassNoteFile(request, userSession));
        assertEquals(ClassesServiceError.COULD_NOT_FIND_NOTE_FILE, e.getClassError());
    }

    @Test
    void performDeleteClassNote() throws ClassesServiceException {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity noteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(noteEntity);

        when(classNotesDAO.delete(any())).thenReturn(true);
        when(filesDAO.delete(anyString())).thenReturn(true);

        DeleteClassNoteResponseDTO response = assertInstanceOf(DeleteClassNoteResponseDTO.class, classesService.performDeleteClassNote(request, userSession));
        assertEquals(request.requestId(), response.requestId());
    }

    @Test
    void performDeleteClassNote_UserNotLoggedIn() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }
    @Test
    void performDeleteClassNote_UserCanNotAddNotesInClasses() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.STUDENT);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_ADD_NOTES_IN_CLASSES, e.getClassError());
    }
    @Test
    void performDeleteClassNote_ClassNotFound() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }
    @Test
    void performDeleteClassNote_UserIsNotOwner() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("otherTeacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_IS_NOT_OWNER, e.getClassError());
    }
    @Test
    void performDeleteClassNote_CouldNotFindNote() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.COULD_NOT_FIND_NOTE, e.getClassError());
    }

    @Test
    void performDeleteClassNote_FailedDeletingNote() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity noteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(noteEntity);

        when(classNotesDAO.delete(any())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.FAILED_DELETING_NOTE, e.getClassError());
    }

    @Test
    void performDeleteClassNote_FailedDeletingNoteFile() {
        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                1L,
                "classId",
                "noteId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity noteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        when(classNotesDAO.getNote(anyString(), anyString())).thenReturn(noteEntity);

        when(classNotesDAO.delete(any())).thenReturn(true);
        when(filesDAO.delete(anyString())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClassNote(request, userSession));
        assertEquals(ClassesServiceError.FAILED_DELETING_NOTE_FILE, e.getClassError());
    }

    @Test
    void performAddClassNote() throws ClassesServiceException {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classNotesDAO.add(any())).thenReturn(true);
        when(filesDAO.saveFile(anyString(), any())).thenReturn(true);

        AddClassNoteResponseDTO response = assertInstanceOf(AddClassNoteResponseDTO.class, classesService.performAddClassNote(request, userSession));
        assertEquals(request.requestId(), response.requestId());
    }

    @Test
    void performAddClassNote_UserNotLoggedIn() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performAddClassNote_UserCanNotAddNotesInClasses() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_ADD_NOTES_IN_CLASSES, e.getClassError());
    }

    @Test
    void performAddClassNote_ClassNotFound() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performAddClassNote_UserIsNotOwner() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("otherTeacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.USER_IS_NOT_OWNER, e.getClassError());
    }

    @Test
    void performAddClassNote_NameError() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteNameeeeeeeeeeeeeeeeeeeeeeee",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(AddClassNoteError.NAME_TOO_LONG, e.getClassError());
    }

    @Test
    void performAddClassNote_FileError_FileError() {
        byte[] file = {'%', 'P', 'a', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(AddClassNoteError.FILE_NOT_A_PDF, e.getClassError());
    }

    @Test
    void performAddClassNote_CouldNotAddNote() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classNotesDAO.add(any())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.COULD_NOT_ADD_NOTE, e.getClassError());
    }

    @Test
    void performAddClassNote_CouldNotSaveNoteFile() {
        byte[] file = {'%', 'P', 'D', 'F'};
        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                1L,
                "classId",
                "noteName",
                file
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classNotesDAO.add(any())).thenReturn(true);
        when(filesDAO.saveFile(anyString(), any())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performAddClassNote(request, userSession));
        assertEquals(ClassesServiceError.COULD_NOT_SAVE_NOTE_FILE, e.getClassError());

        verify(classNotesDAO).delete(any());
    }

    @Test
    void performGetClassData() throws ClassesServiceException {
        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        List<ClassNoteEntity> classNoteEntities = List.of(classNoteEntity);
        when(classNotesDAO.getClassNotes(anyString())).thenReturn(classNoteEntities);

        GetClassDataResponseDTO response = assertInstanceOf(GetClassDataResponseDTO.class, classesService.performGetClassData(request, userSession));
        assertEquals(request.requestId(), response.requestId());

        assertEquals(1, response.classNotes().size());
        ClassNoteDTO classNoteDTO = response.classNotes().getFirst();
        assertEquals(classNoteEntity.classId(), classNoteDTO.classId());
        assertEquals(classNoteEntity.id(), classNoteDTO.id());
        assertEquals(classNoteEntity.name(), classNoteDTO.name());

        ClassDTO classDTO = response.selectedClass();
        assertEquals(selectedClass.id(), classDTO.id());
        assertEquals(selectedClass.name(), classDTO.name());
        assertEquals(selectedClass.teacherUsername(), classDTO.teacherUsername());
    }

    @Test
    void performGetClassData_UserNotLoggedIn() {
        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassData(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performGetClassData_UserCanNotCreateClasses() {
        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.MODERATOR);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassData(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES, e.getClassError());
    }

    @Test
    void performGetClassData_ClassNotFound() {
        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassData(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performGetClassData_UserDoesNotParticipate() {
        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("otherTeacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetClassData(request, userSession));
        assertEquals(ClassesServiceError.USER_DOES_NOT_PARTICIPATE, e.getClassError());
    }

    @Test
    void performCreateClass() throws ClassesServiceException {
        CreateClassRequestDTO request = new CreateClassRequestDTO(
                1L,
                "className"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.create(any())).thenReturn(true);

        CreateClassResponseDTO response = assertInstanceOf(CreateClassResponseDTO.class, classesService.performCreateClass(request, userSession));
        assertEquals(request.requestId(), response.requestId());
    }

    @Test
    void performCreateClass_UserNotLoggedIn() {
        CreateClassRequestDTO request = new CreateClassRequestDTO(
                1L,
                "className"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performCreateClass(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performCreateClass_UserCanNotCreateClasses() {
        CreateClassRequestDTO request = new CreateClassRequestDTO(
                1L,
                "className"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.STUDENT);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performCreateClass(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES, e.getClassError());
    }

    @Test
    void performCreateClass_NameError() {
        CreateClassRequestDTO request = new CreateClassRequestDTO(
                1L,
                "classNameeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performCreateClass(request, userSession));
        assertEquals(CreateClassError.NAME_TOO_LONG, e.getClassError());
    }

    @Test
    void performCreateClass_FailedCreatingClass() {
        CreateClassRequestDTO request = new CreateClassRequestDTO(
                1L,
                "className"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.create(any())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performCreateClass(request, userSession));
        assertEquals(ClassesServiceError.FAILED_CREATING_CLASS, e.getClassError());
    }

    @Test
    void performGetCreatedClasses() throws ClassesServiceException {
        GetCreatedClassesRequestDTO request = new GetCreatedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity classEntity = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        List<ClassEntity> createdClasses = List.of(classEntity);

        when(classesDAO.getTeacherClasses(anyString())).thenReturn(createdClasses);

        GetCreatedClassesResponseDTO response = assertInstanceOf(GetCreatedClassesResponseDTO.class, classesService.performGetCreatedClasses(request, userSession));
        assertEquals(request.requestId(), response.requestId());
        assertEquals(1, response.createdClasses().size());
        ClassDTO classDTO = response.createdClasses().getFirst();
        assertEquals(classEntity.id(), classDTO.id());
        assertEquals(classEntity.name(), classDTO.name());
        assertEquals(classEntity.teacherUsername(), classDTO.teacherUsername());
    }

    @Test
    void performGetCreatedClasses_UserNotLoggedIn() {
        GetCreatedClassesRequestDTO request = new GetCreatedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetCreatedClasses(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performGetCreatedClasses_UserCanNotCreateClasses() {
        GetCreatedClassesRequestDTO request = new GetCreatedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetCreatedClasses(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES, e.getClassError());
    }

    @Test
    void performDeleteClass() throws ClassesServiceException {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        List<ClassNoteEntity> classNoteEntities = List.of(classNoteEntity);
        when(classNotesDAO.getClassNotes(anyString())).thenReturn(classNoteEntities);

        when(classesDAO.delete(anyString())).thenReturn(true);

        DeleteClassResponseDTO response = assertInstanceOf(DeleteClassResponseDTO.class, classesService.performDeleteClass(request, userSession));
        assertEquals(request.requestId(), response.requestId());

        verify(filesDAO).delete(anyString());
        verify(classNotesDAO).deleteForClass(anyString());
    }

    @Test
    void performDeleteClass_UserNotLoggedIn() {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClass(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performDeleteClass_UserCanNotManageClasses() {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.STUDENT);
        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClass(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_MANAGE_CLASSES, e.getClassError());
    }

    @Test
    void performDeleteClass_ClassNotFound() {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        when(classesDAO.get(anyString())).thenReturn(null);
        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClass(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performDeleteClass_UserIsNotOwner() {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("otherTeacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClass(request, userSession));
        assertEquals(ClassesServiceError.USER_IS_NOT_OWNER, e.getClassError());
    }

    @Test
    void performDeleteClass_FailedDeletingClass() {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("teacher", Role.TEACHER);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "noteId",
                "classId",
                "noteName"
        );
        List<ClassNoteEntity> classNoteEntities = List.of(classNoteEntity);
        when(classNotesDAO.getClassNotes(anyString())).thenReturn(classNoteEntities);

        when(classesDAO.delete(anyString())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performDeleteClass(request, userSession));
        assertEquals(ClassesServiceError.FAILED_DELETING_CLASS, e.getClassError());
    }

    @Test
    void performJoinClass() throws ClassesServiceException {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(false);
        when(classesDAO.addParticipant(any())).thenReturn(true);

        JoinClassResponseDTO response = assertInstanceOf(JoinClassResponseDTO.class, classesService.performJoinClass(request, userSession));
        assertEquals(request.requestId(), response.requestId());
    }

    @Test
    void performJoinClass_UserNotLoggedIn() {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performJoinClass(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performJoinClass_UserCanNotJoinClasses() {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.MODERATOR);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performJoinClass(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES, e.getClassError());
    }

    @Test
    void performJoinClass_ClassNotFound() {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performJoinClass(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performJoinClass_UserAlreadyParticipates() {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(true);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performJoinClass(request, userSession));
        assertEquals(ClassesServiceError.USER_ALREADY_PARTICIPATES, e.getClassError());
    }

    @Test
    void performJoinClass_FailedAddingParticipations() {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(false);
        when(classesDAO.addParticipant(any())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performJoinClass(request, userSession));
        assertEquals(ClassesServiceError.FAILED_ADDING_PARTICIPATION, e.getClassError());
    }

    @Test
    void performGetJoinedClasses() throws ClassesServiceException {
        GetJoinedClassesRequestDTO request = new GetJoinedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity joinedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.getJoinedClasses(anyString())).thenReturn(List.of(joinedClass));

        GetJoinedClassesResponseDTO response = assertInstanceOf(GetJoinedClassesResponseDTO.class, classesService.performGetJoinedClasses(request, userSession));
        assertEquals(request.requestId(), response.requestId());
        assertEquals(1, response.joinedClasses().size());
        ClassDTO classDTO = response.joinedClasses().getFirst();
        assertEquals(joinedClass.id(), classDTO.id());
        assertEquals(joinedClass.name(), classDTO.name());
        assertEquals(joinedClass.teacherUsername(), classDTO.teacherUsername());
    }

    @Test
    void performGetJoinedClasses_UserNotLoggedIn() {
        GetJoinedClassesRequestDTO request = new GetJoinedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetJoinedClasses(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performGetJoinedClasses_UserCanNotJoinClasses() {
        GetJoinedClassesRequestDTO request = new GetJoinedClassesRequestDTO(
                1L
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.MODERATOR);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performGetJoinedClasses(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES, e.getClassError());
    }

    @Test
    void performQuitClass() throws ClassesServiceException {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(true);
        when(classesDAO.removeParticipant(anyString(), anyString())).thenReturn(true);

        QuitClassResponseDTO response = assertInstanceOf(QuitClassResponseDTO.class, classesService.performQuitClass(request, userSession));
        assertEquals(request.requestId(), response.requestId());
    }

    @Test
    void performQuitClass_UserNotLoggedIn() {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performQuitClass(request, userSession));
        assertEquals(ClassesServiceError.USER_NOT_LOGGED_IN, e.getClassError());
    }

    @Test
    void performQuitClass_UserCanNotJoinClasses() {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.MODERATOR);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performQuitClass(request, userSession));
        assertEquals(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES, e.getClassError());
    }

    @Test
    void performQuitClass_ClassNotFound() {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        when(classesDAO.get(anyString())).thenReturn(null);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performQuitClass(request, userSession));
        assertEquals(ClassesServiceError.CLASS_NOT_FOUND, e.getClassError());
    }

    @Test
    void performQuitClass_UserDoesNotParticipate() {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performQuitClass(request, userSession));
        assertEquals(ClassesServiceError.USER_DOES_NOT_PARTICIPATE, e.getClassError());
    }

    @Test
    void performQuitClass_FailedRemovingParticipation() {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                1L,
                "classId"
        );

        Session userSession = new Session();
        userSession.logIn("username", Role.STUDENT);

        ClassEntity selectedClass = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );
        when(classesDAO.get(anyString())).thenReturn(selectedClass);

        when(classesDAO.participates(anyString(), anyString())).thenReturn(true);
        when(classesDAO.removeParticipant(anyString(), anyString())).thenReturn(false);

        ClassesServiceException e = assertThrows(ClassesServiceException.class, () -> classesService.performQuitClass(request, userSession));
        assertEquals(ClassesServiceError.FAILED_REMOVING_PARTICIPATION, e.getClassError());
    }
}