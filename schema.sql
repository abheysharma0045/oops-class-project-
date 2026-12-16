-- Hostel Room Allocation : database schema (SQLite)
-- The application runs these same statements automatically (see DBConnection.java)

PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS Room (
    room_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    room_number TEXT    NOT NULL UNIQUE,
    room_type   TEXT    NOT NULL,          -- Single / Double / Triple
    capacity    INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS Resident (
    resident_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    phone       TEXT    NOT NULL,
    course      TEXT    NOT NULL,
    room_id     INTEGER NOT NULL,
    FOREIGN KEY (room_id) REFERENCES Room(room_id)
);

-- Sample data (optional)
INSERT INTO Room (room_number, room_type, capacity) VALUES ('101', 'Double', 2);
INSERT INTO Room (room_number, room_type, capacity) VALUES ('102', 'Triple', 3);
INSERT INTO Resident (name, phone, course, room_id) VALUES ('Amit Sharma', '9876543210', 'B.Tech', 1);
