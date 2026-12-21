package app.models.moderationmodel;

import app.entities.UserEntity;
import app.models.Model;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;

public class ModerationModel implements Model {

    private final List<UserEntity> users = new ArrayList<>();

    private final ListenerHelper<ModerationModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(ModerationModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setUsers(List<UserEntity> newUsers) {
        users.clear();
        users.addAll(newUsers);

        listeners.triggerEvent(listener -> listener.usersUpdated(List.copyOf(newUsers)));
    }

    public List<UserEntity> getUsers() {
        return users;
    }

    @Override
    public void reset() {
        setUsers(new ArrayList<>());
    }
}
