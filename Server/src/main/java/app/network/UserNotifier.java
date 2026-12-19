package app.network;

import dtos.Message;

public interface UserNotifier {
    void notifyUser(String username, Message message);
}
