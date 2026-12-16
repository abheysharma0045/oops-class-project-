# Hostel Room Allocation System
Java Swing + JDBC + SQLite (OOP in C++ and Java assignment)

## Setup
1. Install a JDK (Java 8 or newer).
2. Download `sqlite-jdbc-3.36.0.3.jar` and put it in the `lib/` folder.
3. Run `run.bat` (Windows) or `./run.sh` (Linux/macOS).
   In an IDE (NetBeans/Eclipse/IntelliJ): add the jar to the project libraries and run `MainFrame`.

The database file `hostel.db` is created automatically on first run, so data stays after closing the app.

## Structure
| File | Purpose |
|------|---------|
| DBConnection.java | JDBC connection + CREATE TABLE |
| Room.java, Resident.java | Model classes (encapsulation) |
| RoomDAO.java, ResidentDAO.java | SQL queries with PreparedStatement (CRUD + search) |
| MainFrame.java | Swing GUI (JFrame, JTabbedPane, JTable, JComboBox, listeners) |
| database/schema.sql | SQL for tables and sample data |

## Validation rules
- No empty fields; capacity is a number from 1 to 10
- Phone number is exactly 10 digits
- Room number must be unique
- A room cannot exceed its capacity
- A room with residents cannot be deleted
