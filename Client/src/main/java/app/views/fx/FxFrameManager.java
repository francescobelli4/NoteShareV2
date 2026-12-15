package app.views.fx;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * This class should manage how the main frame gets populated. The main frame is made of a pageContainer and an
 * overlayContainer.
 * This class should actually decide the FxView that is visualized by the user, but it should not close it when that
 * page gets hidden: this is done by the Navigator.
 * Overlays, instead, do not appear in Navigator's stack, and they can be closed immediately when they get hidden.
 */
public class FxFrameManager {

    private FxView<?> currentOverlay;
    private final StackPane pageContainer = new StackPane();
    private final StackPane overlayContainer = new StackPane();
    private final VBox notificationContainer = new VBox();
    private final StackPane mainFrame = new StackPane(pageContainer, overlayContainer, notificationContainer);

    public FxFrameManager() {
        overlayContainer.setPickOnBounds(false);
        notificationContainer.setPickOnBounds(false);
        notificationContainer.setAlignment(Pos.TOP_CENTER);
        notificationContainer.setFillWidth(false);
    }

    public void show(FxView<?> view) {
        closeOverlay();

        runOnFxThread(() -> pageContainer.getChildren().setAll(view.getRoot()));
    }

    public void showOverlay(FxView<?> view) {
        closeOverlay();

        runOnFxThread(() -> {
            currentOverlay = view;
            overlayContainer.getChildren().setAll(view.getRoot());
        });
    }

    public void closeOverlay() {

        runOnFxThread(() -> {
            if (currentOverlay != null) {
                currentOverlay.close();
                currentOverlay = null;
            }

            overlayContainer.getChildren().clear();
        });
    }

    public void showNotification(Node card) {

        runOnFxThread(() -> notificationContainer.getChildren().setAll(card));
    }

    public void removeNotification() {

        runOnFxThread(() -> notificationContainer.getChildren().clear());
    }

    public Parent getFrame() {
        return mainFrame;
    }

    private static void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) action.run();
        else Platform.runLater(action);
    }
}