package app.network;

import app.appcontrollers.*;
import dtos.OnBalanceUpdatedEventDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class EventHandlerTest {

    private AuthController authController;
    private ProfileController profileController;
    private LibraryController libraryController;
    private NotificationController notificationController;
    private ViewerController viewerController;
    private ExplorerController explorerController;
    private StoreController storeController;
    private ModerationController moderationController;
    private ClassesController classesController;

    private EventHandler eventHandler;

    @BeforeEach
    void setUp() {

        authController = mock(AuthController.class);
        profileController = mock(ProfileController.class);
        libraryController = mock(LibraryController.class);
        notificationController = mock(NotificationController.class);
        viewerController = mock(ViewerController.class);
        explorerController = mock(ExplorerController.class);
        storeController = mock(StoreController.class);
        moderationController = mock(ModerationController.class);
        classesController = mock(ClassesController.class);

        AppControllers appControllers = new AppControllers(
                authController,
                profileController,
                libraryController,
                notificationController,
                viewerController,
                explorerController,
                storeController,
                moderationController,
                classesController
        );

        eventHandler = new EventHandler(appControllers);
    }

    @Test
    void handle_OnBalanceUpdatedEvent_ShowNotification() {
        eventHandler.handle(new OnBalanceUpdatedEventDTO(5, true));
        verify(notificationController).showInfo(anyString(), anyString());
        verify(profileController).performUpdateBalance(5);
    }

    @Test
    void handle_OnBalanceUpdatedEvent_NoNotification() {
        eventHandler.handle(new OnBalanceUpdatedEventDTO(5, false));
        verify(notificationController, times(0)).showInfo(anyString(), anyString());
        verify(profileController).performUpdateBalance(5);
    }
}