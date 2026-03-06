package chatapp.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String displayName;
    private String email;
    private String status; // online, offline, busy
    private String avatarColor;

    public User() {}

    public User(int id, String username, String displayName, String status) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.status = status;
        this.avatarColor = "#7289DA";
    }

    public int getId()                      { return id; }
    public void setId(int v)                { this.id = v; }
    public String getUsername()             { return username; }
    public void setUsername(String v)       { this.username = v; }
    public String getPassword()             { return password; }
    public void setPassword(String v)       { this.password = v; }
    public String getDisplayName()          { return displayName; }
    public void setDisplayName(String v)    { this.displayName = v; }
    public String getEmail()                { return email; }
    public void setEmail(String v)          { this.email = v; }
    public String getStatus()               { return status; }
    public void setStatus(String v)         { this.status = v; }
    public String getAvatarColor()          { return avatarColor; }
    public void setAvatarColor(String v)    { this.avatarColor = v; }

    @Override public String toString()      { return displayName + " (@" + username + ")"; }
}
