import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Server GUI for Real-Time Exam Result Broadcasting
 * Allows administrators to input and broadcast exam results to connected clients
 */
public class ServerGUI extends JFrame {
    // UI Components
    private JTextArea taLog;
    private JButton btnStart;
    private JTextField tfPort;
    
    // Exam Result Input Fields
    private JTextField tfStudentId;
    private JTextField tfStudentName;
    private JTextField tfSubject;
    private JTextField tfScore;
    private JButton btnBroadcast;
    private JButton btnClear;
    
    // Status Label
    private JLabel lblStatus;
    private JLabel lblConnectedClients;

    // Network Components
    private ServerSocket serverSocket;
    private Thread acceptThread;
    private final List<PrintWriter> clientWriters = Collections.synchronizedList(new ArrayList<>());
    private int connectedClientsCount = 0;

    public ServerGUI() {
        super("Real-Time Exam Result Broadcasting - Server");
        initializeUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 650);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Top Panel - Server Control
        JPanel topPanel = createServerControlPanel();
        
        // Center Panel - Log Area
        JPanel centerPanel = createLogPanel();
        
        // Bottom Panel - Result Input Form
        JPanel bottomPanel = createResultInputPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createServerControlPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(new TitledBorder("Server Control"));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(new JLabel("Port:"));
        tfPort = new JTextField("12345", 8);
        tfPort.setFont(new Font("Arial", Font.PLAIN, 12));
        controlPanel.add(tfPort);
        
        btnStart = new JButton("Start Server");
        btnStart.setBackground(new Color(76, 175, 80));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFont(new Font("Arial", Font.BOLD, 12));
        btnStart.setPreferredSize(new Dimension(120, 30));
        controlPanel.add(btnStart);
        
        lblStatus = new JLabel("Status: Stopped");
        lblStatus.setForeground(Color.RED);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(lblStatus);
        
        lblConnectedClients = new JLabel("Connected Clients: 0");
        lblConnectedClients.setFont(new Font("Arial", Font.PLAIN, 11));
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(lblConnectedClients);
        
        panel.add(controlPanel, BorderLayout.CENTER);
        
        btnStart.addActionListener(e -> {
            if (serverSocket == null || serverSocket.isClosed()) {
                startServer();
            } else {
                stopServer();
            }
        });
        
        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Server Log"));
        
