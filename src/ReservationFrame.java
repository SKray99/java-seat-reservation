import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class ReservationFrame extends JFrame implements ActionListener {
    private Seat[][] seats;
    private JButton[][] seatButtons;

    private JTextField seatField;
    private JTextField nameField;
    private JTextField searchField;

    private JButton reserveButton;
    private JButton cancelButton;
    private JButton searchButton;

    private JTextArea summaryArea;

    private final String FILE_NAME = "data/reservations.txt";

    public ReservationFrame() {
        setTitle("Theater Seat Reservation System");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        seats = new Seat[5][6];
        seatButtons = new JButton[5][6];

        initializeSeats();
        setupGUI();
        loadReservations();
        updateDisplay();
    }

    private void initializeSeats() {
        char[] letters = {'A', 'B', 'C', 'D', 'E', 'F'};

        for (int row = 0; row < 5; row++) {
            String category;
            double price;

            if (row == 0 || row == 1) {
                category = "Premium";
                price = 25.00;
            } else if (row == 2 || row == 3) {
                category = "Standard";
                price = 18.00;
            } else {
                category = "Economy";
                price = 12.00;
            }

            for (int col = 0; col < 6; col++) {
                String seatNum = (row + 1) + "" + letters[col];
                seats[row][col] = new Seat(seatNum, category, price);
            }
        }
    }

    private void setupGUI() {

        JLabel screenLabel = new JLabel("SCREEN", SwingConstants.CENTER);
        screenLabel.setOpaque(true);
        screenLabel.setBackground(Color.DARK_GRAY);
        screenLabel.setForeground(Color.WHITE);
        screenLabel.setPreferredSize(new Dimension(900, 35));
        add(screenLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(5, 6, 6, 6));
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                JButton btn = new JButton();
                btn.setOpaque(true);
                btn.addActionListener(this);
                seatButtons[row][col] = btn;
                gridPanel.add(btn);
            }
        }
        add(gridPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel(new GridLayout(3, 1, 8, 8));
        sidePanel.setPreferredSize(new Dimension(280, 500));

        JPanel bookingPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        bookingPanel.setBorder(BorderFactory.createTitledBorder("Reserve / Cancel"));

        bookingPanel.add(new JLabel("Seat Number:"));
        seatField = new JTextField();
        bookingPanel.add(seatField);

        bookingPanel.add(new JLabel("Customer Name:"));
        nameField = new JTextField();
        bookingPanel.add(nameField);

        reserveButton = new JButton("Reserve");
        reserveButton.addActionListener(this);
        bookingPanel.add(reserveButton);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(this);
        bookingPanel.add(cancelButton);

        sidePanel.add(bookingPanel);

        JPanel searchPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Reservation"));

        searchPanel.add(new JLabel("Seat or Name:"));
        searchField = new JTextField();
        searchPanel.add(searchField);

        searchPanel.add(new JLabel(""));
        searchButton = new JButton("Search");
        searchButton.addActionListener(this);
        searchPanel.add(searchButton);

        sidePanel.add(searchPanel);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Reservation Summary"));

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryPanel.add(summaryArea, BorderLayout.CENTER);

        sidePanel.add(summaryPanel);
        add(sidePanel, BorderLayout.EAST);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == reserveButton) {
            reserveSeat();
            return;
        }
        if (e.getSource() == cancelButton) {
            cancelReservation();
            return;
        }
        if (e.getSource() == searchButton) {
            searchReservation();
            return;
        }

        // Check if one of the 30 seat buttons was clicked
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                if (e.getSource() == seatButtons[row][col]) {
                    seatField.setText(seats[row][col].getSeatNumber());
                    if (seats[row][col].isReserved()) {
                        nameField.setText(seats[row][col].getCustomerName());
                    } else {
                        nameField.setText("");
                    }
                    return;
                }
            }
        }
    }

    private Seat findSeat(String seatNumber) {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                if (seats[row][col].getSeatNumber().equalsIgnoreCase(seatNumber)) {
                    return seats[row][col];
                }
            }
        }
        return null;
    }

    private void reserveSeat() {
        String seatNum = seatField.getText().trim().toUpperCase();
        String customerName = nameField.getText().trim();

        Seat seat = findSeat(seatNum);
        if (seat == null) {
            JOptionPane.showMessageDialog(this, "Seat does not exist. Enter a seat from 1A to 5F.");
            return;
        }

        if (seat.isReserved()) {
            JOptionPane.showMessageDialog(this, "Seat " + seatNum + " is already reserved.");
            return;
        }

        if (customerName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name cannot be empty.");
            return;
        }

        if (customerName.contains(",")) {
            JOptionPane.showMessageDialog(this, "Customer name cannot contain commas.");
            return;
        }

        seat.reserve(customerName);
        updateDisplay();
        saveReservations();

        JOptionPane.showMessageDialog(this,
                "Seat " + seat.getSeatNumber() + " reserved!\n" +
                        "Category: " + seat.getCategory() + "\n" +
                        "Price: $" + String.format("%.2f", seat.getPrice()));

        nameField.setText("");
    }

    private void cancelReservation() {
        String seatNum = seatField.getText().trim().toUpperCase();

        Seat seat = findSeat(seatNum);
        if (seat == null) {
            JOptionPane.showMessageDialog(this, "Seat does not exist. Enter a seat from 1A to 5F.");
            return;
        }

        if (!seat.isReserved()) {
            JOptionPane.showMessageDialog(this, "Seat " + seatNum + " is not reserved.");
            return;
        }

        seat.cancel();
        updateDisplay();
        saveReservations();

        JOptionPane.showMessageDialog(this, "Reservation for seat " + seatNum + " canceled.");
        nameField.setText("");
    }

    private void searchReservation() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a seat number or customer name.");
            return;
        }

        String results = "";
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                Seat s = seats[row][col];
                boolean matchSeat = s.getSeatNumber().equalsIgnoreCase(query);
                boolean matchName = s.isReserved() && s.getCustomerName().equalsIgnoreCase(query);

                if (matchSeat || matchName) {
                    String status = s.isReserved() ? "Reserved" : "Available";
                    String cust = s.isReserved() ? s.getCustomerName() : "None";
                    results += "Seat: " + s.getSeatNumber()
                            + " | Customer: " + cust
                            + " | Category: " + s.getCategory()
                            + " | Price: $" + String.format("%.2f", s.getPrice())
                            + " | Status: " + status + "\n";
                }
            }
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matching reservation found.");
        } else {
            JOptionPane.showMessageDialog(this, results);
        }
    }

    private void updateDisplay() {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                Seat s = seats[row][col];
                JButton btn = seatButtons[row][col];

                if (s.isReserved()) {
                    btn.setBackground(Color.RED);
                    btn.setText(s.getSeatNumber() + " - Reserved");
                } else {
                    btn.setBackground(Color.GREEN);
                    btn.setText(s.getSeatNumber() + " - $" + (int) s.getPrice());
                }
            }
        }
        updateSummary();
    }

    private void updateSummary() {
        int totalSeats = 30;
        int reservedCount = 0;
        double totalRevenue = 0.0;
        int premiumCount = 0;
        int standardCount = 0;
        int economyCount = 0;

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                Seat s = seats[row][col];
                if (s.isReserved()) {
                    reservedCount++;
                    totalRevenue += s.getPrice();

                    if (s.getCategory().equals("Premium")) {
                        premiumCount++;
                    } else if (s.getCategory().equals("Standard")) {
                        standardCount++;
                    } else if (s.getCategory().equals("Economy")) {
                        economyCount++;
                    }
                }
            }
        }

        int availableCount = totalSeats - reservedCount;

        summaryArea.setText(
                "Total Seats: " + totalSeats + "\n" +
                        "Reserved Seats: " + reservedCount + "\n" +
                        "Available Seats: " + availableCount + "\n" +
                        "Total Revenue: $" + String.format("%.2f", totalRevenue) + "\n" +
                        "Premium Reservations: " + premiumCount + "\n" +
                        "Standard Reservations: " + standardCount + "\n" +
                        "Economy Reservations: " + economyCount
        );
    }

    private void saveReservations() {
        try {
            File file = new File(FILE_NAME);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }

            FileWriter writer = new FileWriter(file);
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 6; col++) {
                    Seat s = seats[row][col];
                    if (s.isReserved()) {
                        writer.write(s.toFileString() + "\n");
                    }
                }
            }
            writer.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving reservations: " + e.getMessage());
        }
    }

    private void loadReservations() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try {
            Scanner fileScanner = new Scanner(file);
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 5) {
                    JOptionPane.showMessageDialog(this, "Skipping malformed record: " + line);
                    continue;
                }

                try {
                    String seatNum = parts[0].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    boolean reserved = Boolean.parseBoolean(parts[3].trim());
                    String customer = parts[4].trim();

                    Seat s = findSeat(seatNum);
                    if (s != null && reserved && !customer.isEmpty() && price >= 0) {
                        s.reserve(customer);
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid number in record: " + line);
                }
            }
            fileScanner.close();
        } catch (FileNotFoundException e) {
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage());
        }
    }
}
