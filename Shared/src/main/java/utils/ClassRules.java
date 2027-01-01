package utils;

import errors.AddClassNoteError;
import errors.CreateClassError;
import errors.JoinClassError;

import java.util.Optional;
import java.util.UUID;

public class ClassRules {
    public static final int CLASS_NAME_MAX = 20;
    public static final int CLASS_NAME_MIN = 5;

    public static final int NOTE_NAME_MAX = 20;
    public static final int NOTE_NAME_MIN = 5;

    public static final int MAX_FILE_SIZE = 100 * 1024 * 1024; //100 MB

    private ClassRules() {
        // Nothing to do :D
    }

    public static Optional<CreateClassError> isClassNameValid(String name) {
        if (name == null) return Optional.of(CreateClassError.NAME_NOT_VALID);

        int length = name.length();

        if (length > CLASS_NAME_MAX) return Optional.of(CreateClassError.NAME_TOO_LONG);
        if (length < CLASS_NAME_MIN) return Optional.of(CreateClassError.NAME_TOO_SHORT);

        if (!Utils.isAlphanumeric(name)) return Optional.of(CreateClassError.NAME_NOT_VALID);

        return Optional.empty();
    }

    public static Optional<AddClassNoteError> isNoteNameValid(String name) {
        if (name == null) return Optional.of(AddClassNoteError.NAME_NOT_VALID);

        int length = name.length();

        if (length > NOTE_NAME_MAX) return Optional.of(AddClassNoteError.NAME_TOO_LONG);
        if (length < NOTE_NAME_MIN) return Optional.of(AddClassNoteError.NAME_TOO_SHORT);

        if (!Utils.isAlphanumeric(name)) return Optional.of(AddClassNoteError.NAME_NOT_VALID);

        return Optional.empty();
    }

    public static Optional<AddClassNoteError> isFileValid(byte[] file) {

        if (file == null || file.length == 0) return Optional.of(AddClassNoteError.FILE_NON_VALID);
        if (!isPDF(file)) return Optional.of(AddClassNoteError.FILE_NOT_A_PDF);
        if (file.length > MAX_FILE_SIZE) return Optional.of(AddClassNoteError.FILE_TOO_LARGE);

        return Optional.empty();
    }

    public static Optional<JoinClassError> isClassIdValid(String id) {
        String comparingUUID = UUID.randomUUID().toString();

        if (id == null || id.isEmpty()) return Optional.of(JoinClassError.ID_NULL);
        if (id.length() != comparingUUID.length()) return Optional.of(JoinClassError.ID_NOT_VALID);

        return Optional.empty();
    }

    /**
     * This function should check the header of the file to confirm it's a PDF file. Basically, a PDF file always
     * begins with %PDF
     * <a href="https://blog.idrsolutions.com/how-to-identify-a-pdf-file/">Info</a>
     * @param file the file bytes
     * @return true if it's a PDF file
     */
    private static boolean isPDF(byte[] file) {

        byte[] pdfHeader = {'%', 'P', 'D', 'F'};

        if (file.length < pdfHeader.length) return false;

        for (int i = 0; i < pdfHeader.length; i++) {
            if (file[i] != pdfHeader[i]) return false;
        }
        return true;
    }
}
