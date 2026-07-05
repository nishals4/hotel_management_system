import javafx.application.Application;
import javafx.stage.Stage;
import ui.LoginPage;

public class HotelApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Show login page first
        LoginPage loginPage = new LoginPage(primaryStage);
        loginPage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
