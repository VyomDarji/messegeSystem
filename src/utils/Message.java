package utils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Message class represents a chat message with username, content, and timestamp
 * Implements Serializable for network transmission
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private String content;
    private String timestamp;
    private MessageType type;
    
    public enum MessageType {
        CHAT,           // Regular chat message
        USER_JOINED,    // User joined notification
        USER_LEFT,      // User left notification
        SERVER_MESSAGE  // Server announcement
    }
    
    /**
     * Constructor for chat messages
     */
    public Message(String username, String content) {
        this.username = username;
        this.content = content;
        this.type = MessageType.CHAT;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    /**
     * Constructor for system messages
     */
    public Message(String content, MessageType type) {
        this.username = "System";
        this.content = content;
        this.type = type;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    // Getters
    public String getUsername() {
        return username;
    }
    
    public String getContent() {
        return content;
    }
    
    public String getTimestamp() {
        return timestamp;
    }
    
    public MessageType getType() {
        return type;
    }
    
    /**
     * Format message for display in chat
     */
    public String getFormattedMessage() {
        switch (type) {
            case CHAT:
                return "[" + timestamp + "] " + username + ": " + content;
            case USER_JOINED:
                return "[" + timestamp + "] *** " + content + " ***";
            case USER_LEFT:
                return "[" + timestamp + "] *** " + content + " ***";
            case SERVER_MESSAGE:
                return "[" + timestamp + "] [SERVER]: " + content;
            default:
                return "[" + timestamp + "] " + content;
        }
    }
    
    @Override
    public String toString() {
        return getFormattedMessage();
    }
}
