package lefty;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lefty.model.Item;
import lefty.repository.ItemRep;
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
    private ScrollPane myListingsView;
    @FXML
    private FlowPane itemsContainer;
    @FXML
    private FlowPane myListingsContainer;
    @FXML
    private FlowPane categoryTagsContainer;
    @FXML
    private Label selectedImageLabel;
    @FXML
    private Label listingErrorLabel;
    @FXML
    private TextField priceField;
    @FXML
    private TextField listingTitleField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private TextField zipField;
    @FXML
    private TextField cityField;
    @FXML
    private VBox placeholderView;
    @FXML
    private Label placeholderTitleLabel;

    private Stage stage;
    private Scene mainScene;
    private AuthService authService = new AuthService(new UserRep());
    private ItemRep itemRep = new ItemRep();
    private ToggleGroup categoryGroup = new ToggleGroup();
    private String currentUsername = "";
    private File selectedImageFile;

    @FXML
    private void initialize() {
        categoryComboBox.getItems().setAll("Alle");
        categoryComboBox.getItems().addAll(CATEGORIES);

        for (String category : CATEGORIES) {
            ToggleButton categoryTag = new ToggleButton(category);
            categoryTag.getStyleClass().add("category-tag");
            categoryTag.setToggleGroup(categoryGroup);
            categoryTagsContainer.getChildren().add(categoryTag);
        }

        setLoggedInState(false, "");
        refreshMarketplace();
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
            this.currentUsername = displayName;
            profileMenuButton.setText(displayName);
            loginStatusLabel.setText("Eingeloggt als: " + displayName);
        } else {
            this.currentUsername = "";
            profileMenuButton.setText("Profil");
            loginStatusLabel.setText("Nicht eingeloggt");
        }

        refreshMarketplace();
        refreshMyListings();
    }

    @FXML
    private void logout() {
        setLoggedInState(false, "");
        showMarketplace();
    }

    @FXML
    private void handleSelectImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Bild auswählen");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Bilder", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
        );

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedImageFile = file;
            selectedImageLabel.setText("Ausgewählt: " + file.getName());
        }
    }

    @FXML
    private void handleCreateListing() {
        if (currentUsername == null || currentUsername.isBlank()) {
            showListingError("Bitte zuerst einloggen, um ein Inserat zu veröffentlichen.");
            return;
        }

        String title = listingTitleField.getText().trim();
        String priceText = priceField.getText().trim().replace(",", ".");
        String description = descriptionField.getText().trim();
        String location = (zipField.getText().trim() + " " + cityField.getText().trim()).trim();

        ToggleButton selectedTag = (ToggleButton) categoryGroup.getSelectedToggle();
        String category = selectedTag != null ? selectedTag.getText() : "Sonstiges";

        if (title.isBlank() || priceText.isBlank() || location.isBlank()) {
            showListingError("Bitte Titel, Preis/Tag sowie PLZ oder Ort ausfüllen.");
            return;
        }

        if (title.contains(";") || description.contains(";") || location.contains(";")) {
            showListingError("Das Zeichen ';' ist in den Eingaben nicht erlaubt.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price < 0) {
                showListingError("Der Preis darf nicht negativ sein.");
                return;
            }
        } catch (NumberFormatException e) {
            showListingError("Bitte einen gültigen Zahlenwert als Preis eingeben (z. B. 10 oder 12.50).");
            return;
        }

        hideListingError();

        String id = String.valueOf(System.currentTimeMillis());
        String savedImagePath = "";

        if (selectedImageFile != null) {
            try {
                Path imagesDir = Path.of("data", "images");
                Files.createDirectories(imagesDir);
                String fileName = id + "_" + selectedImageFile.getName().replace(";", "_");
                Path target = imagesDir.resolve(fileName);
                Files.copy(selectedImageFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                savedImagePath = target.toString();
            } catch (IOException e) {
                showListingError("Bild konnte nicht gespeichert werden: " + e.getMessage());
                return;
            }
        }

        Item newItem = new Item(id, title, category, price, location, description, currentUsername, savedImagePath);
        itemRep.save(newItem);

        refreshMarketplace();
        refreshMyListings();
        clearListingForm();
        showListings();
    }

    private void showListingError(String message) {
        if (listingErrorLabel != null) {
            listingErrorLabel.setText(message);
            listingErrorLabel.setVisible(true);
            listingErrorLabel.setManaged(true);
        }
        System.out.println(message);
    }

    private void hideListingError() {
        if (listingErrorLabel != null) {
            listingErrorLabel.setText("");
            listingErrorLabel.setVisible(false);
            listingErrorLabel.setManaged(false);
        }
    }

    private void refreshMarketplace() {
        itemsContainer.getChildren().clear();
        for (Item item : itemRep.getAll()) {
            itemsContainer.getChildren().add(createItemCard(item, false));
        }
    }

    private void refreshMyListings() {
        myListingsContainer.getChildren().clear();
        for (Item item : itemRep.getByOwner(currentUsername)) {
            myListingsContainer.getChildren().add(createItemCard(item, true));
        }
    }

    private VBox createItemCard(Item item, boolean isOwnView) {
        VBox card = new VBox(8);
        card.setPrefWidth(255);
        card.getStyleClass().add("item-card");

        if (item.getImagePath() != null && !item.getImagePath().isBlank()) {
            File imgFile = new File(item.getImagePath());
            if (imgFile.exists()) {
                ImageView imageView = new ImageView(new Image(imgFile.toURI().toString()));
                imageView.setFitWidth(235);
                imageView.setFitHeight(135);
                imageView.setPreserveRatio(true);
                card.getChildren().add(imageView);
            } else {
                Region imagePlaceholder = new Region();
                imagePlaceholder.setPrefHeight(135);
                imagePlaceholder.getStyleClass().add("placeholder-image");
                card.getChildren().add(imagePlaceholder);
            }
        } else {
            Region imagePlaceholder = new Region();
            imagePlaceholder.setPrefHeight(135);
            imagePlaceholder.getStyleClass().add("placeholder-image");
            card.getChildren().add(imagePlaceholder);
        }

        Label title = new Label(item.getTitle());
        title.getStyleClass().add("item-title");

        Label detail = new Label(item.getCategory() + " · " + item.getPricePerDay() + " € / Tag");
        detail.getStyleClass().add("item-detail");

        Label location = new Label(item.getLocation());
        location.getStyleClass().add("item-location");

        Button actionButton = new Button();
        actionButton.setMaxWidth(Double.MAX_VALUE);

        if (isOwnView || (!currentUsername.isBlank() && item.getOwnerUsername().equalsIgnoreCase(currentUsername))) {
            actionButton.setText("Löschen");
            actionButton.getStyleClass().add("reset-button");
            actionButton.setOnAction(e -> {
                itemRep.delete(item);
                refreshMarketplace();
                refreshMyListings();
            });
        } else {
            actionButton.setText("Anfragen");
            actionButton.getStyleClass().add("primary-button");
        }

        card.getChildren().addAll(title, detail, location, actionButton);
        return card;
    }

    private void clearListingForm() {
        listingTitleField.clear();
        priceField.clear();
        descriptionField.clear();
        zipField.clear();
        cityField.clear();
        selectedImageFile = null;
        selectedImageLabel.setText("Unterstützte Formate: JPG, PNG, GIF, WEBP");
        hideListingError();
        if (categoryGroup.getSelectedToggle() != null) {
            categoryGroup.getSelectedToggle().setSelected(false);
        }
    }

    @FXML
    private void showMarketplace() {
        setActiveNavigation(marketplaceNavButton);
        refreshMarketplace();
        marketplaceView.setVisible(true);
        marketplaceView.setManaged(true);
        createListingView.setVisible(false);
        createListingView.setManaged(false);
        myListingsView.setVisible(false);
        myListingsView.setManaged(false);
        placeholderView.setVisible(false);
        placeholderView.setManaged(false);
    }

    @FXML
    private void showCreateListing() {
        hideListingError();
        marketplaceView.setVisible(false);
        marketplaceView.setManaged(false);
        createListingView.setVisible(true);
        createListingView.setManaged(true);
        myListingsView.setVisible(false);
        myListingsView.setManaged(false);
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
        setActiveNavigation(listingsNavButton);
        refreshMyListings();
        marketplaceView.setVisible(false);
        marketplaceView.setManaged(false);
        createListingView.setVisible(false);
        createListingView.setManaged(false);
        myListingsView.setVisible(true);
        myListingsView.setManaged(true);
        placeholderView.setVisible(false);
        placeholderView.setManaged(false);
    }

    private void showPlaceholder(String title, Button selectedButton) {
        setActiveNavigation(selectedButton);
        placeholderTitleLabel.setText(title);
        marketplaceView.setVisible(false);
        marketplaceView.setManaged(false);
        createListingView.setVisible(false);
        createListingView.setManaged(false);
        myListingsView.setVisible(false);
        myListingsView.setManaged(false);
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
