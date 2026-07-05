package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Tab;


//DashboardTab — loads its UI from DashboardView.fxml (Scene Builder layout).
//Live stats are managed by DashboardController.java.
 
public class DashboardTab {

    private final Tab                tab;
    private       DashboardController controller;

    public DashboardTab() {
        tab = new Tab("  Dashboard  ");
        tab.setClosable(false);

        try {
            // ── Load FXML created in Scene Builder ────────────────────────────
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("DashboardView.fxml")
            );
            Parent root = loader.load();

            // Keep a reference to the controller so MainApp can call refresh()
            controller = loader.getController();

            tab.setContent(root);

        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Could not load DashboardView.fxml — check the file path.");
        }

        // Auto-refresh when this tab is selected
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected() && controller != null) controller.refresh();
        });
    }

    /** Called from MainApp on startup to load initial numbers. */
    public void refresh() {
        if (controller != null) controller.refresh();
    }

    public Tab getTab() { return tab; }
}
