package app.views.fx;

import app.appcontrollers.AppControllers;
import app.models.Models;
import app.utils.Locales;
import app.utils.Utils;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;

public class FxLauncher extends Application {

    private static Models models;
    private static AppControllers appControllers;
    private static final double MIN_WIDTH = 900;
    private static final double MIN_HEIGHT = 600;

    public static void launchApp(Models allModels, AppControllers allAppControllers) {
        models = allModels;
        appControllers = allAppControllers;

        launch();
    }

    @Override
    public void stop() {
        try {
            Utils.deleteDir(Utils.getTempDir());
        } catch (IOException _) {
            // No-op
        }
    }

    @Override
    public void start(Stage stage) {

        FxFrameManager frameManager = new FxFrameManager();
        FxNavigator navigator = new FxNavigator(frameManager);
        FxViewFactory viewFactory = new FxViewFactory(navigator, models, appControllers);
        new FxNotificationManager(models.notificationModel(), frameManager, viewFactory);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();

        double minWidth = Math.min(MIN_WIDTH, screen.getWidth());
        double minHeight = Math.min(MIN_HEIGHT, screen.getHeight());

        double width = Math.max(minWidth, screen.getWidth() * 0.8);
        double height = Math.max(minHeight, screen.getHeight() * 0.8);

        Scene scene = new Scene(frameManager.getFrame(), width, height);

        // Base CSS file
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/fxml/styles/base.css")).toExternalForm());

        stage.setMinWidth(minWidth);
        stage.setMinHeight(minHeight);

        stage.setScene(scene);
        stage.setTitle(Locales.get("noteshare"));
        stage.show();

        navigator.resetToPage(viewFactory.createFxHomeView());
    }
}
