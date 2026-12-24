package dtos;

public record QueryUsersRequestDTO(long requestId, String nameQuery) implements Request {
    @Override
    public String toString() {
        return "GetUsersRequestDTO[requestId=" + requestId + ", nameQuery=" + (nameQuery != null ? nameQuery : "NULL") + "]";
    }
}
