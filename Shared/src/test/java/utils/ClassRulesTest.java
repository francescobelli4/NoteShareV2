package utils;

import errors.AddClassNoteError;
import errors.CreateClassError;
import errors.JoinClassError;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClassRulesTest {

    @Test
    void isClassNameValid() {
        assertFalse(ClassRules.isClassNameValid("AnnuncioIncredibile").isPresent());
    }

    @Test
    void isClassNameValid_NameNotValid() {

        Optional<CreateClassError> error = ClassRules.isClassNameValid(null);

        assertTrue(error.isPresent());
        assertEquals(CreateClassError.NAME_NOT_VALID, error.get());

        error = ClassRules.isClassNameValid("*daçàùà+è");

        assertTrue(error.isPresent());
        assertEquals(CreateClassError.NAME_NOT_VALID, error.get());
    }

    @Test
    void isClassNameValid_NameTooLong() {

        Optional<CreateClassError> error = ClassRules.isClassNameValid("fnwernfwjeknfwoiewfwfwdsdfsd");

        assertTrue(error.isPresent());
        assertEquals(CreateClassError.NAME_TOO_LONG, error.get());
    }

    @Test
    void isClassNameValid_NameTooShort() {

        Optional<CreateClassError> error = ClassRules.isClassNameValid("fn");

        assertTrue(error.isPresent());
        assertEquals(CreateClassError.NAME_TOO_SHORT, error.get());
    }

    @Test
    void isNoteNameValid() {
        assertFalse(ClassRules.isNoteNameValid("AnnuncioIncredibile").isPresent());
    }

    @Test
    void isNoteNameValid_NameNotValid() {

        Optional<AddClassNoteError> error = ClassRules.isNoteNameValid(null);

        assertTrue(error.isPresent());
        assertEquals(AddClassNoteError.NAME_NOT_VALID, error.get());

        error = ClassRules.isNoteNameValid("*daçàùà+è");

        assertTrue(error.isPresent());
        assertEquals(AddClassNoteError.NAME_NOT_VALID, error.get());
    }

    @Test
    void isNoteNameValid_NameTooLong() {

        Optional<AddClassNoteError> error = ClassRules.isNoteNameValid("fnwernfwjeknfwoiewfwfwdsdfsd");

        assertTrue(error.isPresent());
        assertEquals(AddClassNoteError.NAME_TOO_LONG, error.get());
    }

    @Test
    void isNoteNameValid_NameTooShort() {

        Optional<AddClassNoteError> error = ClassRules.isNoteNameValid("fn");

        assertTrue(error.isPresent());
        assertEquals(AddClassNoteError.NAME_TOO_SHORT, error.get());
    }

    @Test
    void isFileValid() {
        byte[] file = {'%', 'P', 'D', 'F', 'x'};
        assertTrue(ClassRules.isFileValid(file).isEmpty());
    }

    @Test
    void isFileValid_FileNotValid() {
        Optional<AddClassNoteError> nullErr = ClassRules.isFileValid(null);
        assertTrue(nullErr.isPresent());
        assertEquals(AddClassNoteError.FILE_NON_VALID, nullErr.get());

        byte[] file = {};
        Optional<AddClassNoteError> lenErr = ClassRules.isFileValid(file);
        assertTrue(lenErr.isPresent());
        assertEquals(AddClassNoteError.FILE_NON_VALID, lenErr.get());
    }

    @Test
    void isFileValid_FileNotAPDF() {
        byte[] file = {'%', 'A', 'B', 'C', 'x'};
        Optional<AddClassNoteError> err = ClassRules.isFileValid(file);
        assertTrue(err.isPresent());
        assertEquals(AddClassNoteError.FILE_NOT_A_PDF, err.get());

        byte[] shortFile = {'%', 'P', 'D'};
        Optional<AddClassNoteError> lenErr = ClassRules.isFileValid(shortFile);
        assertTrue(lenErr.isPresent());
        assertEquals(AddClassNoteError.FILE_NOT_A_PDF, lenErr.get());
    }

    @Test
    void isFileValid_FileTooLarge() {
        byte[] file = new byte[101 * 1024 * 1024];
        file[0] = '%';
        file[1] = 'P';
        file[2] = 'D';
        file[3] = 'F';
        Optional<AddClassNoteError> lenErr = ClassRules.isFileValid(file);
        assertTrue(lenErr.isPresent());
        assertEquals(AddClassNoteError.FILE_TOO_LARGE, lenErr.get());
    }

    @Test
    void isClassIdValid() {
        Optional<JoinClassError> nullErr = ClassRules.isClassIdValid(null);
        assertTrue(nullErr.isPresent());
        assertEquals(JoinClassError.ID_NULL, nullErr.get());

        Optional<JoinClassError> lenErr = ClassRules.isClassIdValid("dsadasdasdas");
        assertTrue(lenErr.isPresent());
        assertEquals(JoinClassError.ID_NOT_VALID, lenErr.get());

        Optional<JoinClassError> ok = ClassRules.isClassIdValid(UUID.randomUUID().toString());
        assertFalse(ok.isPresent());
    }
}