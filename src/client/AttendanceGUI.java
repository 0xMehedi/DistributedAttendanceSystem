/**
 * AttendanceGUI.java
 * 
 * Swing-based graphical user interface for the Distributed Attendance
 * Management System.
 * 
 * Layout uses a combination of BorderLayout and GridBagLayout to
 * achieve a clean, well-spaced interface.
 * 
 * All remote method calls are performed on background threads via
 * SwingWorker to keep the UI responsive and avoid blocking the EDT.
 */

package client;

import common.AttendanceService;
import common.StudentAttendance;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

/**
 * The main GUI window for interacting with the remote attendance service.
 * Provides buttons to mark attendance, view records, view percentages,
 * list all students, and exit.
 */
public class AttendanceGUI extends JFrame implements ActionListener {

    // ============================================================
    // Constants
    // ============================================================

    private static final String TITLE = "Distributed Attendance Management System";
    private static final int WINDOW_WIDTH = 700;
    private static final int WINDOW_HEIGHT = 600;

    // ============================================================
    // UI Components
    // ============================================================

  private JTextField studentIdField;

private JRadioButton presentRadio;
private JRadioButton absentRadio;
private ButtonGroup statusGroup;

private JButton markButton;
private JButton getAttendanceButton;
private JButton getPercentageButton;
private JButton showAllButton;
private JButton exitButton;

private JTextArea outputArea;

private JLabel statusLabel;

    // ============================================================
    // Remote Service Reference
    // ============================================================

    private final AttendanceService service;

    // ============================================================
    // Constructor
    // ============================================================

