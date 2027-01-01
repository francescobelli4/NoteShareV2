package app;


import app.appcontrollers.*;
import app.config.AppConfig;
import app.config.GuiType;
import app.config.Mode;
import app.daos.library.DemoLibraryDAO;
import app.daos.library.LibraryDAO;
import app.daos.notefile.DemoNoteFileDAO;
import app.daos.notefile.NoteFileDAO;
import app.models.Models;
import app.models.ModelsManager;
import app.models.classmodel.ClassesModel;
import app.models.explorermodel.ExplorerModel;
import app.models.librarymodel.LibraryModel;
import app.models.moderationmodel.ModerationModel;
import app.models.notificationmodel.NotificationModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.models.viewermodel.ViewerModel;
import app.models.walletmodel.WalletModel;
import app.network.ConnectionManager;
import app.network.EventHandler;
import app.utils.Locales;
import app.utils.Utils;
import app.views.fx.FxLauncher;

import java.io.IOException;
import java.util.logging.Logger;

public class App {

    public static AppConfig APPCONFIG;
    private static final Logger LOGGER = Logger.getLogger("App");

    static void main(String[] args) {

        LOGGER.info("Starting NoteShare...");

        try {
            APPCONFIG = AppConfig.create(args);
            Locales.setCurrentLocale(APPCONFIG.locale());
        } catch (IllegalArgumentException e) {

            LOGGER.severe(() -> String.format("NoteShare terminated for: %n%s", e.getMessage()));
            System.exit(1);
        }

        LOGGER.info(() -> String.format("App config set: %s %s %s",
                APPCONFIG.mode(),
                APPCONFIG.guiType(),
                APPCONFIG.locale()
        ));


        prepareFolders();

        LibraryDAO libraryDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoLibraryDAO() : null;
        NoteFileDAO noteFileDAO = APPCONFIG.mode() == Mode.DEMO ? new DemoNoteFileDAO() : null;

        Models models = new Models(
                new UserModel(),
                new WalletModel(),
                new ExplorerModel(),
                new LibraryModel(),
                new NotificationModel(),
                new ViewerModel(),
                new StoreModel(),
                new ModerationModel(),
                new ClassesModel()
        );
        new ModelsManager(models);

        AppControllers appControllers = new AppControllers(
                new AuthController(models.userModel()),
                new ProfileController(models.walletModel()),
                new LibraryController(models.userModel(), models.explorerModel(), models.libraryModel(), libraryDAO, noteFileDAO),
                new NotificationController(models.notificationModel()),
                new ViewerController(models.viewerModel()),
                new ExplorerController(models.explorerModel()),
                new StoreController(models.storeModel(), models.explorerModel(), models.userModel()),
                new ModerationController(models.explorerModel(), models.moderationModel()),
                new ClassesController(models.explorerModel(), models.classesModel())
        );

        try {
            ConnectionManager.initializeConnection("localhost", 12345, new EventHandler(appControllers));
        } catch (IOException e) {
            LOGGER.severe(() -> String.format("NoteShare failed to connect to server: %n%s", e.getMessage()));
            System.exit(1);
        }

        if (APPCONFIG.guiType() == GuiType.FX) {
            FxLauncher.launchApp(models, appControllers);
        }
    }

    private static void prepareFolders() {

        try {
            Utils.createDir(Utils.getAppDir());
            LOGGER.info(() -> String.format("NoteShare folder created at: %s", Utils.getAppDir()));

            Utils.deleteDir(Utils.getTempDir());

            Utils.createDir(Utils.getTempDir());
            LOGGER.info(() -> String.format("NoteShare temp folder created at: %s", Utils.getTempDir()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void prepareUserFolders(String username) {

        try {
            Utils.createDir(Utils.getUserDir(username));
            LOGGER.info(() -> String.format("NoteShare user folder created at: %s", Utils.getUserDir(username)));

            Utils.createDir(Utils.getUserPurchasedNoteDir(username));
            LOGGER.info(() -> String.format("NoteShare user purchases folder created at: %s", Utils.getUserPurchasedNoteDir(username)));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
