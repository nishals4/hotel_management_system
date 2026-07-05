package data;

import model.Customer;
import model.Room;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;

public class DataStore {
    private static ArrayList<Room> rooms = new ArrayList<>();
    private static ArrayList<Customer> customers = new ArrayList<>();
    private static HashMap<Integer, Integer> roomToCustomer = new HashMap<>();
    private static int customerIdCounter = 1;
    private static double totalRevenueEarned = 0.0;
    
    private static final String FILE_NAME = "hotel_data.txt";

    // Static block to load data when the app starts
    static {
        loadDataFromFile();
    }

    public static boolean addRoom(Room room) {
        for (Room r : rooms)
            if (r.getRoomNumber() == room.getRoomNumber()) return false;
        rooms.add(room);
        saveDataToFile();  // Save after change
        return true;
    }

    public static String bookRoom(String name, String contact, int roomNumber, int days) {
        Room room = getRoomByNumber(roomNumber);
        if (room == null) return "ERROR:Room " + roomNumber + " does not exist.";
        if (!room.isAvailable()) return "ERROR:Room " + roomNumber + " is already occupied.";

        int id = customerIdCounter++;
        Customer c = new Customer(id, name, contact, roomNumber, days, room.getPricePerDay());
        customers.add(c);
        roomToCustomer.put(roomNumber, id);
        room.setAvailable(false);
        totalRevenueEarned += c.getTotalBill();
        
        saveDataToFile(); // Save after change
        return "SUCCESS:Room " + roomNumber + " booked for " + name;
    }

    public static String checkoutRoom(int roomNumber) {
        Room room = getRoomByNumber(roomNumber);
        if (room == null || room.isAvailable()) return "ERROR: Invalid checkout.";

        Integer custId = roomToCustomer.get(roomNumber);
        customers.removeIf(c -> c.getCustomerId() == custId);
        roomToCustomer.remove(roomNumber);
        room.setAvailable(true);
        
        saveDataToFile(); // Save after change
        return "SUCCESS:Room " + roomNumber + " checked out.";
    }

    // --- PERMANENT STORAGE LOGIC ---
    private static void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println(totalRevenueEarned);
            writer.println(customerIdCounter);
            writer.println("ROOMS_START");
            for (Room r : rooms) {
                writer.println(r.getRoomNumber() + "," + r.getRoomType() + "," + r.getPricePerDay() + "," + r.isAvailable());
            }
            writer.println("CUSTOMERS_START");
            for (Customer c : customers) {
                writer.println(c.getCustomerId() + "," + c.getName() + "," + c.getContact() + "," + c.getRoomNumber() + "," + c.getDaysStayed() + "," + (c.getTotalBill()/c.getDaysStayed()));
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadDataFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            totalRevenueEarned = Double.parseDouble(reader.readLine());
            customerIdCounter = Integer.parseInt(reader.readLine());
            String line;
            String mode = "";
            while ((line = reader.readLine()) != null) {
                if (line.equals("ROOMS_START")) { mode = "ROOMS"; continue; }
                if (line.equals("CUSTOMERS_START")) { mode = "CUSTOMERS"; continue; }
                
                String[] parts = line.split(",");
                if (mode.equals("ROOMS")) {
                    Room r = new Room(Integer.parseInt(parts[0]), parts[1], Double.parseDouble(parts[2]));
                    r.setAvailable(Boolean.parseBoolean(parts[3]));
                    rooms.add(r);
                } else if (mode.equals("CUSTOMERS")) {
                    Customer c = new Customer(Integer.parseInt(parts[0]), parts[1], parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Double.parseDouble(parts[5]));
                    customers.add(c);
                    roomToCustomer.put(c.getRoomNumber(), c.getCustomerId());
                }
            }
        } catch (Exception e) {
            System.err.println("No existing data found or error loading.");
        }
    }


    public static ArrayList<Room> getAllRooms() { return new ArrayList<>(rooms); }
    public static ArrayList<Room> getAvailableRooms() {
        ArrayList<Room> avail = new ArrayList<>();
        for (Room r : rooms) if (r.isAvailable()) avail.add(r);
        return avail;
    }
    public static Room getRoomByNumber(int num) {
        for (Room r : rooms) if (r.getRoomNumber() == num) return r;
        return null;
    }
    public static ArrayList<Customer> getAllCustomers() { return new ArrayList<>(customers); }
    public static int totalRooms() { return rooms.size(); }
    public static int bookedRooms() { return (int) rooms.stream().filter(r -> !r.isAvailable()).count(); }
    public static int availableRooms() { return totalRooms() - bookedRooms(); }
    public static double totalRevenue() { return totalRevenueEarned; }
}