/**
 * AttendanceClient.java
 * 
 * Client entry point for the Distributed Attendance Management System.
 * 
 * This class:
 *   1. Looks up the remote AttendanceService from the RMI registry.
 *   2. Passes the remote reference to the Swing GUI.
 *   3. Launches the GUI on the Event Dispatch Thread (EDT).
 * 
 * The client connects to rmi://localhost:1099/AttendanceService by default.
 */

package client;

import common.AttendanceService;
import java.rmi.Naming;

/**
 * Client bootstrap class that connects to the RMI server and launches the GUI.
 */
public class AttendanceClient {

    // Default RMI server URL
    private static final String RMI_URL = "rmi://localhost:1099/AttendanceService";

    /**
     * Entry point of the client application.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {

        try {
            // Look up the remote service from the RMI registry
            AttendanceService service = (AttendanceService) Naming.lookup(RMI_URL);
            System.out.println("[INFO] Connected to server at " + RMI_URL);

            // Launch the Swing GUI on the Event Dispatch Thread
            javax.swing.SwingUtilities.invokeLater(() -> {
                AttendanceGUI gui = new AttendanceGUI(service);
                gui.setVisible(true);
            });

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to connect to server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
