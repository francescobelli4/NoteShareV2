package app.views.fx.graphiccontrollers.home;

import app.appcontrollers.AuthController;
import app.appcontrollers.NotificationController;
import app.appcontrollers.ProfileController;
import app.utils.Locales;
import app.views.GraphicController;
import errors.ErrorCode;

import java.util.concurrent.CompletableFuture;

public class FxUserBoxController implements GraphicController {

    private final ProfileController profileController;
    private final AuthController authController;
    private final NotificationController notificationController;

    public FxUserBoxController(ProfileController profileController, AuthController authController, NotificationController notificationController) {
        this.profileController = profileController;
        this.authController = authController;
        this.notificationController = notificationController;
    }

    public void onLogoutButtonClicked() {
        authController.performLogout();
    }

    public CompletableFuture<Void> getBalance() {
        return profileController.getBalance();
    }

    public void onError(ErrorCode errorCode, Object... args) {
        notificationController.showError(Locales.get("error"), Locales.getErrorLabel(errorCode, args));
    }
}
