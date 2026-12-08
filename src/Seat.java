public class Seat {
    private String seatNumber;
    private String category;
    private double price;
    private boolean reserved;
    private String customerName;

    public Seat(String seatNumber, String category, double price) {
        this.seatNumber = seatNumber;
        this.category = category;
        this.price = price;
        this.reserved = false;
        this.customerName = "";
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isReserved() {
        return reserved;
    }

    public void setReserved(boolean reserved) {
        this.reserved = reserved;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void reserve(String customerName) {
        this.reserved = true;
        this.customerName = customerName;
    }

    public void cancel() {
        this.reserved = false;
        this.customerName = "";
    }

    public String toFileString() {
        return seatNumber + "," + category + "," + price + "," + reserved + "," + customerName;
    }
}
