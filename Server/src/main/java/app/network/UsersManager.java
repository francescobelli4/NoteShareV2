package app.network;

import dtos.Message;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UsersManager implements UserNotifier {

    private final Map<String, NetworkUser> loggedInUsers = new ConcurrentHashMap<>();

    /**
     * This function should add a new logged-in user to the list.
     * @param username the new user's username
     * @param networkUser the associated NetworkUser
     */
    public void addLoggedInUser(String username, NetworkUser networkUser) {
        loggedInUsers.put(username, networkUser);
    }

    /**
     * This function should remove a logged-in user from the list.
     * @param username the new user's username
     * @param networkUser the associated NetworkUser
     */
    public void removeLoggedInUser(String username, NetworkUser networkUser) {
        loggedInUsers.remove(username, networkUser);
    }

    /**
     * This function should return the NetworkUser associated to a logged-in user
     * @param username the user's username
     * @return the NetworkUser associated with that user
     */
    public NetworkUser getLoggedInUser(String username) {
        return loggedInUsers.get(username);
    }

    /**
     * This function should add a new Message to the user's outbox.
     * @param username the user that has to receive the message
     * @param message the message
     */
    @Override
    public void notifyUser(String username, Message message) {
        NetworkUser user = getLoggedInUser(username);
        if (user != null) user.addOutMessage(message);
    }
}