    /**
     * Constructs the GUI with a reference to the remote AttendanceService.
     *
     * @param service The remote service proxy obtained via RMI lookup.
     */
    public AttendanceGUI(AttendanceService service) {
        this.service = service;

        // -------- Frame settings --------
        setTitle(TITLE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setResizable(false);

        // -------- Layout --------
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // -------- Build panels --------
        add(createInputPanel(), BorderLayout.NORTH);
        add(createButtonPanel(), BorderLayout.CENTER);
        add(createOutputPanel(), BorderLayout.SOUTH);

        // -------- Register listeners --------
        markButton.addActionListener(this);
        getAttendanceButton.addActionListener(this);
        getPercentageButton.addActionListener(this);
        showAllButton.addActionListener(this);
        exitButton.addActionListener(this);

        // -------- Window close handler --------
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        // -------- Initial status --------
        setStatus("Ready. Enter a Student ID and select an option.");
    }

    // ============================================================
    // Panel Builders
    // ============================================================

    /**
     * Creates the top panel containing the Student ID field and
     * Present/Absent radio buttons.
     *
     * @return A JPanel configured with GridBagLayout.
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // -------- Student ID Label --------
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Student ID:"), gbc);

        // -------- Student ID TextField --------
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        studentIdField = new JTextField(20);
        studentIdField.setToolTipText("Enter the student ID (e.g., S001)");
        panel.add(studentIdField, gbc);

        // -------- Present Radio Button --------
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        presentRadio = new JRadioButton("Present", true);
        presentRadio.setToolTipText("Mark the student as Present");
        panel.add(presentRadio, gbc);

        // -------- Absent Radio Button --------
        gbc.gridx = 1;
        gbc.gridy = 1;
        absentRadio = new JRadioButton("Absent");
        absentRadio.setToolTipText("Mark the student as Absent");
        panel.add(absentRadio, gbc);

        // -------- Button group (only one can be selected) --------
        statusGroup = new ButtonGroup();
        statusGroup.add(presentRadio);
        statusGroup.add(absentRadio);

        return panel;
    }

    /**
     * Creates the button panel that contains all action buttons.
     *
     * @return A JPanel with a GridLayout for evenly spaced buttons.
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Actions"));

        markButton = createStyledButton("Mark Attendance");
        getAttendanceButton = createStyledButton("Get Attendance");
        getPercentageButton = createStyledButton("Get Percentage");
        showAllButton = createStyledButton("Show All Students");
        exitButton = createStyledButton("Exit");

        panel.add(markButton);
        panel.add(getAttendanceButton);
        panel.add(getPercentageButton);
        panel.add(showAllButton);
        // Empty cell for layout balance
        panel.add(new JLabel());
        panel.add(exitButton);

        return panel;
    }

    /**
     * Creates the output panel containing the scrolling text area
     * and the status label.
     *
     * @return A JPanel with BorderLayout.
     */
    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // -------- Output TextArea --------
        outputArea = new JTextArea(15, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(new Color(245, 245, 245));
        outputArea.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Output"));

        panel.add(scrollPane, BorderLayout.CENTER);

        // -------- Status Label --------
        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // ============================================================
    // Utility Methods
    // ============================================================

    /**
     * Creates a styled JButton with consistent sizing.
     *
     * @param text The button label.
     * @return A configured JButton.
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 35));
        return button;
    }

    /**
     * Appends text to the output area followed by a newline.
     *
     * @param text The text to display.
     */
    private void appendOutput(String text) {
        outputArea.append(text + "\n");
        // Auto-scroll to the bottom
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    /**
     * Clears the output area.
     */
    private void clearOutput() {
        outputArea.setText("");
    }

    /**
     * Updates the status label text.
     *
     * @param message The status message to display.
     */
    private void setStatus(String message) {
        statusLabel.setText(" " + message);
    }

    /**
     * Returns the trimmed and uppercased student ID from the text field.
     *
     * @return Student ID string, or null if empty.
     */
    private String getStudentId() {
        String id = studentIdField.getText().trim();
        if (id.isEmpty()) {
            return null;
        }
        return id.toUpperCase();
    }

    /**
     * Shows an error dialog with the given message.
     *
     * @param message The error text to display.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows an information dialog with the given message.
     *
     * @param message The info text to display.
     */
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Exits the application gracefully.
     */
    private void exitApplication() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ============================================================
    // Action Handling
    // ============================================================

    /**
     * Handles all button action events.
     * Delegates to specific handler methods.
     *
     * @param e The ActionEvent triggered by a button click.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == markButton) {
            handleMarkAttendance();
        } else if (source == getAttendanceButton) {
            handleGetAttendance();
        } else if (source == getPercentageButton) {
            handleGetPercentage();
        } else if (source == showAllButton) {
            handleShowAllStudents();
        } else if (source == exitButton) {
            exitApplication();
        }
    }

    // ============================================================
    // Business Logic Handlers (run on SwingWorker threads)
    // ============================================================

    /**
     * Handles the "Mark Attendance" action.
     * Validates input, calls the remote method, and shows the result.
     */
    private void handleMarkAttendance() {
        String studentId = getStudentId();
        if (studentId == null) {
            showError("Please enter a Student ID.");
            return;
        }

        boolean present = presentRadio.isSelected();

        // Disable buttons during operation
        setButtonsEnabled(false);
        setStatus("Marking attendance for " + studentId + "...");

        // Use SwingWorker to avoid blocking the EDT
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return service.markAttendance(studentId, present);
            }

            @Override
            protected void done() {
                try {
                    String result = get();
                    clearOutput();
                    appendOutput(result);
                    showInfo(result);
                    setStatus("Attendance marked successfully.");
                } catch (Exception ex) {
                    handleRemoteError(ex);
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /**
     * Handles the "Get Attendance" action.
     * Fetches the full attendance record and displays it.
     */
    private void handleGetAttendance() {
        String studentId = getStudentId();
        if (studentId == null) {
            showError("Please enter a Student ID.");
            return;
        }

        setButtonsEnabled(false);
        setStatus("Fetching attendance for " + studentId + "...");

        SwingWorker<StudentAttendance, Void> worker = new SwingWorker<>() {
            @Override
            protected StudentAttendance doInBackground() throws Exception {
                return service.getAttendance(studentId);
            }

            @Override
            protected void done() {
                try {
                    StudentAttendance record = get();
                    clearOutput();
                    appendOutput("========== ATTENDANCE RECORD ==========");
                    appendOutput("Student ID   : " + record.getStudentId());
                    appendOutput("Present      : " + record.getPresentCount());
                    appendOutput("Total Classes: " + record.getTotalClasses());
                    appendOutput("Percentage   : " + String.format("%.2f%%", record.getPercentage()));
                    appendOutput("--------------------------------------");
                    appendOutput("History      : " + String.join(", ", record.getHistory()));
                    appendOutput("======================================");
                    setStatus("Attendance record displayed.");
                } catch (Exception ex) {
                    handleRemoteError(ex);
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /**
     * Handles the "Get Percentage" action.
     * Fetches the attendance percentage and displays it.
     */
    private void handleGetPercentage() {
        String studentId = getStudentId();
        if (studentId == null) {
            showError("Please enter a Student ID.");
            return;
        }

        setButtonsEnabled(false);
        setStatus("Fetching percentage for " + studentId + "...");

        SwingWorker<Double, Void> worker = new SwingWorker<>() {
            @Override
            protected Double doInBackground() throws Exception {
                return service.getAttendancePercentage(studentId);
            }

            @Override
            protected void done() {
                try {
                    Double percentage = get();
                    clearOutput();
                    appendOutput("========== ATTENDANCE PERCENTAGE ==========");
                    appendOutput("Student ID  : " + studentId);
                    appendOutput("Percentage  : " + String.format("%.2f%%", percentage));
                    appendOutput("===========================================");
                    setStatus("Attendance percentage displayed.");
                } catch (Exception ex) {
                    handleRemoteError(ex);
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    /**
     * Handles the "Show All Students" action.
     * Fetches all student records and displays them.
     */
    private void handleShowAllStudents() {
        setButtonsEnabled(false);
        setStatus("Fetching all students...");

        SwingWorker<Map<String, StudentAttendance>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String, StudentAttendance> doInBackground() throws Exception {
                return service.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    Map<String, StudentAttendance> allStudents = get();
                    clearOutput();

                    if (allStudents.isEmpty()) {
                        appendOutput("No students found in the system.");
                        setStatus("No records available.");
                    } else {
                        appendOutput("========== ALL STUDENTS ==========");
                        appendOutput("Total Students: " + allStudents.size());
                        appendOutput("");

                        for (Map.Entry<String, StudentAttendance> entry : allStudents.entrySet()) {
                            StudentAttendance record = entry.getValue();
                            appendOutput("----------------------------------");
                            appendOutput("Student ID   : " + record.getStudentId());
                            appendOutput("Present      : " + record.getPresentCount());
                            appendOutput("Total Classes: " + record.getTotalClasses());
                            appendOutput("Percentage   : " + String.format("%.2f%%", record.getPercentage()));
                            appendOutput("History      : " + String.join(", ", record.getHistory()));
                        }
                        appendOutput("==================================");
                        setStatus("All students displayed.");
                    }
                } catch (Exception ex) {
                    handleRemoteError(ex);
                } finally {
                    setButtonsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // ============================================================
    // Helper Methods
    // ============================================================

    /**
     * Enables or disables all action buttons.
     * Used to prevent multiple simultaneous operations.
     *
     * @param enabled true to enable buttons, false to disable.
     */
    private void setButtonsEnabled(boolean enabled) {
        markButton.setEnabled(enabled);
        getAttendanceButton.setEnabled(enabled);
        getPercentageButton.setEnabled(enabled);
        showAllButton.setEnabled(enabled);
        studentIdField.setEnabled(enabled);
        presentRadio.setEnabled(enabled);
        absentRadio.setEnabled(enabled);
    }

    /**
     * Extracts the root cause from a remote exception and displays it
     * in both the output area and an error dialog.
     *
     * @param ex The exception caught during a remote call.
     */
    private void handleRemoteError(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isEmpty()) {
            message = "An unknown error occurred while communicating with the server.";
        }
        // Unwrap the cause if it is an RemoteException with a detail message
        Throwable cause = ex.getCause();
        if (cause != null && cause.getMessage() != null) {
            message = cause.getMessage();
        }

        clearOutput();
        appendOutput("[ERROR] " + message);
        showError(message);
        setStatus("Error: " + message);
    }
}
