package app.models;

import app.models.classmodel.ClassesModel;
import app.models.explorermodel.ExplorerModel;
import app.models.librarymodel.LibraryModel;
import app.models.moderationmodel.ModerationModel;
import app.models.notificationmodel.NotificationModel;
import app.models.storemodel.StoreModel;
import app.models.usermodel.UserModel;
import app.models.viewermodel.ViewerModel;
import app.models.walletmodel.WalletModel;

public record Models(UserModel userModel, WalletModel walletModel, ExplorerModel explorerModel, LibraryModel libraryModel, NotificationModel notificationModel, ViewerModel viewerModel, StoreModel storeModel, ModerationModel moderationModel, ClassesModel classesModel) { }
