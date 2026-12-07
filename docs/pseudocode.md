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
