package app.models.moderationmodel;

import app.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import permissions.Role;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ModerationModelTest {

    private final ModerationModel moderationModel = new ModerationModel();
    private ModerationModelListener moderationModelListener;

    private final UserEntity userEntity = new UserEntity("username", Role.STUDENT);

    @BeforeEach
    void setUp() {
        moderationModelListener = mock(ModerationModelListener.class);
        moderationModel.addListener(moderationModelListener);
    }

    @Test
    void setUsers() {
        List<UserEntity> list = new ArrayList<>();
        list.add(userEntity);

        moderationModel.setUsers(list);
        assertEquals(1, moderationModel.getUsers().size());
        verify(moderationModelListener).usersUpdated(list);
    }

    @Test
    void reset() {
        moderationModel.reset();
        assertTrue(moderationModel.getUsers().isEmpty());
    }
}