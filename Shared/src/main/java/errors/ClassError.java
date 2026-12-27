package errors;

public sealed interface ClassError extends ErrorCode permits ClassesServiceError, CreateClassError, DeleteClassError {
}
