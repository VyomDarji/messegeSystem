# Java Message System

A Java GUI-based messaging application that allows two or more users to chat with each other in real-time using a client-server architecture.

## Features

- **Real-time messaging**: Instant message delivery between connected clients
- **User-friendly GUI**: Clean and intuitive Swing-based interface
- **Multiple clients**: Support for multiple users chatting simultaneously
- **Username identification**: Each user can set their own username
- **Message history**: View all messages in the chat session
- **Connection status**: Visual indicators for connection status
- **Auto-scroll**: Automatic scrolling to latest messages

## Project Structure

```
Message System/
├── README.md
├── src/
│   ├── server/
│   │   └── ChatServer.java          # Server application
│   ├── client/
│   │   ├── ChatClient.java          # Client networking logic
│   │   └── ChatClientGUI.java       # Client GUI interface
│   └── utils/
│       └── Message.java             # Message data structure
├── compile.bat                      # Windows compilation script
├── run_server.bat                   # Run server script
└── run_client.bat                   # Run client script
```

## How to Use

### Method 1: Using Batch Files (Windows)

1. **Compile the project**:
   ```
   compile.bat
   ```

2. **Start the server**:
   ```
   run_server.bat
   ```

3. **Start client(s)** (in separate command prompts):
   ```
   run_client.bat
   ```

### Method 2: Manual Compilation and Execution

1. **Compile all Java files**:
   ```bash
   javac -d . src/server/*.java src/client/*.java src/utils/*.java
   ```

2. **Run the server**:
   ```bash
   java server.ChatServer
   ```

3. **Run client(s)** (in separate terminals):
   ```bash
   java client.ChatClientGUI
   ```

## Usage Instructions

1. **Start the Server**: Run the server application first. It will start listening on port 12345.

2. **Connect Clients**: 
   - Run the client application
   - Enter your username when prompted
   - Click "Connect" to join the chat

3. **Start Chatting**:
   - Type your message in the text field at the bottom
   - Press Enter or click "Send" to send the message
   - All connected clients will receive your message instantly

4. **Disconnect**: Click "Disconnect" to leave the chat or simply close the window

## Technical Details

### Server (ChatServer.java)
- Handles multiple client connections using threading
- Broadcasts messages to all connected clients
- Manages client connections and disconnections
- Runs on port 12345 (configurable)

### Client (ChatClient.java & ChatClientGUI.java)
- Connects to the server using TCP sockets
- Provides a clean Swing GUI interface
- Handles real-time message sending and receiving
- Manages connection status and user interactions

### Message Format (Message.java)
- Serializable message objects for network communication
- Contains username, message content, and timestamp
- Ensures proper message formatting and delivery

## Configuration

### Server Configuration
- **Port**: Default port is 12345 (can be changed in ChatServer.java)
- **Max Connections**: No limit (handled by threading)

### Client Configuration
- **Server Address**: Default is localhost (can be changed in ChatClient.java)
- **Server Port**: Must match server port (12345)

## Requirements

- **Java**: JDK 8 or higher
- **Operating System**: Windows, macOS, or Linux
- **Memory**: Minimal requirements (< 50MB RAM)
- **Network**: Local network or internet connection for remote chatting

## Troubleshooting

### Common Issues

1. **"Connection refused" error**:
   - Ensure the server is running before starting clients
   - Check if the port 12345 is available and not blocked by firewall

2. **Messages not appearing**:
   - Verify network connectivity
   - Check if multiple clients are properly connected
   - Restart both server and clients if needed

3. **GUI not responding**:
   - Ensure you're using a compatible Java version
   - Try running with administrator privileges

### Firewall Settings
If you're having connection issues, ensure that:
- Port 12345 is allowed through your firewall
- Java applications are permitted to access the network

## Future Enhancements

- File sharing capabilities
- Private messaging between specific users
- Message encryption for security
- Chat rooms/channels
- Message persistence (save chat history)
- Emoji and rich text support
- Audio/video calling integration

## License

This project is open source and available under the MIT License.

## Contributing

Feel free to fork this project and submit pull requests for any improvements or bug fixes.

## Support

For issues or questions, please create an issue in the project repository or contact the developer.
