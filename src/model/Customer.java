package model;

public class Customer {
    private int    customerId;
    private String name;
    private String contact;
    private int    roomNumber;
    private int    daysStayed;
    private double totalBill;

    public Customer(int customerId, String name, String contact,
                    int roomNumber, int daysStayed, double pricePerDay) {
        this.customerId = customerId;
        this.name       = name;
        this.contact    = contact;
        this.roomNumber = roomNumber;
        this.daysStayed = daysStayed;
        this.totalBill  = daysStayed * pricePerDay;
    }

    
    public int    getCustomerId() { return customerId; }
    public String getName()       { return name; }
    public String getContact()    { return contact; }
    public int    getRoomNumber() { return roomNumber; }
    public int    getDaysStayed() { return daysStayed; }
    public double getTotalBill()  { return totalBill; }
}
