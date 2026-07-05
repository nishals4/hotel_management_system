# Hotel Management System
### JavaFX Desktop Application — Built with Maven + Scene Builder

---

## Project Structure

```
hotel-management-system/
│
├── pom.xml                          ← Maven build file (NEW)
│
└── src/
    └── main/
        ├── java/
        │   ├── HotelApp.java        ← Entry point
        │   ├── data/
        │   │   └── DataStore.java   ← File-based persistent storage
        │   ├── model/
        │   │   ├── Room.java
        │   │   └── Customer.java
        │   └── ui/
        │       ├── LoginPage.java         ← Loads LoginView.fxml  (UPDATED)
        │       ├── LoginController.java   ← FXML controller        (NEW)
        │       ├── DashboardTab.java      ← Loads DashboardView.fxml (UPDATED)
        │       ├── DashboardController.java ← FXML controller      (NEW)
        │       ├── MainApp.java
        │       ├── RoomTab.java
        │       ├── BookingTab.java
        │       └── ReportsTab.java
        │
        └── resources/
            └── ui/
                ├── LoginView.fxml         ← Scene Builder layout   (NEW)
                └── DashboardView.fxml     ← Scene Builder layout   (NEW)
```

---

## How to Set Up the Folder Structure

1. Create the folder structure above.
2. Place `pom.xml` at the **root** of the project.
3. Place all `.java` files under `src/main/java/` in their respective packages.
4. Place `.fxml` files under `src/main/resources/ui/`.

---

## How to Run

### Option 1 — Maven (recommended, earns Maven marks)
```bash
# From the project root (where pom.xml is):
mvn javafx:run
```

### Option 2 — Compile and run manually
```bash
mvn clean package
java -jar target/HotelManagementSystem.jar
```

### Option 3 — IntelliJ IDEA / Eclipse
- Open the project root as a Maven project.
- IDE will auto-import dependencies.
- Run `HotelApp.java` directly.

---

## Scene Builder Usage

Two screens are built using **Scene Builder** (FXML):

| Screen | FXML File | Controller |
|---|---|---|
| Login Page | `LoginView.fxml` | `LoginController.java` |
| Dashboard Tab | `DashboardView.fxml` | `DashboardController.java` |

### Opening in Scene Builder
1. Download Scene Builder from https://gluonhq.com/products/scene-builder/
2. File → Open → select `LoginView.fxml` or `DashboardView.fxml`
3. Edit visually, save — changes reflect automatically when you run.

---

## Features Checklist (Rubrics)

| Feature | Status |
|---|---|
| Tab-based navigation | ✅ TabPane with 4 tabs |
| Modular structure | ✅ `ui`, `model`, `data` packages |
| Add & view rooms | ✅ RoomTab with search/filter |
| Book & checkout rooms | ✅ BookingTab |
| **Permanent file storage** | ✅ `hotel_data.txt` via DataStore |
| **Screen design / layouts** | ✅ GridPane, HBox, VBox, Cards |
| **Maven build tool** | ✅ `pom.xml` — run with `mvn javafx:run` |
| **Billing management** | ✅ Live estimate + total revenue |
| **Scene Builder + FXML** | ✅ LoginView.fxml + DashboardView.fxml |

---

## Login Credentials
- **Username:** `admin`
- **Password:** `hotel123`
