package app.views.fx.pages.home;

import app.models.usermodel.UserModel;
import app.models.usermodel.UserModelListener;
import app.utils.Locales;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.FxHomeViewController;
import app.views.fx.pages.home.explorer.FxExplorerView;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

public class FxHomeView extends FxView<FxHomeViewController> implements UserModelListener {

    private final UserModel userModel;

    private final Supplier<FxUserBoxView> userBoxViewSupplier;
    private FxUserBoxView userBoxView;

    private final Supplier<FxExplorerView> explorerViewSupplier;
    private FxExplorerView explorerView;

    @FXML
    private Label pageTitle;
    @FXML
    private Button yourNotesButton;
    @FXML
    private Button storeButton;
    @FXML
    private Button myListingsButton;
    @FXML
    private Button boughtNotesButton;
    @FXML
    private Button sharedNotesButton;
    @FXML
    private Button loginButton;
    @FXML
    private VBox guestBox;
    @FXML
    private StackPane userBoxContainer;
    @FXML
    private StackPane explorerContainer;

    public FxHomeView(FxHomeViewController controller, UserModel userModel, Supplier<FxUserBoxView> userBoxViewSupplier, Supplier<FxExplorerView> explorerViewSupplier) {
        this.userModel = userModel;
        this.userBoxViewSupplier = userBoxViewSupplier;
        this.explorerViewSupplier = explorerViewSupplier;
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/HomePage.fxml";
    }

    @Override
    protected void onLoaded() {

        subscribe(userModel.addListener(this));

        loginButton.setOnAction(_ -> controller.onLoginButtonClicked());

        yourNotesButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(yourNotesButton));
            controller.onYourNotesButtonClicked();
        });
        boughtNotesButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(boughtNotesButton));
            controller.onBoughtNotesButtonClicked();
        });
        storeButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(storeButton));
            controller.onStoreButtonClicked();
        });
        myListingsButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(myListingsButton));
            controller.onMyListingsButtonClicked();
        });

        controller.tryLoginUsingToken();

        updateUI(this::createExplorer);
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void onLoggedIn() {

        updateUI(() -> {
            if (userBoxView != null) removeChild(userBoxView);

            userBoxView = userBoxViewSupplier.get();
            addChild(userBoxView);
            userBoxContainer.getChildren().setAll(userBoxView.getRoot());

            update();
        });
    }

    @Override
    public void onLoggedOut() {
        updateUI(() -> {
            if (userBoxView != null) removeChild(userBoxView);
            update();
        });
    }

    private void update() {
        setShown(guestBox, !userModel.isLoggedIn());
        setShown(userBoxContainer, userModel.isLoggedIn());
        setShown(storeButton, userModel.isLoggedIn());
        setShown(sharedNotesButton, userModel.isLoggedIn());
        setShown(myListingsButton, userModel.isLoggedIn());
        setShown(boughtNotesButton, userModel.isLoggedIn());
    }

    private void setShown(Node node, boolean show) {
        node.setVisible(show);
        node.setManaged(show);
    }

    private void navBarUpdate(Button clickedButton) {

        if (clickedButton == yourNotesButton) {
            pageTitle.setText(Locales.get("your_notes"));
        } else if (clickedButton == boughtNotesButton) {
            pageTitle.setText(Locales.get("bought_notes"));
        } else if (clickedButton == storeButton) {
            pageTitle.setText(Locales.get("store"));
        } else if (clickedButton == myListingsButton) {
            pageTitle.setText(Locales.get("my_listings"));
        } else if (clickedButton == sharedNotesButton) {
            pageTitle.setText(Locales.get("shared_notes"));
        }

        String activeClassName = "nav-button-active";

        yourNotesButton.getStyleClass().remove(activeClassName);
        boughtNotesButton.getStyleClass().remove(activeClassName);
        storeButton.getStyleClass().remove(activeClassName);
        myListingsButton.getStyleClass().remove(activeClassName);
        sharedNotesButton.getStyleClass().remove(activeClassName);

        clickedButton.getStyleClass().add(activeClassName);
    }

    private void createExplorer() {
        if (explorerView != null) removeChild(explorerView);

        explorerView = explorerViewSupplier.get();
        addChild(explorerView);
        explorerContainer.getChildren().setAll(explorerView.getRoot());
    }
}
