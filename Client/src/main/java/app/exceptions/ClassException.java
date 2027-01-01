package app.exceptions;

import errors.ClassError;

public class ClassException extends RuntimeException {

    private final transient ClassError classError;
    public ClassException(ClassError classError) {
        super(classError.toString());
        this.classError = classError;
    }

    public ClassError getClassError() {
        return classError;
    }
}
