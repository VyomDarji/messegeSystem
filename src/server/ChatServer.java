package server;

import utils.Message;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ChatServer handles multiple client connections and broadcasts messages
 * Uses multi-threading to handle concurrent client connections
 */
public class ChatServer {
    private static final int PORT = 12345;
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static ServerSocket serverSocket;
    private static volatile boolean isRunning = true;
    
    public static void main(String[] args) {
        System.out.println("=== Chat Server Starting ===");
        System.out.println("Port: " + PORT);
        System.out.println("Waiting for clients to connect...");
        System.out.println("Press Ctrl+C to stop the server");
        System.out.println("===============================");
        
        try {
            serverSocket = new ServerSocket(PORT);
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nShutting down server...");
                shutdown();
            }));
            
            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler clientHandler = new ClientHandler(clientSocket);
                    clients.add(clientHandler);
                    
                    Thread clientThread = new Thread(clientHandler);
                    clientThread.start();
                    
                    System.out.println("New client connected: " + clientSocket.getInetAddress());
                    System.out.println("Total clients: " + clients.size());
                    
                } catch (IOException e) {
                    if (isRunning) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
    
    /**
     * Broadcast a message to all connected clients
     */
    public static void broadcastMessage(Message message, ClientHandler sender) {
        System.out.println("Broadcasting: " + message.getFormattedMessage());
        
        for (ClientHandler client : clients) {
            if (client != sender && client.isConnected()) {
                client.sendMessage(message);
            }
        }
    }
    
    /**
     * Remove a client from the server
     */
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Client disconnected. Total clients: " + clients.size());
    }
    
    /**
     * Shutdown the server gracefully
     */
    public static void shutdown() {
        isRunning = false;
        
        // Notify all clients about server shutdown
        Message shutdownMessage = new Message("Server is shutting down. Goodbye!", Message.MessageType.SERVER_MESSAGE);
        for (ClientHandler client : clients) {
            client.sendMessage(shutdownMessage);
            client.disconnect();
        }
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server socket: " + e.getMessage());
        }
        
        System.out.println("Server shutdown complete.");
    }
}

/**
 * ClientHandler manages individual client connections
 * Each client runs in its own thread
 */
class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private String username;
    private boolean connected;
    
    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.connected = true;
        
        try {
            // Initialize streams
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            System.err.println("Error initializing client streams: " + e.getMessage());
            disconnect();
        }
    }
    
    @Override
    public void run() {
        try {
            // Read username
            Message firstMessage = (Message) input.readObject();
            if (firstMessage.getType() == Message.MessageType.USER_JOINED) {
                username = firstMessage.getUsername();
                System.out.println("User '" + username + "' joined the chat");
                
                // Broadcast user joined message
                Message joinMessage = new Message(username + " joined the chat", Message.MessageType.USER_JOINED);
                ChatServer.broadcastMessage(joinMessage, this);
                
                // Send welcome message to the new user
                Message welcomeMessage = new Message("Welcome to the chat, " + username + "!", Message.MessageType.SERVER_MESSAGE);
                sendMessage(welcomeMessage);
            }
            
            // Listen for messages
            while (connected && !socket.isClosed()) {
                try {
                    Message message = (Message) input.readObject();
                    
                    if (message != null) {
                        // Broadcast the message to all other clients
                        ChatServer.broadcastMessage(message, this);
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println("Error reading message: " + e.getMessage());
                    break;
                } catch (IOException e) {
                    // Client likely disconnected
                    break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Client handler error: " + e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    /**
     * Send a message to this client
     */
    public void sendMessage(Message message) {
        if (connected && output != null) {
            try {
                output.writeObject(message);
                output.flush();
            } catch (IOException e) {
                System.err.println("Error sending message to client: " + e.getMessage());
                disconnect();
            }
        }
    }
    
    /**
     * Check if client is connected
     */
    public boolean isConnected() {
        return connected && !socket.isClosed();
    }
    
    /**
     * Disconnect the client
     */
    public void disconnect() {
        if (connected) {
            connected = false;
            
            // Broadcast user left message
            if (username != null) {
                Message leftMessage = new Message(username + " left the chat", Message.MessageType.USER_LEFT);
                ChatServer.broadcastMessage(leftMessage, this);
                System.out.println("User '" + username + "' left the chat");
            }
            
            // Close streams and socket
            try {
                if (input != null) input.close();
                if (output != null) output.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Error closing client resources: " + e.getMessage());
            }
            
            // Remove from client list
            ChatServer.removeClient(this);
        }
    }
    
    public String getUsername() {
        return username;
    }
}
