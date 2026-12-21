package app.daos.user;

import app.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import permissions.Role;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemoUserDAOTest {

    private DemoUserDAO userDAO;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        userDAO = new DemoUserDAO();

        user = new UserEntity("username", "password", Role.STUDENT, "token");
        userDAO.getUsers().put("username", user);
    }

    @Test
    void saveUser() {

        UserEntity newUser = new UserEntity("username1", "password1", Role.STUDENT, "token1");

        assertTrue(userDAO.saveUser(newUser));
        assertEquals(2, userDAO.getUsers().size());

        assertFalse(userDAO.saveUser(newUser));
        assertEquals(2, userDAO.getUsers().size());
    }

    @Test
    void findUserByUsername() {
        UserEntity foundUser = userDAO.findUserByUsername("username");
        assertEquals("username", foundUser.username());
        assertEquals("password", foundUser.hashedPassword());
        assertEquals(Role.STUDENT, foundUser.role());
        assertEquals("token", foundUser.token());

        assertNull(userDAO.findUserByUsername("uusseerrnnaammee"));
    }

    @Test
    void findUserByToken() {

        UserEntity foundUser = userDAO.findUserByToken("token");
        assertEquals("username", foundUser.username());
        assertEquals("password", foundUser.hashedPassword());
        assertEquals(Role.STUDENT, foundUser.role());
        assertEquals("token", foundUser.token());

        assertNull(userDAO.findUserByToken("ttookkeenn"));
    }

    @Test
    void updateUserToken() {

        UserEntity updated = userDAO.updateUserToken(user, "newtoken");

        assertEquals("newtoken", updated.token());
        assertEquals(user.username(), updated.username());
        assertEquals(user.hashedPassword(), updated.hashedPassword());
        assertEquals(user.role(), updated.role());
    }

    @Test
    void clearUserToken() {
        assertFalse(userDAO.clearUserToken("name"));
        assertTrue(userDAO.clearUserToken("username"));
        assertNull(userDAO.findUserByUsername("username").token());
    }

    @Test
    void updateUserRole() {

        UserEntity updated = userDAO.updateUserRole(user, Role.MODERATOR);

        assertEquals(user.token(), updated.token());
        assertEquals(user.username(), updated.username());
        assertEquals(user.hashedPassword(), updated.hashedPassword());
        assertEquals(Role.MODERATOR, updated.role());
    }

    @Test
    void queryUsers() {
        List<UserEntity> queried = userDAO.queryUsers("user");
        assertEquals(1, queried.size());

        assertEquals(queried.getFirst().token(), user.token());
        assertEquals(queried.getFirst().username(), user.username());
        assertEquals(queried.getFirst().hashedPassword(), user.hashedPassword());
        assertEquals(queried.getFirst().role(), user.role());
    }

    @Test
    void queryUsers_NoMatch() {
        List<UserEntity> queried = userDAO.queryUsers("asdasd");
        assertEquals(0, queried.size());
    }

    @Test
    void queryUsers_NullNameQuery() {
        List<UserEntity> queried = userDAO.queryUsers(null);
        assertEquals(1, queried.size());

        assertEquals(queried.getFirst().token(), user.token());
        assertEquals(queried.getFirst().username(), user.username());
        assertEquals(queried.getFirst().hashedPassword(), user.hashedPassword());
        assertEquals(queried.getFirst().role(), user.role());
    }
}