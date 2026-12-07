# Theater Seat Reservation System

## 1. Purpose of the Application
This program manages seat reservations for a 30-seat theater in a 5x6 matrix. The user is able to see which seats are available and reserved, along with pricing for each seat. The program allows each seat to be reserved and/or canceled, displays the customer's name (when selected), and displays pricing for each seat. Users can search seats by seat number or customer's name, and view live occupancy and revenue. The program saves reservations to a text file so they reload when the program restarts.

## 2. Information Stored for Each Seat
Every seat from 1A to 5F is represented by a `Seat` object that keeps track of five pieces of information:
* **`seatNumber` (String):** The label for the seat, like 1A, 2C, or 5F.
* **`category` (String):** The type of seat based on which row it is in:
  * Rows 1–2: Premium
  * Rows 3–4: Standard
  * Row 5: Economy
* **`price` (double):** How much the seat costs ($25.00 for Premium, $18.00 for Standard, and $12.00 for Economy).
* **`reserved` (boolean):** true if someone has already booked it, or false if it is still open.
* **`customerName` (String):** The name of the person who reserved the seat (or just an empty string "" if it is available).

## 3. Classes Used
* **`Seat` (`src/Seat.java`):** A simple data class for one seat. It has private variables for the five seat details, a constructor, getters and setters, a `reserve()` method, a `cancel()` method, and a `toFileString()` helper to format the seat data for saving.
* **`ReservationFrame` (`src/ReservationFrame.java`):** This is the main GUI window, and it uses inheritance by extending `JFrame` and implementing `ActionListener`. It holds the 2D array of seats, builds the buttons and text fields, handles user clicks, updates the summary text area, and loads/saves the reservation file.
* **`Main` (`src/Main.java`):** Just holds the main method to create a ReservationFrame object and show the window.

## 4. How Seats Will Be Stored
I'm using a 2D array (`Seat[][] seats = new Seat[5][6]`) to store all 30 Seat objects, along with a matching 2D array of buttons (`JButton[][] seatButtons = new JButton[5][6]`) for the screen.
* Since the theater has 5 rows and 6 columns, a 5x6 array matches the layout of the room.
* Row 0 to 4 maps to Rows 1 to 5, and column 0 to 5 maps to Letters A to F. Using nested `for` loops makes it easy to loop through every seat when updating colors, counting totals, or saving to a file.

## 5. GUI Components & Sketch
The main window uses a `BorderLayout` split into three main sections:
* **Top (`BorderLayout.NORTH`):** A `JLabel` that says `SCREEN` so the user knows which way the seats face.
* **Center (`BorderLayout.CENTER`):** A `JPanel` using `GridLayout(5, 6)` with 30 `JButton` objects (1A through 5F).
  * Open seats are colored **Green** and show the seat number and price.
  * Taken seats are colored **Red** and show the seat number and Reserved.
  * Clicking any seat button automatically types that seat number into the Seat Number box on the right so the user does not have to type it manually.
* **Right Side (`BorderLayout.EAST`):** A side panel divided into three boxes:
  1. **Reserve / Cancel:** Two `JTextField` inputs (Seat Number and Customer Name) and two buttons (Reserve and Cancel).
  2. **Search Reservation:** One `JTextField` to type a seat number or customer name and a Search button.
  3. **Reservation Summary:** A read-only `JTextArea` that updates automatically with total seats, reserved seats, available seats, total revenue, and how many seats are booked in each category.

```text
[                SCREEN                ]
----------------------------------------
[ 5x6 Grid of Seat Buttons (1A - 5F) ] | [ Seat # / Name + Reserve / Cancel ]
                                       | [ Search Box + Search Button       ]
                                       | [ Reservation Summary TextArea     ]
```

## 6. Reservation and Cancellation Workflow
* **Reserving a Seat:**
  1. The user clicks an open green seat button (or types a seat number like 2C) and types a customer's name into the name box, then clicks **Reserve**.
  2. The program checks that the seat actually exists (1A–5F), checks that it isn't already reserved, and makes sure the customer name isn't blank (or containing a comma, since commas separate values in the save file).
  3. If everything is valid, it calls `seat.reserve(customerName)`, turns the button red, updates the summary panel, saves the file, and pops up a `JOptionPane` message showing the seat's category and price.
* **Canceling a Reservation:**
  1. The user clicks a red reserved seat (or types its seat number) and clicks **Cancel**.
  2. The program checks that the seat exists and is currently reserved.
  3. It calls `seat.cancel()` to clear the customer's name and set reserved back to false, turns the button back to green with its price, updates the summary, saves the file, and shows a confirmation popup.

## 7. How Searching Will Work
* The user types either a seat number (like 1A) or a customer's name (like Alex) into the search box and clicks **Search**.
* The program loops through the 2D array of seats and checks if the input matches any seat number or any reserved customer's name (ignoring uppercase/lowercase differences).
* If it finds a match, a `JOptionPane` popup displays the seat number, customer name, category, price, and whether it is reserved or available. If nothing matches, it pops up a message saying no matching reservation was found.

## 8. How Reservations Will Be Stored in a File
Reservations are saved in a plain text file at `data/reservations.txt` using comma-separated values. Each reserved seat gets its own line in this format:
```text
seatNumber,category,price,reserved,customerName
```
For example:
```text
1A, Premium,25.0,true,Alex
3C, Standard,18.0,true,Jordan
```
Whenever the program starts, it reads `data/reservations.txt` to restore any saved seats. Every time a seat is reserved or canceled, the program rewrites the file so it stays updated.

## 9. Where Exception Handling Will Be Needed
* **Missing file on first run (`FileNotFoundException` / checking `file.exists()`):** The first time the program runs, `data/reservations.txt` will not exist yet. Instead of crashing, the program just skips loading and starts with all 30 seats available.
* **Reading or writing errors (`IOException`):** Saving with `FileWriter` and reading with `Scanner` are wrapped in `try-catch` blocks so any file error shows a `JOptionPane` message instead of crashing the app.
* **Bad numbers or broken lines in the file (`NumberFormatException` & malformed records):** When reading lines from `reservations.txt`, the program checks that each line splits into 5 parts and uses a `try-catch` around `Double.parseDouble()` for the price. If a line is corrupted, it shows a warning message and skips that line so the rest of the file can still load.

## 10. Major Methods Required
* **In `Seat`:**
  * `reserve(String customerName)`: sets reserved to true and saves the customer's name.
  * `cancel()`: sets reserved to false and clears the customer's name.
  * `toFileString()`: returns the seat's fields joined by commas for saving to `reservations.txt`.
* **In `ReservationFrame`:**
  * `initializeSeats()`: creates all 30 Seat objects and assigns Premium, Standard, or Economy categories and prices.
  * `setupGUI()`: builds the `JFrame` layout, the 5x6 grid of buttons, the text fields, and the summary box.
  * `actionPerformed(ActionEvent e)`: handles clicks on the Reserve, Cancel, Search, and 30 seat buttons.
  * `findSeat(String seatNumber)`: searches the 2D array for a matching seat ID and returns that Seat object.
  * `reserveSeat()` / `cancelReservation()` / `searchReservation()`: runs the main logic and validation for each feature.
  * `updateDisplay()` & `updateSummary()`: refreshes button colors/text and recalculates seat counts and revenue.
  * `saveReservations()` & `loadReservations()`: writes and reads `data/reservations.txt` with `try-catch` error handling.
