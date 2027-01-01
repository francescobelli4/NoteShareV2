package app.views.fx;

import app.appcontrollers.AppControllers;
import app.models.Models;
import app.views.fx.graphiccontrollers.auth.FxAuthLoginViewController;
import app.views.fx.graphiccontrollers.auth.FxAuthRegisterViewController;
import app.views.fx.graphiccontrollers.auth.FxAuthViewController;
import app.views.fx.graphiccontrollers.dialog.FxDialogViewController;
import app.views.fx.graphiccontrollers.home.FxHomeViewController;
import app.views.fx.graphiccontrollers.home.FxUserBoxController;
import app.views.fx.graphiccontrollers.home.explorer.*;
import app.views.fx.graphiccontrollers.notification.FxNotificationController;
import app.views.fx.graphiccontrollers.overlays.FxListingInfoController;
import app.views.fx.graphiccontrollers.overlays.FxReportedListingInfoController;
import app.views.fx.graphiccontrollers.viewer.FxViewerController;
import app.views.fx.pages.auth.FxAuthLoginView;
import app.views.fx.pages.auth.FxAuthRegisterView;
import app.views.fx.pages.auth.FxAuthView;
import app.views.fx.pages.dialog.FxDialogView;
import app.views.fx.pages.home.FxHomeView;
import app.views.fx.pages.home.FxUserBoxView;
import app.views.fx.pages.home.explorer.*;
import app.views.fx.pages.notification.FxNotificationView;
import app.views.fx.pages.overlays.FxListingInfoView;
import app.views.fx.pages.overlays.FxReportedListingInfoView;
import app.views.fx.pages.viewer.FxViewerView;

/**
 * This class should be the factory that creates every FX view. In this way, editing a view only affects this class.
 */
public class FxViewFactory {

    private final FxNavigator navigator;
    private final Models models;
    private final AppControllers appControllers;

    public FxViewFactory(FxNavigator navigator, Models models, AppControllers appControllers) {
        this.navigator = navigator;
        this.models = models;
        this.appControllers = appControllers;
    }

    public FxHomeView createFxHomeView() {
        FxHomeViewController graphicController = new FxHomeViewController(navigator, this, appControllers.authController(), appControllers.explorerController());
        return new FxHomeView(graphicController, models.userModel(), this::createFxUserBoxView, this::createFxExplorerView);
    }

    public FxUserBoxView createFxUserBoxView() {
        FxUserBoxController graphicsController = new FxUserBoxController(appControllers.profileController(), appControllers.authController(), appControllers.notificationController());
        return new FxUserBoxView(graphicsController, models.userModel(), models.walletModel());
    }

    public FxAuthView createFxAuthView() {
        FxAuthViewController graphicController = new FxAuthViewController(navigator);
        return new FxAuthView(graphicController, models.userModel(), this::createFxAuthLoginView, this::createFxAuthRegisterView);
    }

    public FxAuthLoginView createFxAuthLoginView() {
        FxAuthLoginViewController graphicController = new FxAuthLoginViewController(appControllers.authController());
        return new FxAuthLoginView(graphicController);
    }

    public FxAuthRegisterView createFxAuthRegisterView() {
        FxAuthRegisterViewController graphicController = new FxAuthRegisterViewController(appControllers.authController());
        return new FxAuthRegisterView(graphicController);
    }

    public FxExplorerView createFxExplorerView() {
        FxExplorerController graphicsController = new FxExplorerController(appControllers.explorerController(), appControllers.libraryController(), appControllers.storeController(), appControllers.moderationController(), appControllers.classesController(), appControllers.notificationController(), navigator, this);
        return new FxExplorerView(
                graphicsController,
                models.explorerModel(),
                models.userModel(),
                this::createFxLibraryExplorerTopBarView,
                this::createFxStoreExplorerTopBarView,
                this::createFxMyListingsExplorerTopBarView,
                this::createFxBoughtNotesExplorerTopBarView,
                this::createFxUsersExplorerTopBarView,
                this::createFxReportedNotesExplorerTopBarView,
                this::createFxManageClassesExplorerTopBarView,
                this::createFxMyClassesExplorerTopBarView
        );
    }

