package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;


//LoginPage — now loads its UI from LoginView.fxml (Scene Builder layout).
//The login logic lives in LoginController.java.
//This class simply loads the FXML and wires up the stage.
 
public class LoginPage {

    private final Stage loginStage;

    public LoginPage(Stage loginStage) {
        this.loginStage = loginStage;
    }

    public void show() {
        try {
            // ── Load FXML created in Scene Builder ────────────────────────────
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("LoginView.fxml")
            );
            Parent root = loader.load();

            // ── Optional: F11 full-screen toggle ─────────────────────────────
            Scene scene = new Scene(root, 620, 380);
            scene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.F11)
                    loginStage.setFullScreen(!loginStage.isFullScreen());
            });

            loginStage.setTitle("Hotel Management System - Login");
            loginStage.setResizable(true);
            loginStage.setScene(scene);
            loginStage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Could not load LoginView.fxml — check the file path.");
        }
    }
}
