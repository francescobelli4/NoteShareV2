package app.network;

import dtos.LoginRequestDTO;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NetworkUserTest {

    @Test
    void testRead() throws IOException {

        UsersManager usersManager = new UsersManager();
        MessageHandler messageHandler = mock(MessageHandler.class);
        LoginRequestDTO fakeRequest = new LoginRequestDTO(1, "username", "password");
        ServerSocket fakeServer = new ServerSocket(0);

        // Preparing a fake client connection in a different thread waiting to connect to a server
        Thread fakeClientThread = new Thread(() -> {
            try {
                Socket clientSocket = new Socket("localhost", fakeServer.getLocalPort());

                ObjectOutputStream objectOutputStream = new ObjectOutputStream(clientSocket.getOutputStream());
                new ObjectInputStream(clientSocket.getInputStream());

                objectOutputStream.writeObject(fakeRequest);
                objectOutputStream.flush();
                clientSocket.close();
            } catch (IOException _) {
                // Ignore
            }
        });
        fakeClientThread.setDaemon(true);
        fakeClientThread.start();

        // Accepting the fake client on the fake server and running a NetworkUser to see if run() method in
        // NetworkUser calls MessageHandler.handleMessage
        Socket clientOnServerSocket = fakeServer.accept();
        NetworkUser networkUser = new NetworkUser(clientOnServerSocket, messageHandler, usersManager);
        networkUser.run();
        verify(messageHandler).handleMessage(any(LoginRequestDTO.class), any(Session.class));
        assertTrue(clientOnServerSocket.isClosed());
    }
}