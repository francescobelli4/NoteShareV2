package app.models.moderationmodel;

import app.entities.UserEntity;

import java.util.List;

public interface ModerationModelListener {
    void usersUpdated(List<UserEntity> users);
}
