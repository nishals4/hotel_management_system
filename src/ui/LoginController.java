package ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for LoginView.fxml (Scene Builder layout).
 * Wired via fx:controller="ui.LoginController" in the FXML.
 */
public class LoginController {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "hotel123";

    // ── Fields injected by FXMLLoader from LoginView.fxml ────────────────────
    @FXML private TextField     txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label         lblError;

    /**
     * Called by the Sign In button (onAction="#handleLogin") and
     * by pressing Enter inside the password field.
     */
    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            // Close login window and open main app
            Stage loginStage = (Stage) txtUsername.getScene().getWindow();
            loginStage.close();

            Stage mainStage = new Stage();
            new MainApp().start(mainStage);
        } else {
            lblError.setText("Invalid credentials. Try admin / hotel123");
        }
    }
}
