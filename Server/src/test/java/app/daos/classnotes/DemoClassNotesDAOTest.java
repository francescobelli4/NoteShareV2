package app.daos.classnotes;

import app.entities.ClassNoteEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoClassNotesDAOTest {

    private DemoClassNotesDAO demoClassNotesDAO;

    @BeforeEach
    void setUp() {
        demoClassNotesDAO = new DemoClassNotesDAO();
    }

    @Test
    void add() {

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "id",
                "classId",
                "name"
        );

        assertTrue(demoClassNotesDAO.add(classNoteEntity));
        assertFalse(demoClassNotesDAO.add(classNoteEntity));
    }

    @Test
    void getNote() {
        assertNull(demoClassNotesDAO.getNote("classId", "noteId"));

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "id",
                "classId",
                "name"
        );

        demoClassNotesDAO.add(classNoteEntity);

        assertEquals(classNoteEntity, demoClassNotesDAO.getNote(classNoteEntity.classId(), classNoteEntity.id()));
        assertNull(demoClassNotesDAO.getNote("asdasda", "dassad"));

        assertEquals(1, demoClassNotesDAO.getClassNotes("classId").size());
    }

    @Test
    void delete() {
        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "id",
                "classId",
                "name"
        );

        assertFalse(demoClassNotesDAO.delete(classNoteEntity));

        demoClassNotesDAO.add(classNoteEntity);

        assertTrue(demoClassNotesDAO.delete(classNoteEntity));
    }

    @Test
    void deleteForClass() {

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "id",
                "classId",
                "name"
        );

        demoClassNotesDAO.add(classNoteEntity);

        assertTrue(demoClassNotesDAO.deleteForClass("classId"));
        assertEquals(0, demoClassNotesDAO.getClassNotes("classId").size());
    }
}