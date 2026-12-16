import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the Resident table. */
public class ResidentDAO {

    // ---------- INSERT ----------
    public void insert(Resident r) throws SQLException {
        String sql = "INSERT INTO Resident (name, phone, course, room_id) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getPhone());
            ps.setString(3, r.getCourse());
            ps.setInt(4, r.getRoomId());
            ps.executeUpdate();
        }
    }

    // ---------- UPDATE ----------
    public void update(Resident r) throws SQLException {
        String sql = "UPDATE Resident SET name = ?, phone = ?, course = ?, room_id = ? WHERE resident_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getName());
            ps.setString(2, r.getPhone());
            ps.setString(3, r.getCourse());
            ps.setInt(4, r.getRoomId());
            ps.setInt(5, r.getResidentId());
            ps.executeUpdate();
        }
    }

    // ---------- DELETE ----------
    public void delete(int residentId) throws SQLException {
        String sql = "DELETE FROM Resident WHERE resident_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, residentId);
            ps.executeUpdate();
        }
    }

    // ---------- SELECT ALL (JOIN with Room to get the room number) ----------
    public List<Resident> getAll() throws SQLException {
        String sql = "SELECT r.resident_id, r.name, r.phone, r.course, r.room_id, m.room_number "
                   + "FROM Resident r JOIN Room m ON r.room_id = m.room_id ORDER BY r.name";
        return query(sql, null);
    }

    // ---------- SEARCH (by name, course or room number) ----------
    public List<Resident> search(String keyword) throws SQLException {
        String sql = "SELECT r.resident_id, r.name, r.phone, r.course, r.room_id, m.room_number "
                   + "FROM Resident r JOIN Room m ON r.room_id = m.room_id "
                   + "WHERE r.name LIKE ? OR r.course LIKE ? OR m.room_number LIKE ? ORDER BY r.name";
        return query(sql, "%" + keyword + "%");
    }

    private List<Resident> query(String sql, String likeValue) throws SQLException {
        List<Resident> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (likeValue != null) {
                ps.setString(1, likeValue);
                ps.setString(2, likeValue);
                ps.setString(3, likeValue);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resident r = new Resident(rs.getInt("resident_id"), rs.getString("name"),
                            rs.getString("phone"), rs.getString("course"), rs.getInt("room_id"));
                    r.setRoomNumber(rs.getString("room_number"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /** Number of residents in a room, not counting one resident (used when editing). */
    public int countInRoomExcluding(int roomId, int excludeResidentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Resident WHERE room_id = ? AND resident_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, excludeResidentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
