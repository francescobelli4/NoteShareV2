package app.daos.user;

import app.entities.UserEntity;
import permissions.Role;

import java.util.List;

public interface UserDAO {

    boolean saveUser(UserEntity userEntity);
    UserEntity findUserByUsername(String username);
    UserEntity findUserByToken(String token);
    UserEntity updateUserToken(UserEntity userEntity, String token);
    UserEntity updateUserRole(UserEntity user, Role role);
    boolean clearUserToken(String username);
    List<UserEntity> queryUsers(String nameQuery);
}
