package client;

import utils.Message;
import java.io.*;
import java.net.*;

/**
 * ChatClient handles the networking logic for the client
 * Manages connection to server and message transmission
 */
public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private boolean connected;
    private String username;
    private ChatClientGUI gui;
    private Thread messageListener;
    
    public ChatClient(ChatClientGUI gui) {
        this.gui = gui;
        this.connected = false;
    }
    
    /**
     * Connect to the chat server
     */
    public boolean connect(String username) {
        this.username = username;
        
        try {
            // Create socket connection
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            
            // Initialize streams
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            
            connected = true;
            
            // Send join message
            Message joinMessage = new Message(username + " joined the chat", Message.MessageType.USER_JOINED);
            sendMessage(joinMessage);
            
            // Start listening for messages
            startMessageListener();
            
            gui.updateConnectionStatus(true);
            gui.appendMessage("Connected to server successfully!");
            
            return true;
            
        } catch (IOException e) {
            gui.appendMessage("Failed to connect to server: " + e.getMessage());
            gui.updateConnectionStatus(false);
            return false;
        }
    }
    
    /**
     * Disconnect from the server
     */
    public void disconnect() {
        if (connected) {
            connected = false;
            
            try {
                // Stop message listener
                if (messageListener != null && messageListener.isAlive()) {
                    messageListener.interrupt();
                }
                
                // Close streams and socket
                if (output != null) output.close();
                if (input != null) input.close();
                if (socket != null) socket.close();
                
            } catch (IOException e) {
                System.err.println("Error during disconnect: " + e.getMessage());
            }
            
            gui.updateConnectionStatus(false);
            gui.appendMessage("Disconnected from server.");
        }
    }
    
    /**
     * Send a chat message to the server
     */
    public void sendMessage(String messageText) {
        if (connected && messageText != null && !messageText.trim().isEmpty()) {
            Message message = new Message(username, messageText.trim());
            sendMessage(message);
            
            // Display the message in our own GUI
            gui.appendMessage(message.getFormattedMessage());
        }
    }
    
    /**
     * Send a message object to the server
     */
    private void sendMessage(Message message) {
        if (connected && output != null) {
            try {
                output.writeObject(message);
                output.flush();
            } catch (IOException e) {
                gui.appendMessage("Error sending message: " + e.getMessage());
                disconnect();
            }
        }
    }
    
    /**
     * Start the message listener thread
     */
    private void startMessageListener() {
        messageListener = new Thread(() -> {
            try {
                while (connected && !Thread.currentThread().isInterrupted()) {
                    try {
                        Message message = (Message) input.readObject();
                        
                        if (message != null) {
                            // Update GUI with received message
                            gui.appendMessage(message.getFormattedMessage());
                        }
                        
                    } catch (ClassNotFoundException e) {
                        gui.appendMessage("Error: Invalid message received");
                        break;
                    } catch (IOException e) {
                        if (connected) {
                            gui.appendMessage("Connection lost: " + e.getMessage());
                        }
                        break;
                    }
                }
            } catch (Exception e) {
                if (connected) {
                    gui.appendMessage("Message listener error: " + e.getMessage());
                }
            } finally {
                if (connected) {
                    disconnect();
                }
            }
        });
        
        messageListener.setDaemon(true);
        messageListener.start();
    }
    
    /**
     * Check if client is connected
     */
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
    
    /**
     * Get the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Get server address info
     */
    public String getServerInfo() {
        return SERVER_ADDRESS + ":" + SERVER_PORT;
    }
}
