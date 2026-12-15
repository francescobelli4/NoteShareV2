package dtos;

import permissions.Role;

import java.util.Objects;

public record LogoutResponseDTO(long requestId) implements Response {
    @Override
    public String toString() {
        return "LogoutResponseDTO[requestId=" + requestId + "]";
    }
}
