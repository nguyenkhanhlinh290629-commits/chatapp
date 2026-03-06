package chatapp.model;

import java.util.Date;

public class Message {
    private int id;
    private String senderUsername;
    private String senderDisplayName;
    private String receiverUsername; // null = room msg
    private String roomName;         // null = private msg
    private String content;
    private String msgType;  // text
    private boolean isRead;
    private boolean isDeleted;
    private Date sentAt;

    public Message() { this.sentAt = new Date(); this.msgType = "text"; }

    public Message(String sender, String senderDisplay, String room, String content) {
        this();
        this.senderUsername    = sender;
        this.senderDisplayName = senderDisplay;
        this.roomName          = room;
        this.content           = content;
    }

    public int getId()                          { return id; }
    public void setId(int v)                    { this.id = v; }
    public String getSenderUsername()           { return senderUsername; }
    public void setSenderUsername(String v)     { this.senderUsername = v; }
    public String getSenderDisplayName()        { return senderDisplayName; }
    public void setSenderDisplayName(String v)  { this.senderDisplayName = v; }
    public String getReceiverUsername()         { return receiverUsername; }
    public void setReceiverUsername(String v)   { this.receiverUsername = v; }
    public String getRoomName()                 { return roomName; }
    public void setRoomName(String v)           { this.roomName = v; }
    public String getContent()                  { return content; }
    public void setContent(String v)            { this.content = v; }
    public String getMsgType()                  { return msgType; }
    public void setMsgType(String v)            { this.msgType = v; }
    public boolean isRead()                     { return isRead; }
    public void setRead(boolean v)              { this.isRead = v; }
    public boolean isDeleted()                  { return isDeleted; }
    public void setDeleted(boolean v)           { this.isDeleted = v; }
    public Date getSentAt()                     { return sentAt; }
    public void setSentAt(Date v)               { this.sentAt = v; }
}
