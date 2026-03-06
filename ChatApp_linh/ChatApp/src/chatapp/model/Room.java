package chatapp.model;

public class Room {
    private int id;
    private String roomName;
    private String description;
    private String createdBy;

    public Room() {}
    public Room(int id, String name, String desc) {
        this.id = id; this.roomName = name; this.description = desc;
    }

    public int getId()                  { return id; }
    public void setId(int v)            { this.id = v; }
    public String getRoomName()         { return roomName; }
    public void setRoomName(String v)   { this.roomName = v; }
    public String getDescription()      { return description; }
    public void setDescription(String v){ this.description = v; }
    public String getCreatedBy()        { return createdBy; }
    public void setCreatedBy(String v)  { this.createdBy = v; }

    @Override public String toString()  { return roomName; }
}
