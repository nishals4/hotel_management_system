package ui;

import data.DataStore;
import model.Room;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RoomTab {

    private Tab tab;
    private TableView<RoomRow>       tableView;
    private ObservableList<RoomRow>  allRows;
    private FilteredList<RoomRow>    filteredRows;

    private TextField  txtRoomNo, txtPrice, txtSearch;
    private ComboBox<String> cmbType, cmbFilter;
    private Label      lblStatus;

    public RoomTab() {
        tab = new Tab("  Rooms  ");
        tab.setClosable(false);
        buildUI();
        tab.setOnSelectionChanged(e -> { if (tab.isSelected()) refreshTable(); });
    }

    private void buildUI() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color:#f9fafb;");

        Label title = new Label("Room Management");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // ── Add Room Form ──────────────────────────────────────────────────────
        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(10);
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color:#eaf0fb; -fx-background-radius:8;");

        Label formTitle = new Label("Add New Room");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        form.add(formTitle, 0, 0, 4, 1);

        txtRoomNo = new TextField(); txtRoomNo.setPromptText("e.g. 101");
        txtPrice  = new TextField(); txtPrice.setPromptText("e.g. 2500");
        cmbType   = new ComboBox<>(FXCollections.observableArrayList(
                        "Single", "Double", "Deluxe", "Suite"));
        cmbType.setPromptText("Select Type");

        Button btnAdd = new Button("Add Room");
        btnAdd.setStyle("-fx-background-color:#3498db; -fx-text-fill:white;" +
                        "-fx-font-weight:bold; -fx-cursor:hand;");
        btnAdd.setOnAction(e -> addRoom());

        form.add(new Label("Room No:"),   0, 1); form.add(txtRoomNo, 1, 1);
        form.add(new Label("Type:"),      2, 1); form.add(cmbType,   3, 1);
        form.add(new Label("Price/Day:"), 0, 2); form.add(txtPrice,  1, 2);
        form.add(btnAdd,                  3, 2);

        lblStatus = new Label();
        lblStatus.setFont(Font.font("Arial", 12));

        // ── Search / Filter Bar ────────────────────────────────────────────────
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        txtSearch = new TextField();
        txtSearch.setPromptText("Search by room number or type...");
        txtSearch.setPrefWidth(260);
        txtSearch.textProperty().addListener((obs, o, n) -> applyFilter());

        cmbFilter = new ComboBox<>(FXCollections.observableArrayList(
                        "All", "Available", "Occupied"));
        cmbFilter.setValue("All");
        cmbFilter.setOnAction(e -> applyFilter());

        Button btnRefresh = new Button("Refresh");
        btnRefresh.setOnAction(e -> refreshTable());

        filterBar.getChildren().addAll(
            new Label("Show:"), cmbFilter,
            new Label("Search:"), txtSearch,
            btnRefresh
        );

        // ── Table ──────────────────────────────────────────────────────────────
        tableView = buildTable();

        root.getChildren().addAll(title, form, lblStatus, filterBar, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        tab.setContent(root);
    }

    private TableView<RoomRow> buildTable() {
        TableView<RoomRow> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("No rooms found. Add a room above."));

        TableColumn<RoomRow, Integer> colNo   = new TableColumn<>("Room Number");
        TableColumn<RoomRow, String>  colType = new TableColumn<>("Type");
        TableColumn<RoomRow, Double>  colPr   = new TableColumn<>("Price/Day (Rs.)");
        TableColumn<RoomRow, String>  colSt   = new TableColumn<>("Status");

        colNo.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colPr.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        colSt.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Color-coded status column
        colSt.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Available"))
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    else
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                }
            }
        });

        @SuppressWarnings("unchecked")
        TableColumn<RoomRow, ?>[] cols = new TableColumn[]{colNo, colType, colPr, colSt};
        tv.getColumns().addAll(cols);

        allRows      = FXCollections.observableArrayList();
        filteredRows = new FilteredList<>(allRows, r -> true);
        tv.setItems(filteredRows);
        return tv;
    }

    private void addRoom() {
        lblStatus.setStyle("-fx-text-fill: red;");
        try {
            int    roomNo = Integer.parseInt(txtRoomNo.getText().trim());
            String type   = cmbType.getValue();
            double price  = Double.parseDouble(txtPrice.getText().trim());

            if (type == null)  { lblStatus.setText("Please select a room type."); return; }
            if (price <= 0)    { lblStatus.setText("Price must be a positive value."); return; }

            boolean added = DataStore.addRoom(new Room(roomNo, type, price));
            if (added) {
                lblStatus.setStyle("-fx-text-fill: #27ae60;");
                lblStatus.setText("Room " + roomNo + " added successfully!");
                clearForm();
                refreshTable();
            } else {
                lblStatus.setText("Room number " + roomNo + " already exists.");
            }
        } catch (NumberFormatException ex) {
            lblStatus.setText("Invalid input. Room Number and Price must be numeric.");
        }
    }

    private void clearForm() {
        txtRoomNo.clear();
        cmbType.setValue(null);
        txtPrice.clear();
    }

    public void refreshTable() {
        allRows.clear();
        for (Room r : DataStore.getAllRooms())
            allRows.add(new RoomRow(
                r.getRoomNumber(), r.getRoomType(),
                r.getPricePerDay(), r.isAvailable() ? "Available" : "Occupied"
            ));
        applyFilter();
    }

    private void applyFilter() {
        String search = txtSearch.getText().toLowerCase().trim();
        String filter = cmbFilter.getValue();

        filteredRows.setPredicate(row -> {
            boolean statusOk =
                filter == null || filter.equals("All") ||
                (filter.equals("Available") && row.getStatus().equals("Available")) ||
                (filter.equals("Occupied")  && row.getStatus().equals("Occupied"));

            boolean searchOk =
                search.isEmpty() ||
                String.valueOf(row.getRoomNumber()).contains(search) ||
                row.getRoomType().toLowerCase().contains(search);

            return statusOk && searchOk;
        });
    }

    public Tab getTab() { return tab; }

    // ── TableView Row Model ────────────────────────────────────────────────────
    public static class RoomRow {
        private final SimpleIntegerProperty roomNumber;
        private final SimpleStringProperty  roomType;
        private final SimpleDoubleProperty  pricePerDay;
        private final SimpleStringProperty  status;

        public RoomRow(int rn, String rt, double pp, String st) {
            roomNumber  = new SimpleIntegerProperty(rn);
            roomType    = new SimpleStringProperty(rt);
            pricePerDay = new SimpleDoubleProperty(pp);
            status      = new SimpleStringProperty(st);
        }

        public int    getRoomNumber()  { return roomNumber.get(); }
        public String getRoomType()    { return roomType.get(); }
        public double getPricePerDay() { return pricePerDay.get(); }
        public String getStatus()      { return status.get(); }

        public IntegerProperty roomNumberProperty()  { return roomNumber; }
        public StringProperty  roomTypeProperty()    { return roomType; }
        public DoubleProperty  pricePerDayProperty() { return pricePerDay; }
        public StringProperty  statusProperty()      { return status; }
    }
}
