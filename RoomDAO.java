import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO = Data Access Object. All SQL for the Room table lives here.
 * PreparedStatement is used so values are passed safely as "?" parameters.
 */
public class RoomDAO {

    // ---------- INSERT ----------
    public void insert(Room r) throws SQLException {
        String sql = "INSERT INTO Room (room_number, room_type, capacity) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getRoomType());
            ps.setInt(3, r.getCapacity());
            ps.executeUpdate();
        }
    }

    // ---------- UPDATE ----------
    public void update(Room r) throws SQLException {
        String sql = "UPDATE Room SET room_number = ?, room_type = ?, capacity = ? WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getRoomNumber());
            ps.setString(2, r.getRoomType());
            ps.setInt(3, r.getCapacity());
            ps.setInt(4, r.getRoomId());
            ps.executeUpdate();
        }
    }

    // ---------- DELETE ----------
    public void delete(int roomId) throws SQLException {
        String sql = "DELETE FROM Room WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.executeUpdate();
        }
    }

    // ---------- SELECT ALL ----------
    public List<Room> getAll() throws SQLException {
        return query("SELECT * FROM Room ORDER BY room_number", null);
    }

    // ---------- SEARCH (by room number or room type) ----------
    public List<Room> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM Room WHERE room_number LIKE ? OR room_type LIKE ? ORDER BY room_number";
        return query(sql, "%" + keyword + "%");
    }

    // Helper used by getAll() and search()
    private List<Room> query(String sql, String likeValue) throws SQLException {
        List<Room> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (likeValue != null) {
                ps.setString(1, likeValue);
                ps.setString(2, likeValue);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Room(rs.getInt("room_id"), rs.getString("room_number"),
                                      rs.getString("room_type"), rs.getInt("capacity")));
                }
            }
        }
        return list;
    }

    // ---------- Extra checks used for validation ----------

    /** How many residents currently live in this room? */
    public int countResidents(int roomId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Resident WHERE room_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Is this room number already used by another room? (excludeId = -1 when adding a new room) */
    public boolean roomNumberExists(String roomNumber, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Room WHERE room_number = ? AND room_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
