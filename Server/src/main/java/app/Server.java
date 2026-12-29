package app;

import app.config.AppConfig;
import app.config.Mode;
import app.daos.DAOs;
import app.daos.classes.ClassesDAO;
import app.daos.classes.DemoClassesDAO;
import app.daos.classnotes.ClassNotesDAO;
import app.daos.classnotes.DemoClassNotesDAO;
import app.daos.files.DemoFilesDAO;
import app.daos.files.FilesDAO;
import app.daos.purchase.DemoPurchaseDAO;
import app.daos.purchase.PurchaseDAO;
import app.daos.store.DemoStoreDAO;
import app.daos.store.StoreDAO;
import app.daos.user.DemoUserDAO;
import app.daos.user.UserDAO;
import app.daos.wallet.DemoWalletDAO;
import app.daos.wallet.WalletDAO;
import app.network.ConnectionManager;
import app.network.MessageHandler;
import app.network.NetworkUser;
import app.network.UsersManager;
import app.services.*;

import java.io.IOException;
import java.util.logging.Logger;

public class Server {

    public static AppConfig APPCONFIG;
    private static final Logger LOGGER = Logger.getLogger("Server");

    private Server() {
        // Nothing to do for now...
    }

    private static void initializeServer(String[] args) {

        LOGGER.info("Starting NoteShare Server...");

        try {
            APPCONFIG = AppConfig.create(args);
        } catch (IllegalArgumentException e) {

            LOGGER.severe(() -> String.format("NoteShare Server terminated for: %n%s", e.getMessage()));
            System.exit(1);
        }

        LOGGER.info(() -> String.format("App config set: %s", APPCONFIG.mode()));

        UsersManager usersManager = new UsersManager();

        UserDAO userDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoUserDAO() : null;
        WalletDAO walletDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoWalletDAO() : null;
        StoreDAO storeDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoStoreDAO() : null;
        FilesDAO filesDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoFilesDAO() : null;
        PurchaseDAO purchaseDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoPurchaseDAO() : null;
        ClassesDAO classesDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoClassesDAO() : null;
        ClassNotesDAO classNotesDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoClassNotesDAO() : null;
        DAOs daos = new DAOs(userDAO, walletDAO, storeDAO, filesDAO, purchaseDAO, classesDAO, classNotesDAO);

        AuthService authService = new AuthService(daos.userDAO(), daos.walletDAO());
        WalletService walletService = new WalletService(daos.walletDAO());
        StoreService storeService = new StoreService(daos.storeDAO(), daos.filesDAO(), daos.walletDAO(), daos.purchaseDAO(), usersManager);
        ModerationService moderationService = new ModerationService(daos.userDAO(), daos.storeDAO(), daos.purchaseDAO(), usersManager);
        ClassesService classesService = new ClassesService(daos.classesDAO(), daos.classNotesDAO(), daos.filesDAO());

        Services services = new Services(authService, walletService, storeService, moderationService, classesService);

        MessageHandler messageHandler = new MessageHandler(services);

        ConnectionManager connectionManager = new ConnectionManager(
                12345,
                clientSocket -> {
                    Thread t = new Thread(new NetworkUser(clientSocket, messageHandler, usersManager));
                    t.setDaemon(true);
                    t.start();
                }
        );

        try {
            connectionManager.initializeServerSocket();
            connectionManager.acceptClients();
        } catch (IOException e) {
            LOGGER.severe(() -> String.format("NoteShare Server terminated for: %n%s", e.getMessage()));
            System.exit(1);
        }
    }

    static void main(String[] args) { initializeServer(args); }
}
