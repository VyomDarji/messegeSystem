package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * ChatClientGUI provides the graphical user interface for the chat client
 * Built using Java Swing components
 */
public class ChatClientGUI extends JFrame {
    private ChatClient client;
    
    // GUI Components
    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField usernameField;
    private JButton connectButton;
    private JButton disconnectButton;
    private JButton sendButton;
    private JLabel statusLabel;
    private JLabel serverInfoLabel;
    private JScrollPane chatScrollPane;
    
    // Colors and fonts
    private static final Color PRIMARY_COLOR = new Color(59, 89, 152);
    private static final Color SECONDARY_COLOR = new Color(230, 237, 255);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color ERROR_COLOR = new Color(220, 53, 69);
    private static final Font MAIN_FONT = new Font("Arial", Font.PLAIN, 12);
    
    public ChatClientGUI() {
        client = new ChatClient(this);
        initializeGUI();
        setupEventHandlers();
    }
    
    /**
     * Initialize the GUI components
     */
    private void initializeGUI() {
        setTitle("Java Chat Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        
        // Create connection panel
        JPanel connectionPanel = createConnectionPanel();
        
        // Create chat panel
        JPanel chatPanel = createChatPanel();
        
        // Create message input panel
        JPanel messagePanel = createMessagePanel();
        
        // Create status panel
        JPanel statusPanel = createStatusPanel();
        
        // Add components to main panel
        mainPanel.add(connectionPanel, BorderLayout.NORTH);
        mainPanel.add(chatPanel, BorderLayout.CENTER);
        mainPanel.add(messagePanel, BorderLayout.SOUTH);
        
        // Add status panel at the bottom
        add(statusPanel, BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);
        
        // Set initial state
        updateConnectionStatus(false);
    }
    
    /**
     * Create the connection panel
     */
    private JPanel createConnectionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder("Connection"));
        
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(MAIN_FONT);
        
        usernameField = new JTextField(15);
        usernameField.setFont(MAIN_FONT);
        usernameField.setText("User" + (int)(Math.random() * 1000)); // Default username
        
        connectButton = new JButton("Connect");
        connectButton.setFont(MAIN_FONT);
        connectButton.setBackground(PRIMARY_COLOR);
        connectButton.setForeground(Color.WHITE);
        connectButton.setFocusPainted(false);
        
        disconnectButton = new JButton("Disconnect");
        disconnectButton.setFont(MAIN_FONT);
        disconnectButton.setBackground(ERROR_COLOR);
        disconnectButton.setForeground(Color.WHITE);
        disconnectButton.setFocusPainted(false);
        
        serverInfoLabel = new JLabel("Server: " + client.getServerInfo());
        serverInfoLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        serverInfoLabel.setForeground(Color.GRAY);
        
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(connectButton);
        panel.add(disconnectButton);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(serverInfoLabel);
        
        return panel;
    }
    
    /**
     * Create the chat display panel
     */
    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(MAIN_FONT);
        chatArea.setBackground(Color.WHITE);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        chatScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chatScrollPane.setBorder(BorderFactory.createTitledBorder("Chat Messages"));
        
        panel.add(chatScrollPane, BorderLayout.CENTER);
        
        // Add welcome message
        appendMessage("=== Welcome to Java Chat ===");
        appendMessage("Enter your username and click 'Connect' to start chatting!");
        appendMessage("=============================");
        
        return panel;
    }
    
    /**
     * Create the message input panel
     */
    private JPanel createMessagePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Send Message"));
        
        messageField = new JTextField();
        messageField.setFont(MAIN_FONT);
        messageField.setEnabled(false);
        
        sendButton = new JButton("Send");
        sendButton.setFont(MAIN_FONT);
        sendButton.setBackground(SUCCESS_COLOR);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setEnabled(false);
        
        panel.add(new JLabel("Message:"), BorderLayout.WEST);
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Create the status panel
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.LIGHT_GRAY);
        
        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setFont(MAIN_FONT);
        statusLabel.setForeground(ERROR_COLOR);
        
        panel.add(statusLabel);
        
        return panel;
    }
    
    /**
     * Setup event handlers for GUI components
     */
    private void setupEventHandlers() {
        // Connect button
        connectButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a username!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            connectButton.setEnabled(false);
            connectButton.setText("Connecting...");
            
            // Connect in a separate thread to avoid blocking GUI
            SwingUtilities.invokeLater(() -> {
                boolean connected = client.connect(username);
                if (!connected) {
                    connectButton.setEnabled(true);
                    connectButton.setText("Connect");
                }
            });
        });
        
        // Disconnect button
        disconnectButton.addActionListener(e -> {
            client.disconnect();
        });
        
        // Send button
        sendButton.addActionListener(e -> sendMessage());
        
        // Enter key in message field
        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Enter key in username field
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && connectButton.isEnabled()) {
                    connectButton.doClick();
                }
            }
        });
        
        // Window closing event
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (client.isConnected()) {
                    client.disconnect();
                }
                System.exit(0);
            }
        });
    }
    
    /**
     * Send a message
     */
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty() && client.isConnected()) {
            client.sendMessage(message);
            messageField.setText("");
        }
    }
    
    /**
     * Append a message to the chat area
     */
    public void appendMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    
    /**
     * Update the connection status
     */
    public void updateConnectionStatus(boolean connected) {
        SwingUtilities.invokeLater(() -> {
            if (connected) {
                statusLabel.setText("Status: Connected as " + client.getUsername());
                statusLabel.setForeground(SUCCESS_COLOR);
                connectButton.setText("Connect");
                connectButton.setEnabled(false);
                disconnectButton.setEnabled(true);
                messageField.setEnabled(true);
                sendButton.setEnabled(true);
                usernameField.setEnabled(false);
                messageField.requestFocus();
            } else {
                statusLabel.setText("Status: Disconnected");
                statusLabel.setForeground(ERROR_COLOR);
                connectButton.setText("Connect");
                connectButton.setEnabled(true);
                disconnectButton.setEnabled(false);
                messageField.setEnabled(false);
                sendButton.setEnabled(false);
                usernameField.setEnabled(true);
                usernameField.requestFocus();
            }
        });
    }
    
    /**
     * Main method to start the client application
     */
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }
        
        SwingUtilities.invokeLater(() -> {
            new ChatClientGUI().setVisible(true);
        });
    }
}
