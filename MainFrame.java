import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Main window of the Hostel Room Allocation System.
 * Two tabs: Rooms and Residents. Each tab has a form, buttons, a search box and a JTable.
 */
public class MainFrame extends JFrame {

    private final RoomDAO roomDAO = new RoomDAO();
    private final ResidentDAO residentDAO = new ResidentDAO();

    // ----- Room tab components -----
    private JTextField txtRoomNumber, txtCapacity, txtRoomSearch;
    private JComboBox<String> cmbRoomType;
    private DefaultTableModel roomModel;
    private JTable roomTable;
    private int selectedRoomId = -1;          // -1 means "no row selected"

    // ----- Resident tab components -----
    private JTextField txtName, txtPhone, txtCourse, txtResidentSearch;
    private JComboBox<Room> cmbRoom;
    private DefaultTableModel residentModel;
    private JTable residentTable;
    private int selectedResidentId = -1;

    public MainFrame() {
        setTitle("Hostel Room Allocation System");
        setSize(820, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);          // centre on screen

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Rooms", buildRoomPanel());
        tabs.addTab("Residents", buildResidentPanel());
        add(tabs);

        refreshRooms();
        refreshResidents();
        loadRoomCombo();
    }

    // =====================================================================
    //  ROOM TAB
    // =====================================================================
    private JPanel buildRoomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // --- form (labels + input fields) ---
        txtRoomNumber = new JTextField();
        cmbRoomType = new JComboBox<>(new String[]{"Single", "Double", "Triple"});
        txtCapacity = new JTextField();

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Room Number:"));  form.add(txtRoomNumber);
        form.add(new JLabel("Room Type:"));    form.add(cmbRoomType);
        form.add(new JLabel("Capacity:"));     form.add(txtCapacity);

