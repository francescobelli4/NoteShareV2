package app.daos.classes;

import app.entities.ClassEntity;
import app.entities.ClassParticipationEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemoClassesDAOTest {

    private DemoClassesDAO demoClassesDAO;

    @BeforeEach
    void setUp() {
        demoClassesDAO = new DemoClassesDAO();
    }

    @Test
    void create() {

        ClassEntity classEntity = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        assertTrue(demoClassesDAO.create(classEntity));
        assertFalse(demoClassesDAO.create(classEntity));
        assertEquals(0, demoClassesDAO.getParticipants(classEntity.id()).size());
    }

    @Test
    void delete() {

        ClassEntity classEntity = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        assertFalse(demoClassesDAO.delete(classEntity.id()));

        demoClassesDAO.create(classEntity);

        assertTrue(demoClassesDAO.delete(classEntity.id()));
        assertNull(demoClassesDAO.get(classEntity.id()));
        assertEquals(0, demoClassesDAO.getParticipants(classEntity.id()).size());
    }

    @Test
    void getTeacherClasses() {

        ClassEntity createdClass = new ClassEntity(
                "id",
                "name",
                "teacher"
        );
        ClassEntity otherClass = new ClassEntity(
                "id2",
                "name2",
                "otherTeacher"
        );
        demoClassesDAO.create(createdClass);
        demoClassesDAO.create(otherClass);

        List<ClassEntity> createdClasses = demoClassesDAO.getTeacherClasses("teacher");

        assertEquals(1, createdClasses.size());
        ClassEntity createdEnt = createdClasses.getFirst();
        assertEquals(createdClass.id(), createdEnt.id());
        assertEquals(createdClass.name(), createdEnt.name());
        assertEquals(createdClass.teacherUsername(), createdEnt.teacherUsername());
    }

    @Test
    void add_removeParticipant() {
        ClassEntity classEntity = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        demoClassesDAO.create(classEntity);

        ClassParticipationEntity classParticipationEntity = new ClassParticipationEntity(
                "classId",
                "username"
        );

        assertFalse(demoClassesDAO.removeParticipant("classId", "username"));
        assertTrue(demoClassesDAO.addParticipant(classParticipationEntity));

        assertTrue(demoClassesDAO.participates("classId", "username"));

        assertFalse(demoClassesDAO.addParticipant(classParticipationEntity));
        assertTrue(demoClassesDAO.removeParticipant("classId", "username"));
        assertFalse(demoClassesDAO.participates("classId", "username"));
    }

    @Test
    void getJoinedClasses() {
        ClassEntity classEntity = new ClassEntity(
                "classId",
                "className",
                "teacher"
        );

        demoClassesDAO.create(classEntity);

        ClassParticipationEntity classParticipationEntity = new ClassParticipationEntity(
                "classId",
                "username"
        );

        assertTrue(demoClassesDAO.addParticipant(classParticipationEntity));

        List<ClassEntity> joinedClasses = demoClassesDAO.getJoinedClasses("username");

        assertEquals(1, joinedClasses.size());
        ClassEntity joinedClass = joinedClasses.getFirst();
        assertEquals(classEntity.id(), joinedClass.id());
        assertEquals(classEntity.name(), joinedClass.name());
        assertEquals(classEntity.teacherUsername(), joinedClass.teacherUsername());
    }
}