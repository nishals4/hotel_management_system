package ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp {

    public void start(Stage primaryStage) {

        // Build all tabs
        DashboardTab dashboardTab = new DashboardTab();
        RoomTab      roomTab      = new RoomTab();
        BookingTab   bookingTab   = new BookingTab(roomTab);
        ReportsTab   reportsTab   = new ReportsTab();

        // Tab pane (Tab-based navigation)
        TabPane tabPane = new TabPane();
        tabPane.setTabMinHeight(32);
        tabPane.setStyle("-fx-font-size: 13px;");
        tabPane.getTabs().addAll(
            dashboardTab.getTab(),
            roomTab.getTab(),
            bookingTab.getTab(),
            reportsTab.getTab()
        );

        // Initial data load into views
        dashboardTab.refresh();
        roomTab.refreshTable();

        VBox root = new VBox(tabPane);
        VBox.setVgrow(tabPane, javafx.scene.layout.Priority.ALWAYS);
        root.setPadding(new Insets(0));

        Scene scene = new Scene(root, 920, 640);

        primaryStage.setTitle("Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(720);
        primaryStage.setMinHeight(520);
        primaryStage.show();
    }
}
