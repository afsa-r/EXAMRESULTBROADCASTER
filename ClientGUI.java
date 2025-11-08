import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Client GUI for Real-Time Exam Result Broadcasting
 * Displays exam results broadcasted from the server in real-time
 */
public class ClientGUI extends JFrame {
    // UI Components
    private JTextArea taResults;
    private JButton btnConnect;
    private JTextField tfHost, tfPort;
    private JLabel lblStatus;
    private JLabel lblLastUpdate;
    private JButton btnClear;
    
    // Network Components
    private Socket socket;
    private BufferedReader in;
    private Thread receiveThread;
    
    // Statistics
    private int resultCount = 0;

    public ClientGUI() {
        super("Real-Time Exam Result Broadcasting - Client");
        initializeUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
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

        // Top Panel - Connection Control
        JPanel topPanel = createConnectionPanel();
        
        // Center Panel - Results Display
        JPanel centerPanel = createResultsPanel();
        
        // Bottom Panel - Status and Controls
        JPanel bottomPanel = createStatusPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createConnectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(new TitledBorder("Connection Settings"));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(new JLabel("Server Host:"));
        tfHost = new JTextField("localhost", 12);
        tfHost.setFont(new Font("Arial", Font.PLAIN, 12));
        controlPanel.add(tfHost);
        
        controlPanel.add(new JLabel("Port:"));
        tfPort = new JTextField("12345", 6);
        tfPort.setFont(new Font("Arial", Font.PLAIN, 12));
        controlPanel.add(tfPort);
        
        btnConnect = new JButton("Connect");
        btnConnect.setBackground(new Color(76, 175, 80));
        btnConnect.setForeground(Color.WHITE);
        btnConnect.setFont(new Font("Arial", Font.BOLD, 12));
        btnConnect.setPreferredSize(new Dimension(120, 30));
        controlPanel.add(btnConnect);
        
        lblStatus = new JLabel("Status: Disconnected");
        lblStatus.setForeground(Color.RED);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 12));
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(lblStatus);
        
        panel.add(controlPanel, BorderLayout.CENTER);
        
        btnConnect.addActionListener(e -> {
            if (socket == null || socket.isClosed()) {
                connect();
            } else {
                disconnect();
            }
        });
        
        // Enter key support
        ActionListener connectAction = e -> {
            if (socket == null || socket.isClosed()) {
                connect();
            }
        };
        tfHost.addActionListener(connectAction);
        tfPort.addActionListener(connectAction);
        
        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Exam Results"));
        
        taResults = new JTextArea(20, 60);
        taResults.setEditable(false);
        taResults.setFont(new Font("Consolas", Font.PLAIN, 12));
        taResults.setBackground(new Color(250, 250, 250));
        taResults.setLineWrap(true);
        taResults.setWrapStyleWord(true);
        
        // Add welcome message
        appendWelcomeMessage();
        
        JScrollPane scrollPane = new JScrollPane(taResults);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(new TitledBorder("Status Information"));
        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblLastUpdate = new JLabel("Last Update: Never");
        lblLastUpdate.setFont(new Font("Arial", Font.PLAIN, 11));
        infoPanel.add(lblLastUpdate);
        
        JLabel lblResultCount = new JLabel("Results Received: 0");
        lblResultCount.setFont(new Font("Arial", Font.PLAIN, 11));
        infoPanel.add(Box.createHorizontalStrut(20));
        infoPanel.add(lblResultCount);
        
        // Update result count label periodically
        Timer timer = new Timer(500, e -> {
            lblResultCount.setText("Results Received: " + resultCount);
        });
        timer.start();
        
        btnClear = new JButton("Clear Results");
        btnClear.setBackground(new Color(158, 158, 158));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.PLAIN, 11));
        btnClear.setPreferredSize(new Dimension(120, 25));
        btnClear.addActionListener(e -> {
            taResults.setText("");
            appendWelcomeMessage();
            resultCount = 0;
        });
        
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(btnClear, BorderLayout.EAST);
        
        return panel;
    }

    private void appendWelcomeMessage() {
        String welcome = "\n" + 
            "╔═══════════════════════════════════════════════════════════════╗\n" +
            "║     Real-Time Exam Result Broadcasting System                 ║\n" +
            "║     Waiting for results...                                    ║\n" +
            "╚═══════════════════════════════════════════════════════════════╝\n\n";
        taResults.append(welcome);
    }

    private void connect() {
        String host = tfHost.getText().trim();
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

        if (host.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a server host.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnConnect.setEnabled(false);
        tfHost.setEnabled(false);
        tfPort.setEnabled(false);
        lblStatus.setText("Status: Connecting...");
        lblStatus.setForeground(Color.ORANGE);

        receiveThread = new Thread(() -> {
            try {
                socket = new Socket(host, port);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                
                SwingUtilities.invokeLater(() -> {
                    btnConnect.setText("Disconnect");
                    btnConnect.setBackground(new Color(244, 67, 54));
                    btnConnect.setEnabled(true);
                    lblStatus.setText("Status: Connected");
                    lblStatus.setForeground(new Color(76, 175, 80));
                    taResults.append("\n✓ Connected to server: " + host + ":" + port + "\n");
                    taResults.append("Waiting for exam results...\n\n");
                    taResults.setCaretPosition(taResults.getDocument().getLength());
                });

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equals("SERVER_SHUTDOWN")) {
                        SwingUtilities.invokeLater(() -> {
                            taResults.append("\n⚠ Server has been shut down. Connection closed.\n\n");
                            taResults.setCaretPosition(taResults.getDocument().getLength());
                        });
                        break;
                    } else if (line.startsWith("RESULT|")) {
                        final String resultData = line;
                        SwingUtilities.invokeLater(() -> displayResult(resultData));
                    } else {
                        final String msg = line;
                        SwingUtilities.invokeLater(() -> {
                            taResults.append("Message: " + msg + "\n");
                            taResults.setCaretPosition(taResults.getDocument().getLength());
                        });
                    }
                }
            } catch (ConnectException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, 
                        "Could not connect to server.\nPlease check if the server is running and the address is correct.", 
                        "Connection Error", JOptionPane.ERROR_MESSAGE);
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    if (socket != null && !socket.isClosed()) {
                        taResults.append("\n✗ Connection error: " + e.getMessage() + "\n\n");
                        taResults.setCaretPosition(taResults.getDocument().getLength());
                    }
                });
            } finally {
                disconnect();
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();
    }

    private void displayResult(String resultData) {
        ExamResult result = ExamResult.fromString(resultData);
        if (result != null) {
            resultCount++;
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            
            // Format the result display
            String display = String.format(
                "\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "📋 NEW EXAM RESULT RECEIVED [%s]\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "   Student ID    : %s\n" +
                "   Student Name  : %s\n" +
                "   Subject       : %s\n" +
                "   Score         : %.2f / 100\n" +
                "   Grade         : %s\n" +
                "   Time          : %s\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n",
                timestamp,
                result.getStudentId(),
                result.getStudentName(),
                result.getSubject(),
                result.getScore(),
                result.getGrade(),
                result.getTimestamp()
            );
            
            taResults.append(display);
            taResults.setCaretPosition(taResults.getDocument().getLength());
            
            // Update last update time
            lblLastUpdate.setText("Last Update: " + timestamp);
            
            // Optional: Play a sound or show notification
            Toolkit.getDefaultToolkit().beep();
        } else {
            taResults.append("Received: " + resultData + "\n");
            taResults.setCaretPosition(taResults.getDocument().getLength());
        }
    }

    private void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException ignored) {}
        socket = null;
        in = null;

        SwingUtilities.invokeLater(() -> {
            btnConnect.setText("Connect");
            btnConnect.setBackground(new Color(76, 175, 80));
            btnConnect.setEnabled(true);
            tfHost.setEnabled(true);
            tfPort.setEnabled(true);
            lblStatus.setText("Status: Disconnected");
            lblStatus.setForeground(Color.RED);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new ClientGUI();
        });
    }
}