    public FxLibraryExplorerTopBarView createFxLibraryExplorerTopBarView() {
        FxLibraryExplorerTopBarController graphicsController = new FxLibraryExplorerTopBarController(appControllers.libraryController(), appControllers.storeController(), appControllers.notificationController(), this, navigator);
        return new FxLibraryExplorerTopBarView(graphicsController, models.libraryModel(), models.userModel(), models.explorerModel());
    }

    public FxStoreExplorerTopBarView createFxStoreExplorerTopBarView() {
        FxStoreExplorerTopBarController graphicsController = new FxStoreExplorerTopBarController(appControllers.storeController(), appControllers.notificationController());
        return new FxStoreExplorerTopBarView(graphicsController);
    }

    public FxMyListingsExplorerTopBarView createFxMyListingsExplorerTopBarView() {
        FxMyListingsExplorerTopBarController graphicsController = new FxMyListingsExplorerTopBarController(appControllers.storeController(), appControllers.notificationController());
        return new FxMyListingsExplorerTopBarView(graphicsController);
    }

    public FxBoughtNotesExplorerTopBarView createFxBoughtNotesExplorerTopBarView() {
        FxBoughtNotesExplorerTopBarController graphicsController = new FxBoughtNotesExplorerTopBarController(this, navigator, appControllers.storeController(), appControllers.libraryController(), appControllers.notificationController());
        return new FxBoughtNotesExplorerTopBarView(graphicsController, models.explorerModel());
    }

    public FxUsersExplorerTopBarView createFxUsersExplorerTopBarView() {
        FxUsersExplorerTopBarController graphicsController = new FxUsersExplorerTopBarController(this, navigator, appControllers.moderationController(), appControllers.notificationController());
        return new FxUsersExplorerTopBarView(graphicsController, models.explorerModel());
    }

    public FxReportedNotesExplorerTopBarView createFxReportedNotesExplorerTopBarView() {
        FxReportedNotesExplorerTopBarController graphicsController = new FxReportedNotesExplorerTopBarController(appControllers.moderationController(), appControllers.notificationController());
        return new FxReportedNotesExplorerTopBarView(graphicsController, models.explorerModel());
    }

    public FxManageClassesExplorerTopBarView createFxManageClassesExplorerTopBarView() {
        FxManageClassesExplorerTopBarController graphicsController = new FxManageClassesExplorerTopBarController(this, navigator, appControllers.classesController(), appControllers.notificationController());
        return new FxManageClassesExplorerTopBarView(graphicsController, models.explorerModel(), models.classesModel());
    }

    public FxMyClassesExplorerTopBarView createFxMyClassesExplorerTopBarView() {
        FxMyClassesExplorerTopBarController graphicsController = new FxMyClassesExplorerTopBarController(this, navigator, appControllers.classesController(), appControllers.notificationController());
        return new FxMyClassesExplorerTopBarView(graphicsController, models.explorerModel(), models.classesModel());
    }

    public FxNotificationView createFxNotificationView() {
        FxNotificationController graphicsController = new FxNotificationController();
        return new FxNotificationView(graphicsController);
    }

    public FxDialogView createFxDialogView() {
        FxDialogViewController graphicsController = new FxDialogViewController(navigator);
        return new FxDialogView(graphicsController);
    }

    public FxViewerView createFxViewerView() {
        FxViewerController graphicsController = new FxViewerController(appControllers.viewerController(), appControllers.notificationController(), navigator);
        return new FxViewerView(graphicsController, models.viewerModel());
    }

    public FxListingInfoView createFxListingInfoView() {
        FxListingInfoController graphicsController = new FxListingInfoController(navigator, appControllers.storeController(), appControllers.notificationController());
        return new FxListingInfoView(graphicsController);
    }

    public FxReportedListingInfoView createFxReportedListingInfoView() {
        FxReportedListingInfoController graphicsController = new FxReportedListingInfoController(navigator, this, appControllers.libraryController(), appControllers.notificationController());
        return new FxReportedListingInfoView(graphicsController);
    }
}
