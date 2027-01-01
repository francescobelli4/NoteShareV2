package dtos;

public record GetCreatedClassesRequestDTO(long requestId) implements Request {

    @Override
    public String toString() {
        return "GetCreatedClassesRequestDTO[requestId=" + requestId + "]";
    }
}
