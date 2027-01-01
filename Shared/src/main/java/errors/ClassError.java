package errors;

public sealed interface ClassError extends ErrorCode permits AddClassNoteError, ClassesServiceError, CreateClassError, DeleteClassError, JoinClassError {
}
