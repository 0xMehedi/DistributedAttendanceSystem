/**
 * AttendanceService.java
 * 
 * Remote interface for the Distributed Attendance Management System.
 * Defines all remote methods that can be invoked by RMI clients.
 * 
 * This interface extends java.rmi.Remote, which marks it as a
 * remote interface for Java RMI. Every method must declare
 * java.rmi.RemoteException in its throws clause.
 */

package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

/**
 * Remote interface that defines the contract between the RMI server
 * and RMI clients for attendance management operations.
 */
public interface AttendanceService extends Remote {

    /**
     * Marks attendance for a student as either Present or Absent.
     *
     * @param studentId Unique identifier for the student.
     * @param present   true if the student is present, false if absent.
     * @return A confirmation message indicating the result.
     * @throws RemoteException If a remote communication error occurs.
     */
    String markAttendance(String studentId, boolean present) throws RemoteException;

    /**
     * Retrieves the full attendance record for a given student.
     *
     * @param studentId Unique identifier for the student.
     * @return A StudentAttendance object containing present count, total
     *         classes, and attendance history.
     * @throws RemoteException If a remote communication error occurs.
     */
    StudentAttendance getAttendance(String studentId) throws RemoteException;

    /**
     * Computes and returns the attendance percentage for a given student.
     *
     * @param studentId Unique identifier for the student.
     * @return The attendance percentage as a double value (0.0 to 100.0).
     * @throws RemoteException If a remote communication error occurs.
     */
    double getAttendancePercentage(String studentId) throws RemoteException;

    /**
     * Returns a map of all students currently registered in the system
     * along with their attendance records.
     *
     * @return A Map where keys are student IDs and values are
     *         StudentAttendance objects.
     * @throws RemoteException If a remote communication error occurs.
     */
    Map<String, StudentAttendance> getAllStudents() throws RemoteException;
}
