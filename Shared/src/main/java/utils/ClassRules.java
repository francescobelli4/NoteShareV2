package utils;

import errors.CreateClassError;

import java.util.Optional;

public class ClassRules {
    public static final int NAME_MAX = 20;
    public static final int NAME_MIN = 5;


    private ClassRules() {
        // Nothing to do :D
    }

    public static Optional<CreateClassError> isNameValid(String name) {
        if (name == null) return Optional.of(CreateClassError.NAME_NOT_VALID);

        int length = name.length();

        if (length > NAME_MAX) return Optional.of(CreateClassError.NAME_TOO_LONG);
        if (length < NAME_MIN) return Optional.of(CreateClassError.NAME_TOO_SHORT);

        if (!Utils.isAlphanumeric(name)) return Optional.of(CreateClassError.NAME_NOT_VALID);

        return Optional.empty();
    }
}
