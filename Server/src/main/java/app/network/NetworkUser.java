package app.network;

import dtos.Message;
import dtos.Response;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

public class NetworkUser implements Runnable {

    private final Logger logger;

    // Avoiding multiple destroy() calls
    private final AtomicBoolean destroyed = new AtomicBoolean(false);
    private final Socket clientSocket;
    private final MessageHandler messageHandler;

    private SafeObjectInputStream objectInputStream;
    private ObjectOutputStream objectOutputStream;

    private final UsersManager usersManager;
    private final Thread writerThread;
    private final BlockingQueue<Message> outMessages = new ArrayBlockingQueue<>(50);

    private final String address;
    private final Session userSession;

    public NetworkUser(Socket clientSocket, MessageHandler messageHandler, UsersManager usersManager) {
        this.clientSocket = clientSocket;
        this.messageHandler = messageHandler;
        this.usersManager = usersManager;

        this.address = clientSocket.getInetAddress().getHostAddress();
        this.logger = Logger.getLogger(String.format("Client (%s)", this.address));
        this.writerThread = Thread.ofVirtual().unstarted(this::write);
        userSession = new Session();
    }

    /**
     * This function should set up the communication with the user and start listening for
     * messages.
     */
    @Override
    public void run() {

        try {
            objectOutputStream = new ObjectOutputStream(clientSocket.getOutputStream());
            objectInputStream = new SafeObjectInputStream(clientSocket.getInputStream());

            writerThread.start();
        } catch (IOException e) {
            logger.severe(() -> String.format("Could not get client (%s) input/output stream: %s. Closing connection.", address, e.getMessage()));
            destroy();
            return;
        }

        while (!clientSocket.isClosed()) {
            read();
        }

        destroy();
    }

    /**
     * This function should actually read the data from the input stream and delegate the message handling to
     * MessageHandler class.
     * MessageHandler always generates a response that has to be sent immediately to the client.
     */
    private void read() {
        try {

            Message data = (Message) objectInputStream.readObject();

            String usernameBefore = userSession.getUsername();
            Response response = messageHandler.handleMessage(data, userSession);
            String usernameAfter = userSession.getUsername();

            if (!Objects.equals(usernameBefore, usernameAfter)) {
                if (usernameBefore != null) usersManager.removeLoggedInUser(usernameBefore, this);
                if (usernameAfter != null) usersManager.addLoggedInUser(usernameAfter, this);
            }

            if (response != null) outMessages.put(response);
        } catch (IOException ioException) {
            logger.severe(() -> String.format("Connection with client (%s) lost: %s", address, ioException.getMessage()));
            destroy();
        } catch (ClassNotFoundException e) {
            logger.severe(() -> String.format("(%s) Failed de-serializing an object: %s", address, e.getMessage()));
            destroy();
        } catch (NullPointerException e) {
            e.printStackTrace();
            logger.severe(() -> String.format("(%s) NullPointer exception: %s", address, e.getMessage()));
            destroy();
        } catch (InterruptedException e) {
            logger.severe(() -> String.format("(%s) Thread interrupted: %s", address, e.getMessage()));
            destroy();
        } catch (RuntimeException e) {
            logger.severe(() -> String.format("(%s) Runtime exception: %s", address, e.getMessage()));
            destroy();
        }
    }

    private void write() {

        try {
            while (!clientSocket.isClosed()) {
                Message outMessage = outMessages.take();
                objectOutputStream.writeObject(outMessage);
                objectOutputStream.flush();
            }
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            logger.severe(String.format("Connection with client (%s) lost: %s.", address, e.getMessage()));
            destroy();
        }
    }

    public void addOutMessage(Message message) {

        boolean added = outMessages.offer(message);

        if (!added) logger.warning(() -> String.format("Out queue full for client (%s), dropping message: %s", address, message));
    }

    /**
     * This function should destroy this thread, the associated client and its structures
     * and data.
     */
    private void destroy() {
        if (!destroyed.compareAndSet(false, true)) return;

        logger.info(() -> String.format("Destroying client (%s).", address));

        String username = userSession.getUsername();
        if (username != null) usersManager.removeLoggedInUser(username, this);

        if (objectInputStream != null) {

            try {
                objectInputStream.close();
            } catch (IOException _) {
                // Not needed
            }
        }

        if (objectOutputStream != null) {

            try {
                objectOutputStream.close();
            } catch (IOException _) {
                // Not needed
            }
        }

        if (clientSocket != null && clientSocket.isConnected()) {
            try {
                clientSocket.close();
            } catch (IOException _){
                // Not needed
            }
        }

        writerThread.interrupt();
    }
}
