package app.daos.classes;

import app.entities.ClassEntity;
import app.entities.ClassParticipationEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DemoClassesDAO implements ClassesDAO {

    private final Map<String, ClassEntity> classes = new ConcurrentHashMap<>();
    private final Map<String, List<ClassParticipationEntity>> participations = new ConcurrentHashMap<>();

    @Override
    public boolean create(ClassEntity classEntity) {
        if (classes.get(classEntity.id()) != null) return false;

        if (classes.put(classEntity.id(), classEntity) != null) return false;

        return participations.put(classEntity.id(), new ArrayList<>()) == null;
    }

    @Override
    public boolean delete(String classId) {

        ClassEntity classEntity = classes.get(classId);
        if (classEntity == null) return false;

        if (classes.remove(classId) == null) return false;

        return participations.remove(classId) != null;
    }

    @Override
    public ClassEntity get(String classId) {
        return classes.get(classId);
    }

    @Override
    public List<ClassEntity> getTeacherClasses(String username) {

        List<ClassEntity> createdClasses = new ArrayList<>();

        classes.forEach((_, createdClass) -> {
            if (Objects.equals(createdClass.teacherUsername(), username)) createdClasses.add(createdClass);
        });

        return List.copyOf(createdClasses);
    }

    @Override
    public List<ClassParticipationEntity> getParticipants(String classId) {
        List<ClassParticipationEntity> participants = participations.get(classId);
        if (participants == null) return new ArrayList<>();

        return List.copyOf(participants);
    }

    @Override
    public boolean participates(String classId, String username) {

        ClassEntity classEntity = get(classId);
        if (classEntity == null) return false;

        for (ClassParticipationEntity participation : getParticipants(classId)) {
            if (Objects.equals(participation.username(), username)) return true;
        }

        return false;
    }
}