        taLog = new JTextArea(15, 50);
        taLog.setEditable(false);
        taLog.setFont(new Font("Consolas", Font.PLAIN, 11));
        taLog.setBackground(new Color(245, 245, 245));
        JScrollPane scrollPane = new JScrollPane(taLog);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createResultInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new TitledBorder("Enter Exam Result"));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Student ID
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        tfStudentId = new JTextField(15);
        tfStudentId.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(tfStudentId, gbc);
        
        // Student Name
        gbc.gridx = 2;
        formPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 3;
        tfStudentName = new JTextField(20);
        tfStudentName.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(tfStudentName, gbc);
        
        // Subject
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        tfSubject = new JTextField(15);
        tfSubject.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(tfSubject, gbc);
        
        // Score
        gbc.gridx = 2;
        formPanel.add(new JLabel("Score:"), gbc);
        gbc.gridx = 3;
        tfScore = new JTextField(10);
        tfScore.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(tfScore, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnBroadcast = new JButton("Broadcast Result");
        btnBroadcast.setBackground(new Color(33, 150, 243));
        btnBroadcast.setForeground(Color.WHITE);
        btnBroadcast.setFont(new Font("Arial", Font.BOLD, 12));
        btnBroadcast.setPreferredSize(new Dimension(150, 35));
        btnBroadcast.setEnabled(false);
        
        btnClear = new JButton("Clear");
        btnClear.setBackground(new Color(158, 158, 158));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.PLAIN, 12));
        btnClear.setPreferredSize(new Dimension(100, 35));
        
        buttonPanel.add(btnBroadcast);
        buttonPanel.add(btnClear);
        
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Event Handlers
        btnBroadcast.addActionListener(e -> broadcastResult());
        btnClear.addActionListener(e -> clearForm());
        
        // Enter key support
        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    broadcastResult();
                }
            }
        };
        tfStudentId.addKeyListener(enterKey);
        tfStudentName.addKeyListener(enterKey);
        tfSubject.addKeyListener(enterKey);
        tfScore.addKeyListener(enterKey);
        
        return panel;
    }

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(tfPort.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid port number. Please enter a number between 1 and 65535.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnStart.setEnabled(false);
        tfPort.setEnabled(false);

        acceptThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                SwingUtilities.invokeLater(() -> {
                    btnStart.setText("Stop Server");
                    btnStart.setBackground(new Color(244, 67, 54));
                    btnStart.setEnabled(true);
                    lblStatus.setText("Status: Running");
                    lblStatus.setForeground(new Color(76, 175, 80));
                    btnBroadcast.setEnabled(true);
                });
                log("✓ Server started successfully on port " + port);
                log("Waiting for clients to connect...");

                while (!serverSocket.isClosed()) {
                    try {
                        Socket client = serverSocket.accept();
                        String clientAddress = client.getRemoteSocketAddress().toString();
                        log("✓ Client connected: " + clientAddress);
                        updateClientCount(1);
                        new ClientHandler(client).start();
                    } catch (SocketException se) {
                        break;
                    }
                }
            } catch (IOException e) {
                log("✗ Server error: " + e.getMessage());
            } finally {
                stopServer();
            }
        });
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    private void stopServer() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                log("✗ Server stopped.");
            }
        } catch (IOException ignored) {}
        serverSocket = null;

        synchronized (clientWriters) {
            for (PrintWriter pw : new ArrayList<>(clientWriters)) {
                try {
                    pw.println("SERVER_SHUTDOWN");
                    pw.flush();
                } catch (Exception ignored) {}
            }
            clientWriters.clear();
        }
        
        updateClientCount(-connectedClientsCount);

        SwingUtilities.invokeLater(() -> {
            btnStart.setText("Start Server");
            btnStart.setBackground(new Color(76, 175, 80));
            btnStart.setEnabled(true);
            tfPort.setEnabled(true);
            lblStatus.setText("Status: Stopped");
            lblStatus.setForeground(Color.RED);
            btnBroadcast.setEnabled(false);
        });
    }

    private void updateClientCount(int delta) {
        connectedClientsCount = Math.max(0, connectedClientsCount + delta);
        SwingUtilities.invokeLater(() -> {
            lblConnectedClients.setText("Connected Clients: " + connectedClientsCount);
        });
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now().toString().substring(0, 8);
            taLog.append("[" + timestamp + "] " + message + "\n");
            taLog.setCaretPosition(taLog.getDocument().getLength());
        });
    }

    private void broadcastResult() {
        // Validate input
        String studentId = tfStudentId.getText().trim();
        String studentName = tfStudentName.getText().trim();
        String subject = tfSubject.getText().trim();
        String scoreText = tfScore.getText().trim();

        if (studentId.isEmpty() || studentName.isEmpty() || subject.isEmpty() || scoreText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double score;
        try {
            score = Double.parseDouble(scoreText);
            if (score < 0 || score > 100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Score must be a number between 0 and 100.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create and broadcast result
        ExamResult result = new ExamResult(studentId, studentName, subject, score);
        String resultData = result.toString();
        
        int sentCount = broadcast(resultData);
        log("📢 Broadcasted result: " + studentName + " (" + studentId + ") - " + subject + ": " + score + " (" + result.getGrade() + ")");
        log("   → Sent to " + sentCount + " client(s)");
        
        clearForm();
    }

    private int broadcast(String message) {
        int count = 0;
        synchronized (clientWriters) {
            Iterator<PrintWriter> it = clientWriters.iterator();
            while (it.hasNext()) {
                PrintWriter pw = it.next();
                try {
                    pw.println(message);
                    pw.flush();
                    count++;
                } catch (Exception e) {
                    it.remove();
                    updateClientCount(-1);
                }
            }
        }
        return count;
    }

    private void clearForm() {
        tfStudentId.setText("");
        tfStudentName.setText("");
        tfSubject.setText("");
        tfScore.setText("");
        tfStudentId.requestFocus();
    }

    private class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                clientWriters.add(out);

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) {
                    // Handle client messages if needed
                    if (line.equals("PING")) {
                        out.println("PONG");
                    }
                }
            } catch (IOException e) {
                log("✗ Connection lost: " + socket.getRemoteSocketAddress());
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {}
                if (out != null) {
                    clientWriters.remove(out);
                    updateClientCount(-1);
                }
                log("✗ Client disconnected: " + socket.getRemoteSocketAddress());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new ServerGUI();
        });
    }
}

// ...existing code...