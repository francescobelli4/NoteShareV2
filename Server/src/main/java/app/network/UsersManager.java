package app.network;

import dtos.Message;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UsersManager implements UserNotifier {

    private final Map<String, NetworkUser> loggedInUsers = new ConcurrentHashMap<>();

    public void addLoggedInUser(String username, NetworkUser networkUser) {
        loggedInUsers.putIfAbsent(username, networkUser);
    }

    public void removeLoggedInUser(String username) {
        loggedInUsers.remove(username);
    }

    public NetworkUser getLoggedInUser(String username) {
        return loggedInUsers.get(username);
    }

    @Override
    public void notifyUser(String username, Message message) {
        NetworkUser user = getLoggedInUser(username);
        if (user != null) user.addOutMessage(message);
    }
}
