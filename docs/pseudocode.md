# Theater Seat Reservation System Pseudocode

## 1. Initializing All 30 Seats & Assigning Categories and Prices
```text
PROCEDURE initializeSeats:
    DEFINE columnLetters = ['A', 'B', 'C', 'D', 'E', 'F']

    FOR row FROM 0 TO 4:
        IF row is 0 OR row is 1 THEN
            SET category = "Premium"
            SET price = 25.00
        ELSE IF row is 2 OR row is 3 THEN
            SET category = "Standard"
            SET price = 18.00
        ELSE
            SET category = "Economy"
            SET price = 12.00
        END IF

        FOR col FROM 0 TO 5:
            SET seatNumber = COMBINE (row + 1) AND columnLetters[col]
            CREATE a new Seat with seatNumber, category, price, reserved = false, customerName = ""
            STORE the Seat in seats[row][col]
        END FOR
    END FOR
END PROCEDURE
```
## 2. Loading Reservations from a File
```text
PROCEDURE loadReservations:
    CHECK if "data/reservations.txt" exists
    IF the file does NOT exist THEN
        EXIT procedure (start with all 30 seats available)
    END IF

    TRY
        OPEN "data/reservations.txt" for reading
        WHILE there is another line in the file:
            READ line and remove leading/trailing spaces
            IF line is empty THEN
                SKIP to next line
            END IF

            SPLIT line at each comma INTO parts
            IF number of parts is NOT 5 THEN
                DISPLAY warning "Skipping malformed record"
                SKIP to next line
            END IF

            TRY
                SET seatNum = trim(parts[0])
                CONVERT trim(parts[2]) to decimal number price
                CONVERT trim(parts[3]) to boolean reserved
                SET customer = trim(parts[4])

                FIND seat matching seatNum in seats grid
                IF seat exists AND reserved is true AND customer is not empty AND price >= 0 THEN
                    CALL reserve(customer) on seat
                END IF
            CATCH invalid number error
                DISPLAY warning "Invalid number in record"
            END TRY
        END WHILE
        CLOSE file
    CATCH file not found error
        DO NOTHING (keep all seats available)
    CATCH general file reading error
        DISPLAY error popup with message
    END TRY
END PROCEDURE
```
## 3. Displaying or Refreshing the GUI
```text
PROCEDURE updateDisplay:
    FOR row FROM 0 TO 4:
        FOR col FROM 0 TO 5:
            GET seat from seats[row][col]
            GET button from seatButtons[row][col]

            IF seat is reserved THEN
                SET button background color to Red
                SET button label to seatNumber + " - Reserved"
            ELSE
                SET button background color to Green
                SET button label to seatNumber + " - $" + whole dollar amount of price
            END IF
        END FOR
    END FOR

    CALL updateSummary
END PROCEDURE
```
## 4. Reserving a Seat
```text
PROCEDURE reserveSeat:
    READ seatNum from Seat Number input (trimmed and uppercase)
    READ customerName from Customer Name input (trimmed)

    SEARCH seats grid for seatNum
    IF seat is not found THEN
        DISPLAY message "Seat does not exist. Enter a seat from 1A to 5F."
        EXIT procedure
    END IF

    IF seat is already reserved THEN
        DISPLAY message "Seat " + seatNum + " is already reserved."
        EXIT procedure
    END IF

    IF customerName is empty THEN
        DISPLAY message "Customer name cannot be empty."
        EXIT procedure
    END IF

    IF customerName contains a comma THEN
        DISPLAY message "Customer name cannot contain commas."
        EXIT procedure
    END IF

    MARK seat as reserved with customerName
    CALL updateDisplay
    CALL saveReservations
    DISPLAY popup showing seatNumber, category, and price
    CLEAR Customer Name input
END PROCEDURE
```
## 5. Canceling a Reservation
```text
PROCEDURE cancelReservation:
    READ seatNum from Seat Number input (trimmed and uppercase)

    SEARCH seats grid for seatNum
    IF seat is not found THEN
        DISPLAY message "Seat does not exist. Enter a seat from 1A to 5F."
        EXIT procedure
    END IF

    IF seat is NOT reserved THEN
        DISPLAY message "Seat " + seatNum + " is not reserved."
        EXIT procedure
    END IF

    CALL cancel on seat (clears customerName and sets reserved to false)
    CALL updateDisplay
    CALL saveReservations
    DISPLAY popup "Reservation for seat " + seatNum + " canceled."
    CLEAR Customer Name input
END PROCEDURE
```
## 6. Searching for a Reservation
```text
PROCEDURE searchReservation:
    READ query from Search input (trimmed)
    IF query is empty THEN
        DISPLAY message "Enter a seat number or customer name."
        EXIT procedure
    END IF

    SET results = empty text
    FOR row FROM 0 TO 4:
        FOR col FROM 0 TO 5:
            GET seat from seats[row][col]
            CHECK if seatNumber matches query (ignoring case)
            CHECK if seat is reserved AND customerName matches query (ignoring case)

            IF either check matches THEN
                APPEND seatNumber, customerName, category, price, and status TO results
            END IF
        END FOR
    END FOR

    IF results is empty THEN
        DISPLAY message "No matching reservation found."
    ELSE
        DISPLAY results in popup
    END IF
END PROCEDURE
```
## 7. Calculating the Summary
```text
PROCEDURE updateSummary:
    SET totalSeats = 30
    SET reservedCount = 0
    SET totalRevenue = 0.0
    SET premiumCount = 0
    SET standardCount = 0
    SET economyCount = 0

    FOR row FROM 0 TO 4:
        FOR col FROM 0 TO 5:
            GET seat from seats[row][col]
            IF seat is reserved THEN
                INCREMENT reservedCount by 1
                ADD seat price TO totalRevenue

                IF seat category is "Premium" THEN
                    INCREMENT premiumCount by 1
                ELSE IF seat category is "Standard" THEN
                    INCREMENT standardCount by 1
                ELSE IF seat category is "Economy" THEN
                    INCREMENT economyCount by 1
                END IF
            END IF
        END FOR
    END FOR

    SET availableCount = totalSeats - reservedCount
    UPDATE summary text area with totalSeats, reservedCount, availableCount,
        totalRevenue, premiumCount, standardCount, and economyCount
END PROCEDURE
```
## 8. Saving Reservations & Handling File Errors
```text
PROCEDURE saveReservations:
    TRY
        CHECK if parent folder "data" exists; if not, create it
        OPEN "data/reservations.txt" for writing (overwrite existing file)

        FOR row FROM 0 TO 4:
            FOR col FROM 0 TO 5:
                GET seat from seats[row][col]
                IF seat is reserved THEN
                    WRITE seatNumber, category, price, reserved, customerName separated by commas to file
                END IF
            END FOR
        END FOR

        CLOSE file
    CATCH file writing error
        DISPLAY error popup "Error saving reservations" with error details
    END TRY
END PROCEDURE
```
