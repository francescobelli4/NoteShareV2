package dtos;

public record GetJoinedClassesRequestDTO(long requestId) implements Request {

    @Override
    public String toString() {
        return "GetJoinedClassesRequestDTO[requestId=" + requestId + "]";
    }
}
