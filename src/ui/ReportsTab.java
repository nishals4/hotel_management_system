package ui;

import data.DataStore;
import model.Customer;
import model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ReportsTab {

    private Tab      tab;
    private TextArea txtReport;

    public ReportsTab() {
        tab = new Tab("  Reports  ");
        tab.setClosable(false);
        buildUI();
        tab.setOnSelectionChanged(e -> { if (tab.isSelected()) generateReport(); });
    }

    private void buildUI() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color:#f9fafb;");

        Label title = new Label("Hotel Report");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // Refresh button
        HBox btnRow = new HBox(10);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        Button btnRefresh = new Button("Generate Report");
        btnRefresh.setStyle("-fx-background-color:#2980b9; -fx-text-fill:white;" +
                            "-fx-font-weight:bold; -fx-cursor:hand;");
        btnRefresh.setOnAction(e -> generateReport());
        btnRow.getChildren().add(btnRefresh);

        // Dark theme text area
        txtReport = new TextArea();
        txtReport.setEditable(false);
        txtReport.setFont(Font.font("Monospaced", 13));
        txtReport.setStyle(
            "-fx-control-inner-background: #000000;" +
            "-fx-text-fill: #d4d4d4;" +
            "-fx-background-color: #1e1e1e;" +
            "-fx-highlight-fill: #264f78;" +
            "-fx-highlight-text-fill: white;"
        );

        root.getChildren().addAll(title, btnRow, txtReport);
        VBox.setVgrow(txtReport, Priority.ALWAYS);
        tab.setContent(root);
    }

    private void generateReport() {
        StringBuilder sb = new StringBuilder();

        sb.append("\n");
        sb.append("    HOTEL MANAGEMENT SYSTEM - REPORT       \n");
        sb.append("\n\n");

        // Room details
        sb.append("ROOM DETAILS\n");
        sb.append(String.format("%-10s %-12s %-16s %-12s%n",
                  "\nRoom", "Type", "Price/Day(Rs.)", "Status"));
        sb.append("-".repeat(54)).append("\n");
        for (Room r : DataStore.getAllRooms()) {
            sb.append(String.format("%-10d %-12s %-16.2f %-12s%n",
                r.getRoomNumber(), r.getRoomType(),
                r.getPricePerDay(), r.isAvailable() ? "Available" : "Occupied"));
        }
        if (DataStore.getAllRooms().isEmpty())
            sb.append("  (No rooms added yet)\n");

        // Active bookings
        sb.append("\n\nACTIVE BOOKINGS\n");
        sb.append(String.format("%-6s %-18s %-14s %-10s %-8s %-14s%n",
                  "\nID", "Name", "Contact", "Room", "Day(s)", "Bill(Rs.)"));
        sb.append("-".repeat(74)).append("\n");
        for (Customer c : DataStore.getAllCustomers()) {
            sb.append(String.format("%-6d %-18s %-14s %-10d %-8d %-14.2f%n",
                c.getCustomerId(), c.getName(), c.getContact(),
                c.getRoomNumber(), c.getDaysStayed(), c.getTotalBill()));
        }
        if (DataStore.getAllCustomers().isEmpty())
            sb.append("  (No active bookings)\n");

        // Summary
        sb.append("\n\nSUMMARY\n");
        sb.append(String.format("\nTotal Rooms     : %d%n", DataStore.totalRooms()));
        sb.append(String.format("Booked Rooms    : %d%n", DataStore.bookedRooms()));
        sb.append(String.format("Available Rooms : %d%n", DataStore.availableRooms()));
        sb.append(String.format("Total Revenue   : Rs. %.2f%n", DataStore.totalRevenue()));
        sb.append("\n\n");

        txtReport.setText(sb.toString());
    }

    public Tab getTab() { return tab; }
}
