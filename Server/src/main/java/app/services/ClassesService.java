package app.services;

import app.daos.classes.ClassesDAO;
import app.daos.classnotes.ClassNotesDAO;
import app.daos.files.FilesDAO;
import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.entities.ClassParticipationEntity;
import app.exceptions.ClassesServiceException;
import app.network.Session;
import dtos.*;
import errors.AddClassNoteError;
import errors.ClassesServiceError;
import errors.CreateClassError;
import permissions.Permission;
import utils.ClassRules;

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

    /**
     * This function should retrieve a ClassNoteEntity's PDF file and send it to the client
     * @param getClassNoteFileRequestDTO the received DTO
     * @param userSession this client's session
     * @return a GetClassNoteFileResponseDTO containing the PDF file
     * @throws ClassesServiceException in case of errors
     */
    public Response performGetClassNoteFile(GetClassNoteFileRequestDTO getClassNoteFileRequestDTO, Session userSession) throws ClassesServiceException {

        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);

        ClassEntity selectedClass = classesDAO.get(getClassNoteFileRequestDTO.classId());
        if (selectedClass == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);
        if (!(Objects.equals(selectedClass.teacherUsername(), userSession.getUsername())) && !classesDAO.participates(selectedClass.id(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_DOES_NOT_PARTICIPATE);

        ClassNoteEntity noteEntity = classNotesDAO.getNote(selectedClass.id(), getClassNoteFileRequestDTO.noteId());
        if (noteEntity == null) throw new ClassesServiceException(ClassesServiceError.COULD_NOT_FIND_NOTE);

        byte[] file = filesDAO.load(noteEntity.id());
        if (file == null) throw new ClassesServiceException(ClassesServiceError.COULD_NOT_FIND_NOTE_FILE);

        return new GetClassNoteFileResponseDTO(getClassNoteFileRequestDTO.requestId(), file);
    }

    /**
     * This function should delete a class note from a class. It should also delete the PDF file.
     * @param deleteClassNoteRequestDTO the received DTO
     * @param userSession this client's session
     * @return a DeleteClassNoteResponseDTO that confirms the deletion to the client
     * @throws ClassesServiceException in case of errors
     */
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

    /**
     * This function should add a new ClassNoteEntity to the specified class and save its PDF file
     * @param addClassNoteRequestDTO the received DTO
     * @param userSession this client's session
     * @return a AddClassNoteResponseDTO to confirm the operation
     * @throws ClassesServiceException in case of errors
     */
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

        Optional<AddClassNoteError> nameError = ClassRules.isNoteNameValid(addClassNoteRequestDTO.noteName());
        if (nameError.isPresent()) throw new ClassesServiceException(nameError.get());

        Optional<AddClassNoteError> fileError = ClassRules.isFileValid(addClassNoteRequestDTO.file());
        if (fileError.isPresent()) throw new ClassesServiceException(fileError.get());

        if (!classNotesDAO.add(newNote)) throw new ClassesServiceException(ClassesServiceError.COULD_NOT_ADD_NOTE);
        if (!filesDAO.saveFile(newNote.id(), addClassNoteRequestDTO.file())) {
            classNotesDAO.delete(newNote);
            throw new ClassesServiceException(ClassesServiceError.COULD_NOT_SAVE_NOTE_FILE);
        }

        return new AddClassNoteResponseDTO(addClassNoteRequestDTO.requestId());
    }

    /**
     * This function should retrieve a class' data (class details + class notes details) to the client.
     * @param getClassDataRequestDTO the received DTO
     * @param userSession this client's session
     * @return a GetClassDataResponseDTO containing the details
     * @throws ClassesServiceException in case of errors
     */
    public Response performGetClassData(GetClassDataRequestDTO getClassDataRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.JOIN_CLASSES) && !userSession.hasPermission(Permission.MANAGE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES);

        ClassEntity selectedClass = classesDAO.get(getClassDataRequestDTO.classId());
        if (selectedClass == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);

        if (!(Objects.equals(selectedClass.teacherUsername(), userSession.getUsername())) && !classesDAO.participates(selectedClass.id(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_DOES_NOT_PARTICIPATE);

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

    /**
     * This function should create a new ClassEntity.
     * @param createClassRequestDTO the received DTO
     * @param userSession this client's session
     * @return a CreateClassResponseDTO to confirm the operation
     * @throws ClassesServiceException in case of errors
     */
    public Response performCreateClass(CreateClassRequestDTO createClassRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.CREATE_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_CREATE_CLASSES);

        Optional<CreateClassError> nameError = ClassRules.isClassNameValid(createClassRequestDTO.className());
        if (nameError.isPresent()) throw new ClassesServiceException(nameError.get());

        String id = UUID.randomUUID().toString();
        ClassEntity classEntity = new ClassEntity(
                id,
                createClassRequestDTO.className(),
                userSession.getUsername()
        );

        if (!classesDAO.create(classEntity)) throw new ClassesServiceException(ClassesServiceError.FAILED_CREATING_CLASS);

        return new CreateClassResponseDTO(createClassRequestDTO.requestId(), id);
    }

    /**
     * This function should retrieve a list of this user's created classes to the client.
     * @param getCreatedClassesRequestDTO the received DTO
     * @param userSession this client's session
     * @return a GetCreatedClassesResponseDTO with the list of created classes
     * @throws ClassesServiceException in case of errors
     */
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

    /**
     * This function should delete a class and its contents
     * @param deleteClassRequestDTO the received DTO
     * @param userSession this client's session
     * @return a DeleteClassResponseDTO to confirm the operation
     * @throws ClassesServiceException in case of errors
     */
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

    /**
     * This function should add a new participation to a class
     * @param joinClassRequestDTO the received DTO
     * @param userSession this client's session
     * @return a JoinClassResponseDTO that confirms the operation
     * @throws ClassesServiceException in case of errors
     */
    public Response performJoinClass(JoinClassRequestDTO joinClassRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.JOIN_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES);

        ClassEntity classEntity = classesDAO.get(joinClassRequestDTO.classId());
        if (classEntity == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);

        if (classesDAO.participates(joinClassRequestDTO.classId(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_ALREADY_PARTICIPATES);

        ClassParticipationEntity classParticipationEntity = new ClassParticipationEntity(
                joinClassRequestDTO.classId(),
                userSession.getUsername()
        );

        if (!classesDAO.addParticipant(classParticipationEntity)) throw new ClassesServiceException(ClassesServiceError.FAILED_ADDING_PARTICIPATION);

        return new JoinClassResponseDTO(joinClassRequestDTO.requestId());
    }

    /**
     * This function should retrieve a list of this user's joined classes
     * @param getJoinedClassesRequestDTO the received DTO
     * @param userSession this client's session
     * @return a GetJoinedClassesResponseDTO that contains the user's joined classes
     * @throws ClassesServiceException in case of errors
     */
    public Response performGetJoinedClasses(GetJoinedClassesRequestDTO getJoinedClassesRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.JOIN_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES);

        List<ClassDTO> classDTOS = new ArrayList<>();
        for (ClassEntity classEntity : classesDAO.getJoinedClasses(userSession.getUsername())) {
            classDTOS.add(new ClassDTO(
                    classEntity.id(),
                    classEntity.name(),
                    classEntity.teacherUsername()
            ));
        }

        return new GetJoinedClassesResponseDTO(getJoinedClassesRequestDTO.requestId(), classDTOS);
    }

    /**
     * This function should remove a participation from a class
     * @param quitClassRequestDTO the received DTO
     * @param userSession this client's session
     * @return a QuitClassResponseDTO that confirms the operation
     * @throws ClassesServiceException in case of errors
     */
    public Response performQuitClass(QuitClassRequestDTO quitClassRequestDTO, Session userSession) throws ClassesServiceException {
        if (!userSession.isLoggedIn()) throw new ClassesServiceException(ClassesServiceError.USER_NOT_LOGGED_IN);
        if (!userSession.hasPermission(Permission.JOIN_CLASSES)) throw new ClassesServiceException(ClassesServiceError.USER_CAN_NOT_JOIN_CLASSES);

        ClassEntity classEntity = classesDAO.get(quitClassRequestDTO.classId());
        if (classEntity == null) throw new ClassesServiceException(ClassesServiceError.CLASS_NOT_FOUND);

        if (!classesDAO.participates(classEntity.id(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.USER_DOES_NOT_PARTICIPATE);

        if (!classesDAO.removeParticipant(classEntity.id(), userSession.getUsername())) throw new ClassesServiceException(ClassesServiceError.FAILED_REMOVING_PARTICIPATION);

        return new QuitClassResponseDTO(quitClassRequestDTO.requestId());
    }
}
