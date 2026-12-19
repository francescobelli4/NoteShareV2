package app.models;

import app.models.explorermodel.ExplorerModel;
import app.models.librarymodel.LibraryModel;
import app.models.notificationmodel.NotificationModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.models.usermodel.UserModelListener;
import app.models.viewermodel.ViewerModel;
import app.models.walletmodel.WalletModel;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ModelsManagerTest {

    @Test
    void logOutTest() {
        UserModel userModel = mock(UserModel.class);
        WalletModel wallet = mock(WalletModel.class);
        ExplorerModel explorer = mock(ExplorerModel.class);
        LibraryModel library = mock(LibraryModel.class);
        NotificationModel notification = mock(NotificationModel.class);
        ViewerModel viewer = mock(ViewerModel.class);
        StoreModel store = mock(StoreModel.class);

        List<Model> models = List.of(userModel, wallet, explorer, library, notification, viewer, store);
        Models m = new Models(userModel, wallet, explorer, library, notification, viewer, store);

        new ModelsManager(m);

        ArgumentCaptor<UserModelListener> captor = ArgumentCaptor.forClass(UserModelListener.class);
        verify(userModel).addListener(captor.capture());

        // ModelsManager's OnLoggedOut :D
        captor.getValue().onLoggedOut();

        for (Model model : models) {
            verify(model).reset();
        }
    }
}