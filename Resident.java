/** Model class for one row of the Resident table. */
public class Resident {
    private int residentId;
    private String name;
    private String phone;
    private String course;
    private int roomId;          // foreign key
    private String roomNumber;   // only used for display (comes from a JOIN)

    public Resident() { }

    public Resident(int residentId, String name, String phone, String course, int roomId) {
        this.residentId = residentId;
        this.name = name;
        this.phone = phone;
        this.course = course;
        this.roomId = roomId;
    }

    public int getResidentId() { return residentId; }
    public void setResidentId(int residentId) { this.residentId = residentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
}