        // --- buttons ---
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete); buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        // --- table ---
        roomModel = new DefaultTableModel(new String[]{"ID", "Room No", "Type", "Capacity", "Occupied"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        roomTable = new JTable(roomModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        // --- search bar ---
        txtRoomSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search (room no / type):"));
        search.add(txtRoomSearch); search.add(btnSearch); search.add(btnShowAll);
        panel.add(search, BorderLayout.SOUTH);

        // --- event listeners ---
        btnAdd.addActionListener(e -> addRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnClear.addActionListener(e -> clearRoomForm());
        btnSearch.addActionListener(e -> searchRooms());
        btnShowAll.addActionListener(e -> { txtRoomSearch.setText(""); refreshRooms(); });

        // when a row is clicked, copy its values into the form
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                selectedRoomId = (int) roomModel.getValueAt(row, 0);
                txtRoomNumber.setText(roomModel.getValueAt(row, 1).toString());
                cmbRoomType.setSelectedItem(roomModel.getValueAt(row, 2).toString());
                txtCapacity.setText(roomModel.getValueAt(row, 3).toString());
            }
        });
        return panel;
    }

    /** Reads the room form, validates it, and returns a Room (or null if invalid). */
    private Room readRoomForm() throws SQLException {
        String number = txtRoomNumber.getText().trim();
        String capText = txtCapacity.getText().trim();

        if (number.isEmpty() || capText.isEmpty()) {
            showError("Room number and capacity are required.");
            return null;
        }
        int capacity;
        try {
            capacity = Integer.parseInt(capText);
        } catch (NumberFormatException ex) {
            showError("Capacity must be a number.");
            return null;
        }
        if (capacity < 1 || capacity > 10) {
            showError("Capacity must be between 1 and 10.");
            return null;
        }
        if (roomDAO.roomNumberExists(number, selectedRoomId)) {
            showError("Room number " + number + " already exists.");
            return null;
        }
        return new Room(selectedRoomId, number, (String) cmbRoomType.getSelectedItem(), capacity);
    }

    private void addRoom() {
        try {
            selectedRoomId = -1;                       // new record, nothing to exclude
            Room r = readRoomForm();
            if (r == null) return;
            roomDAO.insert(r);
            info("Room added successfully.");
            clearRoomForm(); refreshRooms(); loadRoomCombo();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void updateRoom() {
        if (selectedRoomId == -1) { showError("Select a room from the table first."); return; }
        try {
            Room r = readRoomForm();
            if (r == null) return;
            if (r.getCapacity() < roomDAO.countResidents(selectedRoomId)) {
                showError("Capacity cannot be less than the current number of residents.");
                return;
            }
            roomDAO.update(r);
            info("Room updated successfully.");
            clearRoomForm(); refreshRooms(); loadRoomCombo(); refreshResidents();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void deleteRoom() {
        if (selectedRoomId == -1) { showError("Select a room from the table first."); return; }
        try {
            if (roomDAO.countResidents(selectedRoomId) > 0) {
                showError("This room still has residents. Move or delete them first.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this, "Delete this room?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
            roomDAO.delete(selectedRoomId);
            info("Room deleted.");
            clearRoomForm(); refreshRooms(); loadRoomCombo();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void searchRooms() {
        try {
            String key = txtRoomSearch.getText().trim();
            fillRoomTable(key.isEmpty() ? roomDAO.getAll() : roomDAO.search(key));
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void clearRoomForm() {
        txtRoomNumber.setText("");
        txtCapacity.setText("");
        cmbRoomType.setSelectedIndex(0);
        selectedRoomId = -1;
        roomTable.clearSelection();
    }

    private void refreshRooms() {
        try { fillRoomTable(roomDAO.getAll()); }
        catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void fillRoomTable(List<Room> rooms) throws SQLException {
        roomModel.setRowCount(0);                      // remove old rows
        for (Room r : rooms) {
            roomModel.addRow(new Object[]{r.getRoomId(), r.getRoomNumber(), r.getRoomType(),
                    r.getCapacity(), roomDAO.countResidents(r.getRoomId())});
        }
    }

    // =====================================================================
    //  RESIDENT TAB
    // =====================================================================
    private JPanel buildResidentPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtName = new JTextField();
        txtPhone = new JTextField();
        txtCourse = new JTextField();
        cmbRoom = new JComboBox<>();

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Name:"));    form.add(txtName);
        form.add(new JLabel("Phone:"));   form.add(txtPhone);
        form.add(new JLabel("Course:"));  form.add(txtCourse);
        form.add(new JLabel("Room:"));    form.add(cmbRoom);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttons.add(btnAdd); buttons.add(btnUpdate); buttons.add(btnDelete); buttons.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        residentModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Course", "Room No"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        residentTable = new JTable(residentModel);
        residentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(residentTable), BorderLayout.CENTER);

        txtResidentSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search (name / course / room):"));
        search.add(txtResidentSearch); search.add(btnSearch); search.add(btnShowAll);
        panel.add(search, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addResident());
        btnUpdate.addActionListener(e -> updateResident());
        btnDelete.addActionListener(e -> deleteResident());
        btnClear.addActionListener(e -> clearResidentForm());
        btnSearch.addActionListener(e -> searchResidents());
        btnShowAll.addActionListener(e -> { txtResidentSearch.setText(""); refreshResidents(); });

        residentTable.getSelectionModel().addListSelectionListener(e -> {
            int row = residentTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                selectedResidentId = (int) residentModel.getValueAt(row, 0);
                txtName.setText(residentModel.getValueAt(row, 1).toString());
                txtPhone.setText(residentModel.getValueAt(row, 2).toString());
                txtCourse.setText(residentModel.getValueAt(row, 3).toString());
                String roomNo = residentModel.getValueAt(row, 4).toString();
                for (int i = 0; i < cmbRoom.getItemCount(); i++) {
                    if (cmbRoom.getItemAt(i).getRoomNumber().equals(roomNo)) {
                        cmbRoom.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        return panel;
    }

    /** Reads the resident form, validates it, and returns a Resident (or null if invalid). */
    private Resident readResidentForm() throws SQLException {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String course = txtCourse.getText().trim();
        Room room = (Room) cmbRoom.getSelectedItem();

        if (name.isEmpty() || phone.isEmpty() || course.isEmpty()) {
            showError("Name, phone and course are required.");
            return null;
        }
        if (!phone.matches("\\d{10}")) {                 // regular expression: exactly 10 digits
            showError("Phone number must be exactly 10 digits.");
            return null;
        }
        if (room == null) {
            showError("Please add a room first, then choose it here.");
            return null;
        }
        // capacity check: residents already in the room (ignoring this one) must be less than capacity
        int already = residentDAO.countInRoomExcluding(room.getRoomId(), selectedResidentId);
        if (already >= room.getCapacity()) {
            showError("Room " + room.getRoomNumber() + " is full (capacity " + room.getCapacity() + ").");
            return null;
        }
        return new Resident(selectedResidentId, name, phone, course, room.getRoomId());
    }

    private void addResident() {
        try {
            selectedResidentId = -1;
            Resident r = readResidentForm();
            if (r == null) return;
            residentDAO.insert(r);
            info("Resident added successfully.");
            clearResidentForm(); refreshResidents(); refreshRooms();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void updateResident() {
        if (selectedResidentId == -1) { showError("Select a resident from the table first."); return; }
        try {
            Resident r = readResidentForm();
            if (r == null) return;
            residentDAO.update(r);
            info("Resident updated successfully.");
            clearResidentForm(); refreshResidents(); refreshRooms();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void deleteResident() {
        if (selectedResidentId == -1) { showError("Select a resident from the table first."); return; }
        int choice = JOptionPane.showConfirmDialog(this, "Delete this resident?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            residentDAO.delete(selectedResidentId);
            info("Resident deleted.");
            clearResidentForm(); refreshResidents(); refreshRooms();
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void searchResidents() {
        try {
            String key = txtResidentSearch.getText().trim();
            fillResidentTable(key.isEmpty() ? residentDAO.getAll() : residentDAO.search(key));
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void clearResidentForm() {
        txtName.setText("");
        txtPhone.setText("");
        txtCourse.setText("");
        if (cmbRoom.getItemCount() > 0) cmbRoom.setSelectedIndex(0);
        selectedResidentId = -1;
        residentTable.clearSelection();
    }

    private void refreshResidents() {
        try { fillResidentTable(residentDAO.getAll()); }
        catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    private void fillResidentTable(List<Resident> list) {
        residentModel.setRowCount(0);
        for (Resident r : list) {
            residentModel.addRow(new Object[]{r.getResidentId(), r.getName(), r.getPhone(),
                    r.getCourse(), r.getRoomNumber()});
        }
    }

    /** Fills the room drop-down in the Resident tab from the database. */
    private void loadRoomCombo() {
        try {
            cmbRoom.removeAllItems();
            for (Room r : roomDAO.getAll()) cmbRoom.addItem(r);
        } catch (SQLException ex) { showError("Database error: " + ex.getMessage()); }
    }

    // =====================================================================
    //  Small helpers for dialogs
    // =====================================================================
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================================
    //  Program starts here
    // =====================================================================
    public static void main(String[] args) {
        try {
            DBConnection.createTables();                 // make sure tables exist
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                "Could not connect to the database.\nIs the sqlite-jdbc jar inside the lib folder?\n\n" + ex.getMessage(),
                "Startup Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
