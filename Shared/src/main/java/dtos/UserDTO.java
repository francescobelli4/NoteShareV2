package dtos;

import permissions.Role;

import java.io.Serializable;
import java.util.Objects;

public record UserDTO(String username, Role role) implements Serializable {
    public UserDTO {
        Objects.requireNonNull(username);
        Objects.requireNonNull(role);
    }
}
