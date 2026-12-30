package lefty;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lefty.repository.UserRep;
import lefty.service.AuthService;

public class MainController {
    private static final String[] CATEGORIES = {
            "Garten", "Küche", "Office", "Gaming", "Kameras"
    };
    @FXML
    private BorderPane rootPane;
    @FXML
    private Button titleLabel;
    @FXML
    private TextField searchField;
    @FXML
    private Button createListingButton;
    @FXML
    private StackPane authStackPane;
    @FXML
    private Button loginButton;
    @FXML
    private Button marketplaceNavButton;
    @FXML
    private Button requestsNavButton;
    @FXML
    private Button rentalsNavButton;
    @FXML
    private Button listingsNavButton;
    @FXML
    private MenuButton profileMenuButton;
    @FXML
    private MenuItem logoutMenuItem;
    @FXML
    private Label loginStatusLabel;
    @FXML
    private ComboBox<String> categoryComboBox;
    @FXML
    private ScrollPane marketplaceView;
    @FXML
    private ScrollPane createListingView;
    @FXML
    private FlowPane itemsContainer;
    @FXML
    private FlowPane categoryTagsContainer;
    @FXML
    private VBox placeholderView;
    @FXML
    private Label placeholderTitleLabel;

    private Stage stage;
    private Scene mainScene;
    private AuthService authService = new AuthService(new UserRep());

    @FXML
    private void initialize() {
        categoryComboBox.getItems().setAll("Alle");
        categoryComboBox.getItems().addAll(CATEGORIES);
        ToggleGroup categoryGroup = new ToggleGroup();
        for (String category : CATEGORIES) {
            ToggleButton categoryTag = new ToggleButton(category);
            categoryTag.getStyleClass().add("category-tag");
            categoryTag.setToggleGroup(categoryGroup);
            categoryTagsContainer.getChildren().add(categoryTag);
        }
        setLoggedInState(false, "");
        showMarketplace();
    }

    @FXML
    public void openLogin() throws IOException {
        openAuthenticationView("/fxml/LoginView.fxml", true);
    }

    public void openRegistration() throws IOException {
        openAuthenticationView("/fxml/RegistrationView.fxml", false);
    }

    public void setNavigationTarget(Stage stage, Scene mainScene) {
        this.stage = stage;
        this.mainScene = mainScene;
    }

    public void showMainView() {
        if (mainScene == null) {
            throw new IllegalStateException("Main navigation was not initialized.");
        }
        mainScene.setRoot(rootPane);
    }

    private void openAuthenticationView(String fxmlPath, boolean loginView) throws IOException {
        if (stage == null || mainScene == null) {
            throw new IllegalStateException("Main navigation was not initialized.");
        }

        FXMLLoader loader = new FXMLLoader(MainController.class.getResource(fxmlPath));
        Parent root = loader.load();

        if (loginView) {
            LoginController controller = loader.getController();
            controller.setNavigationTarget(this, stage, mainScene, authService);
        } else {
            RegistrationController controller = loader.getController();
            controller.setNavigationTarget(this, stage, mainScene, authService);
        }
        mainScene.setRoot(root);
    }

    public void setLoggedInState(boolean loggedIn, String username) {
        loginButton.setVisible(!loggedIn);
        loginButton.setManaged(!loggedIn);
        profileMenuButton.setVisible(loggedIn);
        profileMenuButton.setManaged(loggedIn);

        if (loggedIn) {
            String displayName = username == null || username.isBlank() ? "Nutzer" : username;
            profileMenuButton.setText(displayName);
            loginStatusLabel.setText("Eingeloggt als: " + displayName);
        } else {
            profileMenuButton.setText("Profil");
            loginStatusLabel.setText("Nicht eingeloggt");
        }
    }

    @FXML
    private void logout() {
        setLoggedInState(false, "");
        showMarketplace();
    }

    @FXML
    private void showMarketplace() {
        setActiveNavigation(marketplaceNavButton);
        marketplaceView.setVisible(true);
        marketplaceView.setManaged(true);
        createListingView.setVisible(false);
        createListingView.setManaged(false);
        placeholderView.setVisible(false);
        placeholderView.setManaged(false);
    }

    @FXML
    private void showCreateListing() {
        marketplaceView.setVisible(false);
        marketplaceView.setManaged(false);
        createListingView.setVisible(true);
        createListingView.setManaged(true);
        placeholderView.setVisible(false);
        placeholderView.setManaged(false);
        createListingView.setVvalue(0);
    }

    @FXML
    private void showRequests() {
        showPlaceholder("Anfragen", requestsNavButton);
    }

    @FXML
    private void showRentals() {
        showPlaceholder("Meine Ausleihen", rentalsNavButton);
    }

    @FXML
    private void showListings() {
        showPlaceholder("Meine Inserate", listingsNavButton);
    }

    private void showPlaceholder(String title, Button selectedButton) {
        setActiveNavigation(selectedButton);
        placeholderTitleLabel.setText(title);
        marketplaceView.setVisible(false);
        marketplaceView.setManaged(false);
        createListingView.setVisible(false);
        createListingView.setManaged(false);
        placeholderView.setVisible(true);
        placeholderView.setManaged(true);
    }

    private void setActiveNavigation(Button selectedButton) {
        for (Button button : new Button[]{
                marketplaceNavButton, requestsNavButton, rentalsNavButton, listingsNavButton}) {
            button.getStyleClass().remove("selected");
        }
        selectedButton.getStyleClass().add("selected");
    }
}
