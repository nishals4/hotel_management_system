package ui;

import data.DataStore;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ResourceBundle;


//Controller for DashboardView.fxml (Scene Builder layout).
//Wired via fx:controller="ui.DashboardController" in the FXML.

public class DashboardController implements Initializable {

    // ── Labels injected by FXMLLoader ────────────────────────────────────────
    @FXML private Label lblTotal;
    @FXML private Label lblBooked;
    @FXML private Label lblAvailable;
    @FXML private Label lblRevenue;

    /**
     * Called automatically by FXMLLoader after the FXML fields are injected.
     * Loads initial live stats from DataStore.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refresh();
    }

    /**
     * Public method so MainApp / DashboardTab can call this
     * whenever the tab is selected to show up-to-date numbers.
     */
    public void refresh() {
        lblTotal.setText(String.valueOf(DataStore.totalRooms()));
        lblBooked.setText(String.valueOf(DataStore.bookedRooms()));
        lblAvailable.setText(String.valueOf(DataStore.availableRooms()));
        lblRevenue.setText(String.format("Rs.%.2f", DataStore.totalRevenue()));
    }
}
