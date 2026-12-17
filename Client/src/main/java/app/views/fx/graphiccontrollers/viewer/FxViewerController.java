package app.views.fx.graphiccontrollers.viewer;

import app.appcontrollers.ViewerController;
import app.appcontrollers.NotificationController;
import app.entities.LibraryNoteEntity;
import app.entities.note.LocalNote;
import app.entities.note.PurchasedNote;
import app.utils.Locales;
import app.views.GraphicController;
import app.views.fx.FxNavigator;

import java.io.File;
import java.io.IOException;

public class FxViewerController implements GraphicController {
    private final ViewerController viewerController;
    private final NotificationController notificationController;
    private final FxNavigator navigator;

    public FxViewerController(ViewerController viewerController, NotificationController notificationController, FxNavigator navigator) {
        this.viewerController = viewerController;
        this.notificationController = notificationController;
        this.navigator = navigator;
    }

    public void showPDF(File file) {

    }

    /*public void openNote(LibraryNoteEntity noteEntity) {

        try {

            switch (noteEntity.getMetadata()) {
                case LocalNote localNote -> viewerController.openPDF(localNote.path());
                case PurchasedNote purchasedNote -> {}
            }


        } catch (IOException _) {
            notificationController.showError(Locales.get("error"), Locales.get("could_not_open_note"));
            closeViewer();
        }
    }*/

    public void closeViewer() {
        navigator.closeOverlay();
    }

    public void onNewPageChanged(int pageIndex) {
        viewerController.renderRange(pageIndex);
    }

    public void onViewerClose() {
        viewerController.closeNote();
    }
}
