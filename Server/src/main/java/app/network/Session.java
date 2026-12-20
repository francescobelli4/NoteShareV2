package app.network;

import permissions.Permission;
import permissions.Role;

public class Session {

    private String username = null;
    private Role role = null;
    private boolean loggedIn = false;

    public void logIn(String username, Role role) {
        this.username = username;
        this.role = role;
        loggedIn = true;
    }

    public void logOut() {
        this.username = null;
        this.role = null;
        loggedIn = false;
    }

    public boolean hasPermission(Permission permission) {
        return role != null && role.hasPermission(permission);
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
