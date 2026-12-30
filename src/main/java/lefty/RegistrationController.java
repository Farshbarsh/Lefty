package lefty;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lefty.exceptions.AuthException;
import lefty.model.User;
import lefty.service.AuthService;

public class RegistrationController {
    @FXML
    private Label titleLabel;
    @FXML
    private Label subtitleLabel;
    @FXML
    private Label firstNameLabel;
    @FXML
    private TextField firstNameField;
    @FXML
    private Label lastNameLabel;
    @FXML
    private TextField lastNameField;
    @FXML
    private Label registrationUsernameLabel;
    @FXML
    private TextField registrationUsernameField;
    @FXML
    private Label emailLabel;
    @FXML
    private TextField emailField;
    @FXML
    private Label passwordLabel;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label repeatPasswordLabel;
    @FXML
    private PasswordField repeatPasswordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button submitLoginButton;
    @FXML
    private Button backButton;

    private MainController mainController;
    private Stage stage;
    private Scene mainScene;
    private AuthService authService;

    void setNavigationTarget(MainController mainController, Stage stage, Scene mainScene, AuthService authService) {
        this.mainController = mainController;
        this.stage = stage;
        this.mainScene = mainScene;
        this.authService = authService;
    }

    @FXML
    private void handleBack() {
        returnToMain(false, "");
    }

    @FXML
    private void handleLogin() {
        try {
            User newUser = authService.register(
                    firstNameField.getText(),
                    lastNameField.getText(),
                    registrationUsernameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    repeatPasswordField.getText()
            );

            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            returnToMain(true, newUser.getUsername());
        } catch (AuthException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    @FXML
    private void handleOpenLogin() throws IOException {
        if (mainController == null) {
            throw new IllegalStateException("Registration navigation was not initialized.");
        }
        mainController.openLogin();
    }

    private void returnToMain(boolean loggedIn, String username) {
        if (mainController == null || stage == null || mainScene == null) {
            throw new IllegalStateException("Registration navigation was not initialized.");
        }

        if (loggedIn) {
            mainController.setLoggedInState(true, username);
        }
        mainController.showMainView();
    }
}
