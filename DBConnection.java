import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the JDBC connection to the SQLite database file (hostel.db).
 * The file is created automatically the first time the program runs.
 */
public class DBConnection {

    private static final String URL = "jdbc:sqlite:hostel.db";

    /** Opens a new connection. Every DAO method calls this. */
    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        // SQLite does not enforce foreign keys unless we switch it on
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return con;
    }

    /** Creates the two tables if they do not exist yet. */
    public static void createTables() throws SQLException {
        String roomTable =
              "CREATE TABLE IF NOT EXISTS Room ("
            + " room_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " room_number TEXT NOT NULL UNIQUE,"
            + " room_type TEXT NOT NULL,"
            + " capacity INTEGER NOT NULL)";

        String residentTable =
              "CREATE TABLE IF NOT EXISTS Resident ("
            + " resident_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " name TEXT NOT NULL,"
            + " phone TEXT NOT NULL,"
            + " course TEXT NOT NULL,"
            + " room_id INTEGER NOT NULL,"
            + " FOREIGN KEY (room_id) REFERENCES Room(room_id))";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(roomTable);
            st.execute(residentTable);
        }
    }
}
