package dtos;

public record ChangeUserRoleResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "ChangeUserRoleResponseDTO[requestId=" + requestId + "]";
    }
}
