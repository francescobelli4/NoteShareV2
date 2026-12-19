package app.views.fx.pages.home;

import app.exceptions.ProfileException;
import app.models.usermodel.UserModel;
import app.models.usermodel.UserModelListener;
import app.models.walletmodel.WalletModel;
import app.models.walletmodel.WalletModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.FxUserBoxController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import permissions.Permission;

public class FxUserBoxView extends FxView<FxUserBoxController> implements UserModelListener, WalletModelListener {

    private final UserModel userModel;
    private final WalletModel walletModel;

    @FXML
    private Label usernameLabel;
    @FXML
    private Label coinsLabel;
    @FXML
    private Button logoutButton;

    public FxUserBoxView(FxUserBoxController controller, UserModel userModel, WalletModel walletModel) {
        this.userModel = userModel;
        this.walletModel = walletModel;
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/UserBox.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(walletModel.addListener(this));
        subscribe(userModel.addListener(this));

        logoutButton.setOnAction(_ -> controller.onLogoutButtonClicked());

        if (userModel.hasPermission(Permission.USE_COINS)) {
            controller.getBalance().exceptionally(error -> {

                Throwable cause = error.getCause() != null ? error.getCause() : error;

                if (cause instanceof ProfileException profileException) {
                    updateUI(() -> controller.onError(profileException.getProfileError()));
                } else {
                    updateUI(() -> controller.onError(null));
                }

                return null;
            });
        }
        updateUI(this::update);
    }

    private void update() {

        if (userModel.isLoggedIn()) {
            usernameLabel.setText(userModel.getUsername());

            updateCoins();
        }
    }

    private void updateCoins() {
        if (userModel.hasPermission(Permission.USE_COINS)) {

            coinsLabel.setManaged(true);
            coinsLabel.setVisible(true);

            coinsLabel.setText(String.format("%s", walletModel.getBalance()));
        }
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void onLoggedIn() {
       updateUI(this::update);
    }

    @Override
    public void onLoggedOut() {
        // Still not done :D
    }

    @Override
    public void onBalanceUpdated() {
        updateUI(this::updateCoins);
    }
}
