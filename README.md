# Real-Time Exam Result Broadcasting System

A Java-based client-server application for broadcasting exam results in real-time to multiple connected clients.

## Features

- **Real-Time Broadcasting**: Instantly broadcast exam results to all connected clients
- **User-Friendly GUI**: Modern, intuitive interface for both server and client
- **Automatic Grade Calculation**: Automatically calculates grades based on scores
- **Connection Management**: Easy server start/stop and client connect/disconnect
- **Result Display**: Formatted, easy-to-read result display with timestamps
- **Multi-Client Support**: Server can handle multiple clients simultaneously

## Project Structure

```
exambroadcaster/
├── ServerGUI.java      # Server application with result input form
├── ClientGUI.java      # Client application for receiving results
├── ExamResult.java     # Model class for exam results
└── README.md           # This file
```

## Requirements

- Java JDK 8 or higher
- No external dependencies required (uses only Java standard library)

## How to Compile

1. Open a terminal/command prompt in the project directory
2. Compile all Java files:

```bash
javac *.java
```

## How to Run

### Starting the Server

1. Run the server application:

```bash
java ServerGUI
```

2. The server window will open. Click "Start Server" to begin listening for connections.
3. The default port is 12345 (you can change it if needed).

### Connecting Clients

1. Run the client application (you can run multiple instances):

```bash
java ClientGUI
```

2. Enter the server host (default: `localhost`) and port (default: `12345`)
3. Click "Connect" to establish connection

### Broadcasting Results

1. On the server window, fill in the exam result form:
   - **Student ID**: Unique identifier for the student
   - **Student Name**: Full name of the student
   - **Subject**: Name of the exam subject
   - **Score**: Numeric score (0-100)

2. Click "Broadcast Result" or press Enter
3. The result will be instantly displayed on all connected clients

## Grade Scale

The system automatically calculates grades based on the following scale:

- **A+**: 90 - 100
- **A**: 85 - 89
- **B+**: 80 - 84
- **B**: 75 - 79
- **C+**: 70 - 74
- **C**: 65 - 69
- **D**: 60 - 64
- **F**: Below 60

## Usage Tips

- **Server**: Make sure the server is started before clients try to connect
- **Multiple Clients**: You can run multiple client instances to simulate multiple viewers
- **Network**: For remote connections, use the server's IP address instead of "localhost"
- **Port**: Ensure the port is not blocked by firewall if connecting over network
- **Clear Results**: Use the "Clear Results" button on client to clear the display

## Troubleshooting

### Connection Issues

- **"Could not connect to server"**: 
  - Ensure the server is running
  - Check if the host and port are correct
  - Verify firewall settings

- **"Invalid port number"**:
  - Port must be between 1 and 65535
  - Ensure the port is not already in use

### Server Issues

- **Port already in use**:
  - Change the port number
  - Close any other application using that port

## Screenshots

### Server Interface
- Server control panel with start/stop functionality
- Result input form with validation
- Server log showing connection status and broadcast history
- Connected clients counter

### Client Interface
- Connection settings panel
- Real-time results display area
- Status information panel
- Results counter

## Technical Details

- **Communication Protocol**: TCP/IP sockets
- **Data Format**: Pipe-delimited string format
- **Threading**: Multi-threaded server handling multiple clients
- **UI Framework**: Java Swing
- **Look and Feel**: System default

## Future Enhancements

Potential improvements:
- Database integration for result storage
- Authentication and security features
- Result history and search functionality
- Export results to PDF/Excel
- Web-based client interface
- Notification system for specific students

## License

This project is provided as-is for educational and demonstration purposes.

## Author

Created for Real-Time Exam Result Broadcasting System

