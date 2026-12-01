package app.models;

import app.appcontrollers.StoreController;
import app.models.explorermodel.ExplorerModel;
import app.models.librarymodel.LibraryModel;
import app.models.notemodel.NoteModel;
import app.models.notificationmodel.NotificationModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.models.walletmodel.WalletModel;

public record Models(UserModel userModel, WalletModel walletModel, ExplorerModel explorerModel, LibraryModel libraryModel, NotificationModel notificationModel, NoteModel noteModel, StoreModel storeModel) { }
