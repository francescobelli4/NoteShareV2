package app.services;

import app.daos.classes.ClassesDAO;
import app.entities.ClassEntity;
import app.exceptions.ClassesServiceException;
import app.network.Session;
import dtos.*;
import errors.ClassesServiceError;
import permissions.Permission;

import java.util.*;

public class ClassesService {

    private final ClassesDAO classesDAO;

    public ClassesService(ClassesDAO classesDAO) {
        this.classesDAO = classesDAO;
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

        if (!classesDAO.delete(deleteClassRequestDTO.classId())) throw new ClassesServiceException(ClassesServiceError.FAILED_DELETING_CLASS);

        return new DeleteClassResponseDTO(deleteClassRequestDTO.requestId());
    }
}
