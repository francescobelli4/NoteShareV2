package app.daos.classes;

import app.entities.ClassEntity;
import app.entities.ClassParticipationEntity;

import java.util.List;

public interface ClassesDAO {
    boolean create(ClassEntity classEntity);
    boolean delete(String classId);
    ClassEntity get(String classId);
    List<ClassEntity> getTeacherClasses(String username);
    List<ClassParticipationEntity> getParticipants(String classId);
    boolean participates(String classId, String username);
}
