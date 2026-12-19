package app.network;

import app.appcontrollers.AppControllers;
import app.utils.Locales;
import dtos.Event;
import dtos.OnBalanceUpdatedEventDTO;

/**
 * This class should only handle events and decide what to do with them. In most cases, it should modify models by
 * interacting with AppControllers.
 */
public class EventHandler {

    private final AppControllers appControllers;

    public EventHandler(AppControllers appControllers) {
        this.appControllers = appControllers;
    }

    public void handle(Event event) {

        switch (event) {

            case OnBalanceUpdatedEventDTO(int balance, boolean showNotification) -> {
                if (showNotification) appControllers.notificationController().showInfo(Locales.get("info"), Locales.get("balance_updated"));
                appControllers.profileController().performUpdateBalance(balance);
            }
        }
    }
}
