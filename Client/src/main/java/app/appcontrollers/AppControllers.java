package app.appcontrollers;

public record AppControllers(AuthController authController, ProfileController profileController, LibraryController libraryController, NotificationController notificationController, ViewerController viewerController, ExplorerController explorerController, StoreController storeController) {
}
