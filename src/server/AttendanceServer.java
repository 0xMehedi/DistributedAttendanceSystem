/**
 * AttendanceServer.java
 * 
 * Bootstrap class for the RMI Attendance Management Server.
 * 
 * Responsibilities:
 *   1. Create the shared in-memory AttendanceDatabase.
 *   2. Instantiate the AttendanceServiceImpl remote object.
 *   3. Start the RMI registry on port 1099.
 *   4. Bind the service to "AttendanceService" in the registry.
 *   5. Print a confirmation message and keep the server alive.
 * 
 * The server uses a security manager (optional) and handles
 * all relevant exceptions gracefully.
 */

package server;

import common.AttendanceService;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Main server class that initialises the RMI registry and binds
 * the remote AttendanceService implementation.
 */
public class AttendanceServer {

    // Default RMI port
    private static final int RMI_PORT = 1099;

    // Name under which the service is registered in the RMI registry
    private static final String SERVICE_NAME = "AttendanceService";

    /**
     * Entry point of the server application.
     *
     * @param args Command-line arguments (not used).
     */
    public static void main(String[] args) {

        try {
            // Step 1: Create the shared thread-safe database
            AttendanceDatabase database = new AttendanceDatabase();
            System.out.println("[INFO] AttendanceDatabase created successfully.");

            // Step 2: Create the remote service implementation
            AttendanceService service = new AttendanceServiceImpl(database);
            System.out.println("[INFO] AttendanceServiceImpl created successfully.");

            // Step 3: Start the RMI registry on the specified port
            // If the registry already exists, LocateRegistry.createRegistry
            // will throw an AlreadyBoundException – we handle it gracefully.
            try {
                LocateRegistry.createRegistry(RMI_PORT);
                System.out.println("[INFO] RMI Registry started on port " + RMI_PORT + ".");
            } catch (Exception e) {
                // Registry might already be running – that is fine
                System.out.println("[INFO] RMI Registry already exists on port " + RMI_PORT + ".");
            }

            // Step 4: Bind the remote object to the registry
            String registryURL = "rmi://localhost:" + RMI_PORT + "/" + SERVICE_NAME;
            Naming.rebind(registryURL, service);
            System.out.println("[INFO] Service bound to: " + registryURL);

            // Step 5: Confirmation
            System.out.println("============================================");
            System.out.println("  Server Started Successfully...");
            System.out.println("  Distributed Attendance Management System");
            System.out.println("  Listening on port " + RMI_PORT);
            System.out.println("============================================");

        } catch (Exception e) {
            System.err.println("[ERROR] Server failed to start: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
