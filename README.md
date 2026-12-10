# Theater Seat Reservation System

A Java application for managing seat reservations in a 30-seat theater. Users can view which seats are open or taken along with their prices, reserve seats, cancel reservations, search by seat number or customer name, check occupancy and revenue summary, and save reservations to a text file so they stay saved when the program restarts.

## Video Demonstration
*  [Java Theater Seat Reservation System](https://youtu.be/NTyQqPxXMKs)

## Project Structure

```text
java-seat-reservation/
├── README.md
├── src/
│   ├── Seat.java
│   ├── ReservationFrame.java
│   └── Main.java
├── data/
│   └── reservations.txt
└── docs/
    ├── design.md
    ├── pseudocode.md
    └── test-plan.md
```

## How to Run the Program

1. Open the project.
2. Run Main from the project root directory.
   
## Seat Pricing

* **Rows 1–2 (1A–2F):** Premium — $25.00
* **Rows 3–4 (3A–4F):** Standard — $18.00
* **Row 5 (5A–5F):** Economy — $12.00

## Reservation File Format

Reservations are stored in data/reservations.txt as comma-separated values, with one reserved seat per line as shown below:

```text
1A,Premium,25.0,true,Timmy
3C,Standard,18.0,true,Johnny
```

* If data/reservations.txt does not exist on the first run, the program skips loading and starts with all 30 seats available.
* If a line in the file is invalid, the program displays a warning popup and skips that line without crashing.

## Known Limitations

* Customer names cannot include commas because commas are used to separate fields in data/reservations.txt.
* Searching by customer name requires typing the full name rather than a partial name.

## References

* Course Lecture Notes & Examples — Graphical User Interface (https://d-khan.github.io/cisc-courses/java/lectures/gui/)
* Course Lecture Notes & Examples — Foundations of Concurrency (https://d-khan.github.io/cisc-courses/java/lectures/foundation-of-concurrency/)
* Bro Code — Java Full Course for free (https://www.youtube.com/watch?v=xTtL8E4LzTQ)
* W3Schools — Java Tutorial (https://www.w3schools.com/java/)
  
