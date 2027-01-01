package app.models.classmodel;

import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ClassesModelTest {

    private final ClassesModel classesModel = new ClassesModel();
    private ClassesModelListener classesModelListener;

    @BeforeEach
    void setUp() {
        classesModelListener = mock(ClassesModelListener.class);
        classesModel.addListener(classesModelListener);
    }

    @Test
    void setClasses() {

        ClassEntity classEntity = new ClassEntity(
                "id",
                "name",
                "teacher"
        );
        List<ClassEntity> classes = List.of(classEntity);

        classesModel.setClasses(classes);

        assertEquals(1, classesModel.getClasses().size());
        assertEquals(classEntity, classesModel.getClasses().getFirst());

        verify(classesModelListener).classesUpdated(anyList());
    }

    @Test
    void setSelectedClass() {

        ClassEntity classEntity = new ClassEntity(
                "id",
                "name",
                "teacher"
        );

        ClassNoteEntity classNoteEntity = new ClassNoteEntity(
                "name",
                "noteId",
                "id"
        );
        List<ClassNoteEntity> classNoteEntities = List.of(classNoteEntity);

        classesModel.setSelectedClass(classEntity, classNoteEntities);

        assertEquals(classesModel.getSelectedClass(), classEntity);
        assertEquals(1, classesModel.getSelectedClassNotes().size());
        assertEquals(classNoteEntity, classesModel.getSelectedClassNotes().getFirst());

        verify(classesModelListener).selectedClassUpdated(any(), anyList());
    }

    @Test
    void reset() {
        classesModel.reset();

        assertEquals(0, classesModel.getClasses().size());
        assertEquals(0, classesModel.getSelectedClassNotes().size());
        assertNull(classesModel.getSelectedClass());
    }
}