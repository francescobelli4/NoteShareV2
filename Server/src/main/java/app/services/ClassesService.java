package app.services;

import app.daos.classes.ClassesDAO;
import app.daos.classnotes.ClassNotesDAO;
import app.daos.files.FilesDAO;
import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.exceptions.ClassesServiceException;
import app.network.Session;
import dtos.*;
import errors.ClassesServiceError;
import permissions.Permission;

import java.util.*;

public class ClassesService {

    private final ClassesDAO classesDAO;
    private final ClassNotesDAO classNotesDAO;
    private final FilesDAO filesDAO;

    public ClassesService(ClassesDAO classesDAO, ClassNotesDAO classNotesDAO, FilesDAO filesDAO) {
        this.classesDAO = classesDAO;
        this.classNotesDAO = classNotesDAO;
        this.filesDAO = filesDAO;
    }

    public Response performDeleteClassNote(DeleteClassNoteRequestDTO deleteClassNoteRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.UPLOAD_NOTES_IN_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_ADD_NOTES_IN_CLASSES);

        ClassEntity selectedClass = classesDAO.get(deleteClassNoteRequestDTO.classId());
        if (selectedClass == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);
        if (!Objects.equals(selectedClass.teacherUsername(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_IS_NOT_OWNER);

        ClassNoteEntity classNoteEntity = classNotesDAO.getNote(selectedClass.id(), deleteClassNoteRequestDTO.noteId());
        if (classNoteEntity == null) throw new ClassesServiceException(ClassesServiceError.COULD_NOT_FIND_NOTE);

        if (!classNotesDAO.delete(classNoteEntity)) throw new ClassesServiceException(ClassesServiceError.FAILED_DELETING_NOTE);

        if (!filesDAO.delete(classNoteEntity.id())) throw new ClassesServiceException(ClassesServiceError.FAILED_DELETING_NOTE_FILE);

        return new DeleteClassNoteResponseDTO(deleteClassNoteRequestDTO.requestId());
    }

    public Response performAddClassNote(AddClassNoteRequestDTO addClassNoteRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.UPLOAD_NOTES_IN_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_ADD_NOTES_IN_CLASSES);

        ClassEntity selectedClass = classesDAO.get(addClassNoteRequestDTO.classId());
        if (selectedClass == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);
        if (!Objects.equals(selectedClass.teacherUsername(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_IS_NOT_OWNER);

        ClassNoteEntity newNote = new ClassNoteEntity(
                UUID.randomUUID().toString(),
                addClassNoteRequestDTO.classId(),
                addClassNoteRequestDTO.noteName()
        );

        if (!classNotesDAO.add(newNote)) throw new ClassesServiceException(ClassesServiceError.COULD_NOT_ADD_NOTE);
        if (!filesDAO.saveFile(newNote.id(), addClassNoteRequestDTO.file())) {
            classNotesDAO.delete(newNote);
            throw new ClassesServiceException(ClassesServiceError.COULD_NOT_SAVE_NOTE_FILE);
        }

        return new AddClassNoteResponseDTO(addClassNoteRequestDTO.requestId());
    }

    public Response performGetClassData(GetClassDataRequestDTO getClassDataRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.JOIN_CLASSES) && !userSession.hasPermission(Permission.MANAGE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES);

        ClassEntity selectedClass = classesDAO.get(getClassDataRequestDTO.classId());
        if (selectedClass == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);

        List<ClassNoteEntity> classNotes = classNotesDAO.getClassNotes(getClassDataRequestDTO.classId());
        List<ClassNoteDTO> classNotesDTOs = new ArrayList<>();

        for (ClassNoteEntity classNoteEntity : classNotes) {
            classNotesDTOs.add(new ClassNoteDTO(
                    classNoteEntity.id(),
                    classNoteEntity.classId(),
                    classNoteEntity.name()
            ));
        }

        ClassDTO selectedClassDTO = new ClassDTO(
                selectedClass.id(),
                selectedClass.name(),
                selectedClass.teacherUsername()
        );

        return new GetClassDataResponseDTO(getClassDataRequestDTO.requestId(), selectedClassDTO, classNotesDTOs);
    }

    public Response performCreateClass(CreateClassRequestDTO createClassRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.CREATE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES);

        String id = UUID.randomUUID().toString();
        ClassEntity classEntity = new ClassEntity(
                id,
                createClassRequestDTO.className(),
                userSession.getUsername()
        );

        if (!classesDAO.create(classEntity)) throw new ClassesServiceException(ClassesServiceError.FAILED_CREATING_CLASS);

        return new CreateClassResponseDTO(createClassRequestDTO.requestId(), id);
    }

    public Response performGetCreatedClasses(GetCreatedClassesRequestDTO getCreatedClassesRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.CREATE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES);

        List<ClassDTO> dtos = new ArrayList<>();

        for (ClassEntity classEntity : classesDAO.getTeacherClasses(userSession.getUsername())) {
            dtos.add(new ClassDTO(
                    classEntity.id(),
                    classEntity.name(),
                    classEntity.teacherUsername()
            ));
        }

        return new GetCreatedClassesResponseDTO(getCreatedClassesRequestDTO.requestId(), dtos);
    }

    public Response performDeleteClass(DeleteClassRequestDTO deleteClassRequestDTO, Session userSession) throws ClassesServiceException {

        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.MANAGE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_MANAGE_CLASSES);

        ClassEntity classEntity = classesDAO.get(deleteClassRequestDTO.classId());
        if (classEntity == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);
        if (!Objects.equals(classEntity.teacherUsername(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_IS_NOT_OWNER);

        for (ClassNoteEntity classNoteEntity : classNotesDAO.getClassNotes(classEntity.id())) {
            filesDAO.delete(classNoteEntity.id());
        }

        classNotesDAO.deleteForClass(classEntity.id());

        if (!classesDAO.delete(deleteClassRequestDTO.classId())) throw new ClassesServiceException(ClassesServiceError.FAILED_DELETING_CLASS);

        return new DeleteClassResponseDTO(deleteClassRequestDTO.requestId());
    }
}
