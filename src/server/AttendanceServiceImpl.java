/**
 * AttendanceServiceImpl.java
 * 
 * Implementation of the AttendanceService remote interface.
 * 
 * This class extends UnicastRemoteObject to export the remote object
 * and make it available for clients to invoke via RMI.
 * 
 * All remote methods delegate to the shared AttendanceDatabase,
 * which handles thread-safe data storage.
 */

package server;

import common.AttendanceService;
import common.StudentAttendance;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;

/**
 * Remote object implementation that provides attendance management services.
 * Each method is synchronized through the underlying AttendanceDatabase.
 */
public class AttendanceServiceImpl extends UnicastRemoteObject implements AttendanceService {

    // Reference to the single shared database instance
    private final AttendanceDatabase database;

    /**
     * Constructs the service implementation with the given database.
     *
     * @param database The shared thread-safe AttendanceDatabase instance.
     * @throws RemoteException If the remote object cannot be exported.
     */
    public AttendanceServiceImpl(AttendanceDatabase database) throws RemoteException {
        super();
        this.database = database;
    }

    /**
     * {@inheritDoc}
     * 
     * Delegates to AttendanceDatabase.markAttendance() after validating
     * that the student ID is not null or empty.
     */
    @Override
    public String markAttendance(String studentId, boolean present) throws RemoteException {
        // Validate input
        if (studentId == null || studentId.trim().isEmpty()) {
            return "Error: Student ID cannot be empty.";
        }

        // Normalise the student ID
        studentId = studentId.trim().toUpperCase();

        // Delegate to the database
        database.markAttendance(studentId, present);

        String status = present ? "PRESENT" : "ABSENT";
        return "Attendance marked successfully for student " + studentId + " as " + status + ".";
    }

    /**
     * {@inheritDoc}
     * 
     * Retrieves the attendance record from the database.
     * Returns a meaningful error message if the student does not exist.
     */
    @Override
    public StudentAttendance getAttendance(String studentId) throws RemoteException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new RemoteException("Error: Student ID cannot be empty.");
        }

        studentId = studentId.trim().toUpperCase();

        StudentAttendance record = database.getAttendance(studentId);
        if (record == null) {
            throw new RemoteException("Student not found: " + studentId);
        }

        return record;
    }

    /**
     * {@inheritDoc}
     * 
     * Computes and returns the attendance percentage.
     * Returns -1.0 to indicate that the student was not found.
     */
    @Override
    public double getAttendancePercentage(String studentId) throws RemoteException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new RemoteException("Error: Student ID cannot be empty.");
        }

        studentId = studentId.trim().toUpperCase();

        double percentage = database.getAttendancePercentage(studentId);
        if (percentage == -1.0) {
            throw new RemoteException("Student not found: " + studentId);
        }

        return percentage;
    }

    /**
     * {@inheritDoc}
     * 
     * Returns a snapshot of all students and their attendance data.
     */
    @Override
    public Map<String, StudentAttendance> getAllStudents() throws RemoteException {
        return database.getAllStudents();
    }
}
