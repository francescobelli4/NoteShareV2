package app.entities;

import permissions.Role;

public final class UserEntity extends ExplorerItemEntity {

    private final Role role;

    public UserEntity(String name, Role role) {
        super(name);

        this.role = role;
    }

    public Role getRole() {
        return role;
    }
}
