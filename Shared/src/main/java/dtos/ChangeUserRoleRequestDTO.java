package dtos;

import permissions.Role;

import java.util.Objects;

public record ChangeUserRoleRequestDTO(long requestId, String username, Role newRole) implements Request {

    public ChangeUserRoleRequestDTO {
        Objects.requireNonNull(username);
        Objects.requireNonNull(newRole);
    }

    @Override
    public String toString() {
        return "ChangeUserRoleRequestDTO[requestId=" + requestId + ", username=" + username + ", newRole = " + newRole + "]";
    }
}
