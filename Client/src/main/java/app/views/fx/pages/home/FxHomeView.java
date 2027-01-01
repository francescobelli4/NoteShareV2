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
    private Button manageClassesButton;
    @FXML
    private Button myClassesButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button reportedNotesButton;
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
        usersButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(usersButton));
            controller.onUsersButtonClicked();
        });
        reportedNotesButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(reportedNotesButton));
            controller.onReportedNotesButtonClicked();
        });
        manageClassesButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(manageClassesButton));
            controller.onManageClassesButtonClicked();
        });
        myClassesButton.setOnAction(_ -> {
            updateUI(() -> navBarUpdate(myClassesButton));
            controller.onMyClassesButtonClicked();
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
            updateUserBox();
            updateLeftBarButtons();
        });
    }

    @Override
    public void onLoggedOut() {
        updateUI(() -> {
            updateUserBox();
            updateLeftBarButtons();
        });
    }

    private void updateLeftBarButtons() {

        switch (userModel.getRole()) {
            case STUDENT -> {
                navBarUpdate(yourNotesButton);
                controller.onYourNotesButtonClicked();
                setShown(yourNotesButton, true);
                setShown(boughtNotesButton, userModel.isLoggedIn());
                setShown(storeButton, userModel.isLoggedIn());
                setShown(myListingsButton, userModel.isLoggedIn());
                setShown(myClassesButton, userModel.isLoggedIn());
                setShown(manageClassesButton, false);
                setShown(usersButton, false);
                setShown(reportedNotesButton, false);
            }
            case TEACHER ->  {
                controller.onManageClassesButtonClicked();
                navBarUpdate(manageClassesButton);
                setShown(yourNotesButton, false);
                setShown(boughtNotesButton, false);
                setShown(storeButton, false);
                setShown(myListingsButton, false);
                setShown(myClassesButton, false);
                setShown(manageClassesButton, userModel.isLoggedIn());
                setShown(usersButton, false);
                setShown(reportedNotesButton, false);
            }
            case MODERATOR -> {
                controller.onUsersButtonClicked();
                navBarUpdate(usersButton);
                setShown(yourNotesButton, false);
                setShown(boughtNotesButton, false);
                setShown(storeButton, false);
                setShown(myListingsButton, false);
                setShown(myClassesButton, false);
                setShown(manageClassesButton, false);
                setShown(usersButton, userModel.isLoggedIn());
                setShown(reportedNotesButton, userModel.isLoggedIn());
            }
            case null -> {
                navBarUpdate(yourNotesButton);
                setShown(yourNotesButton, true);
                setShown(boughtNotesButton, false);
                setShown(storeButton, false);
                setShown(myListingsButton, false);
                setShown(myClassesButton, false);
                setShown(manageClassesButton, false);
                setShown(usersButton, false);
                setShown(reportedNotesButton, false);
            }
        }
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
        } else if (clickedButton == manageClassesButton) {
            pageTitle.setText(Locales.get("manage_classes"));
        } else if (clickedButton == myClassesButton) {
            pageTitle.setText(Locales.get("my_classes"));
        } else if (clickedButton == usersButton) {
            pageTitle.setText(Locales.get("users"));
        } else if (clickedButton == reportedNotesButton) {
            pageTitle.setText(Locales.get("reported_notes"));
        }

        String activeClassName = "nav-button-active";

        yourNotesButton.getStyleClass().remove(activeClassName);
        boughtNotesButton.getStyleClass().remove(activeClassName);
        storeButton.getStyleClass().remove(activeClassName);
        myListingsButton.getStyleClass().remove(activeClassName);
        manageClassesButton.getStyleClass().remove(activeClassName);
        myClassesButton.getStyleClass().remove(activeClassName);
        usersButton.getStyleClass().remove(activeClassName);
        reportedNotesButton.getStyleClass().remove(activeClassName);

        clickedButton.getStyleClass().add(activeClassName);
    }

    private void updateUserBox() {
        if (userBoxView != null) removeChild(userBoxView);

        setShown(userBoxContainer, userModel.isLoggedIn());
        setShown(guestBox, !userModel.isLoggedIn());

        if (userModel.isLoggedIn()) {
            userBoxView = userBoxViewSupplier.get();
            addChild(userBoxView);
            userBoxContainer.getChildren().setAll(userBoxView.getRoot());
        }
    }

    private void createExplorer() {
        if (explorerView != null) removeChild(explorerView);

        explorerView = explorerViewSupplier.get();
        addChild(explorerView);
        explorerContainer.getChildren().setAll(explorerView.getRoot());
    }

    private void setShown(Node node, boolean show) {
        node.setVisible(show);
        node.setManaged(show);
    }
}
