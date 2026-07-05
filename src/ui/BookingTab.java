package ui;

import data.DataStore;
import model.Customer;
import model.Room;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

public class BookingTab {

    private Tab tab;
    private TableView<BookingRow>       tableView;
    private ObservableList<BookingRow>  tableData;

    private TextField        txtName, txtContact, txtDays, txtCheckoutRoom;
    private ComboBox<String> cmbRoom;
    private Label            lblBookStatus, lblCheckoutStatus, lblBillEstimate;

    private RoomTab roomTabRef;   // to refresh room table after booking/checkout

    public BookingTab(RoomTab roomTabRef) {
        this.roomTabRef = roomTabRef;
        tab = new Tab("  Book / Checkout  ");
        tab.setClosable(false);
        buildUI();
        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) { refreshRoomCombo(); refreshTable(); }
        });
    }

    private void buildUI() {
        VBox root = new VBox(18);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color:#f9fafb;");

        Label title = new Label("Room Booking & Checkout");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // ── Booking Form ───────────────────────────────────────────────────────
        GridPane bookForm = new GridPane();
        bookForm.setHgap(12); bookForm.setVgap(10);
        bookForm.setPadding(new Insets(15));
        bookForm.setStyle("-fx-background-color:#eafaf1; -fx-background-radius:8;");

        Label bookTitle = new Label("Book a Room");
        bookTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        bookForm.add(bookTitle, 0, 0, 4, 1);

        txtName    = new TextField(); txtName.setPromptText("Customer Name");
        txtContact = new TextField(); txtContact.setPromptText("Contact Number");
        txtDays    = new TextField(); txtDays.setPromptText("No. of Days");

        cmbRoom = new ComboBox<>();
        cmbRoom.setPromptText("Select Available Room");
        cmbRoom.setPrefWidth(230);

        // Bill estimate label
        lblBillEstimate = new Label("Estimated Bill: Rs. 0.00");
        lblBillEstimate.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lblBillEstimate.setStyle("-fx-text-fill: #8e44ad;");

        // Update bill whenever room or days changes
        cmbRoom.setOnAction(e -> updateBillEstimate());
        txtDays.textProperty().addListener((obs, o, n) -> updateBillEstimate());

        Button btnBook = new Button("Book Room");
        btnBook.setStyle("-fx-background-color:#27ae60; -fx-text-fill:white;" +
                         "-fx-font-weight:bold; -fx-cursor:hand;");
        btnBook.setOnAction(e -> bookRoom());

        lblBookStatus = new Label();
        lblBookStatus.setFont(Font.font("Arial", 12));

        bookForm.add(new Label("Name:"),      0, 1); bookForm.add(txtName,    1, 1);
        bookForm.add(new Label("Contact:"),   2, 1); bookForm.add(txtContact, 3, 1);
        bookForm.add(new Label("Room:"),      0, 2); bookForm.add(cmbRoom,    1, 2);
        bookForm.add(new Label("Days:"),      2, 2); bookForm.add(txtDays,    3, 2);
        bookForm.add(lblBillEstimate,         0, 3, 3, 1);
        bookForm.add(btnBook,                 3, 3);

        // ── Checkout Bar ───────────────────────────────────────────────────────
        HBox checkoutBar = new HBox(12);
        checkoutBar.setAlignment(Pos.CENTER_LEFT);
        checkoutBar.setPadding(new Insets(12));
        checkoutBar.setStyle("-fx-background-color:#fef9e7; -fx-background-radius:8;");

        Label lblCO = new Label("Checkout:");
        lblCO.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        txtCheckoutRoom = new TextField();
        txtCheckoutRoom.setPromptText("Enter Room Number");
        txtCheckoutRoom.setPrefWidth(150);

        Button btnCheckout = new Button("Checkout Room");
        btnCheckout.setStyle("-fx-background-color:#e67e22; -fx-text-fill:white;" +
                             "-fx-font-weight:bold; -fx-cursor:hand;");
        btnCheckout.setOnAction(e -> checkoutRoom());

        lblCheckoutStatus = new Label();
        lblCheckoutStatus.setFont(Font.font("Arial", 12));

        checkoutBar.getChildren().addAll(lblCO, txtCheckoutRoom, btnCheckout, lblCheckoutStatus);

        // ── Active Bookings Table ──────────────────────────────────────────────
        Label tblTitle = new Label("Active Bookings");
        tblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        tableView = buildTable();

        root.getChildren().addAll(
            title, bookForm, lblBookStatus,
            checkoutBar, tblTitle, tableView
        );
        VBox.setVgrow(tableView, Priority.ALWAYS);
        tab.setContent(root);
    }

    // Live bill estimate (billing calculation feature)
    private void updateBillEstimate() {
        try {
            String sel = cmbRoom.getValue();
            int days   = Integer.parseInt(txtDays.getText().trim());
            if (sel != null && days > 0) {
                int roomNo = Integer.parseInt(sel.split(" ")[0]);
                Room r = DataStore.getRoomByNumber(roomNo);
                if (r != null) {
                    double bill = r.getPricePerDay() * days;
                    lblBillEstimate.setText(String.format("Estimated Bill: Rs. %.2f", bill));
                    return;
                }
            }
        } catch (NumberFormatException ignored) {}
        lblBillEstimate.setText("Estimated Bill: Rs. 0.00");
    }

    private void bookRoom() {
        lblBookStatus.setStyle("-fx-text-fill: #e74c3c;");
        try {
            String name    = txtName.getText().trim();
            String contact = txtContact.getText().trim();
            String sel     = cmbRoom.getValue();
            int    days    = Integer.parseInt(txtDays.getText().trim());

            if (name.isEmpty())    { lblBookStatus.setText("Customer name cannot be empty."); return; }
            if (contact.isEmpty()) { lblBookStatus.setText("Contact number cannot be empty."); return; }
            if (sel == null)       { lblBookStatus.setText("Please select a room."); return; }
            if (days <= 0)         { lblBookStatus.setText("Days must be greater than zero."); return; }

            int roomNo = Integer.parseInt(sel.split(" ")[0]);
            String result = DataStore.bookRoom(name, contact, roomNo, days);

            if (result.startsWith("SUCCESS:")) {
                lblBookStatus.setStyle("-fx-text-fill: #27ae60;");
                lblBookStatus.setText(result.substring(8));
                clearBookForm();
                refreshRoomCombo();
                refreshTable();
                roomTabRef.refreshTable();
            } else {
                lblBookStatus.setText(result.substring(6));
            }
        } catch (NumberFormatException ex) {
            lblBookStatus.setText("Please enter a valid number of days.");
        }
    }

    private void checkoutRoom() {
        lblCheckoutStatus.setStyle("-fx-text-fill: #e74c3c;");
        try {
            int roomNo = Integer.parseInt(txtCheckoutRoom.getText().trim());
            String result = DataStore.checkoutRoom(roomNo);

            if (result.startsWith("SUCCESS:")) {
                lblCheckoutStatus.setStyle("-fx-text-fill: #27ae60;");
                lblCheckoutStatus.setText(result.substring(8));
                txtCheckoutRoom.clear();
                refreshRoomCombo();
                refreshTable();
                roomTabRef.refreshTable();
            } else {
                lblCheckoutStatus.setText(result.substring(6));
            }
        } catch (NumberFormatException ex) {
            lblCheckoutStatus.setText("Please enter a valid room number.");
        }
    }

    private void clearBookForm() {
        txtName.clear();
        txtContact.clear();
        cmbRoom.setValue(null);
        txtDays.clear();
        lblBillEstimate.setText("Estimated Bill: Rs. 0.00");
    }

    public void refreshRoomCombo() {
        ArrayList<Room> available = DataStore.getAvailableRooms();
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Room r : available)
            items.add(r.getRoomNumber() + " (" + r.getRoomType()
                      + " - Rs." + r.getPricePerDay() + "/day)");
        cmbRoom.setItems(items);
    }

    public void refreshTable() {
        tableData.clear();
        for (Customer c : DataStore.getAllCustomers())
            tableData.add(new BookingRow(
                c.getCustomerId(), c.getName(), c.getContact(),
                c.getRoomNumber(), c.getDaysStayed(), c.getTotalBill()
            ));
    }

    private TableView<BookingRow> buildTable() {
        TableView<BookingRow> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tv.setPlaceholder(new Label("No active bookings."));

        TableColumn<BookingRow, Integer> colId   = new TableColumn<>("Customer ID");
        TableColumn<BookingRow, String>  colName = new TableColumn<>("Name");
        TableColumn<BookingRow, String>  colCont = new TableColumn<>("Contact Number");
        TableColumn<BookingRow, Integer> colRoom = new TableColumn<>("Room Number");
        TableColumn<BookingRow, Integer> colDays = new TableColumn<>("Day(s)");
        TableColumn<BookingRow, Double>  colBill = new TableColumn<>("Total Bill (Rs.)");

        colId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCont.setCellValueFactory(new PropertyValueFactory<>("contact"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colDays.setCellValueFactory(new PropertyValueFactory<>("daysStayed"));
        colBill.setCellValueFactory(new PropertyValueFactory<>("totalBill"));

        @SuppressWarnings("unchecked")
        TableColumn<BookingRow, ?>[] cols = new TableColumn[]{colId, colName, colCont, colRoom, colDays, colBill};
        tv.getColumns().addAll(cols);
        tableData = FXCollections.observableArrayList();
        tv.setItems(tableData);
        return tv;
    }

    public Tab getTab() { return tab; }

    // ── TableView Row Model ────────────────────────────────────────────────────
    public static class BookingRow {
        private final SimpleIntegerProperty customerId, roomNumber, daysStayed;
        private final SimpleStringProperty  name, contact;
        private final SimpleDoubleProperty  totalBill;

        public BookingRow(int cid, String n, String c, int rn, int d, double b) {
            customerId = new SimpleIntegerProperty(cid);
            name       = new SimpleStringProperty(n);
            contact    = new SimpleStringProperty(c);
            roomNumber = new SimpleIntegerProperty(rn);
            daysStayed = new SimpleIntegerProperty(d);
            totalBill  = new SimpleDoubleProperty(b);
        }

        public int    getCustomerId() { return customerId.get(); }
        public String getName()       { return name.get(); }
        public String getContact()    { return contact.get(); }
        public int    getRoomNumber() { return roomNumber.get(); }
        public int    getDaysStayed() { return daysStayed.get(); }
        public double getTotalBill()  { return totalBill.get(); }

        public IntegerProperty customerIdProperty() { return customerId; }
        public StringProperty  nameProperty()       { return name; }
        public StringProperty  contactProperty()    { return contact; }
        public IntegerProperty roomNumberProperty() { return roomNumber; }
        public IntegerProperty daysStayedProperty() { return daysStayed; }
        public DoubleProperty  totalBillProperty()  { return totalBill; }
    }
}
