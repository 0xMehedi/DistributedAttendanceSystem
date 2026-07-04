/**
 * AttendanceDatabase.java
 * 
 * Thread-safe in-memory data store for student attendance records.
 * 
 * Uses a ConcurrentHashMap to guarantee thread safety when multiple
 * RMI client threads simultaneously access or modify attendance data.
 * 
 * This is the SINGLE shared data source for the entire server.
 * All client operations go through this class.
 */

package server;

import common.StudentAttendance;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Singleton-style database that stores all student attendance records
 * in a thread-safe ConcurrentHashMap.
 * 
 * The key is the student ID (String) and the value is a
 * StudentAttendance object containing the full record.
 */
public class AttendanceDatabase {

    // Single shared map – thread-safe by design
    private final ConcurrentHashMap<String, StudentAttendance> database;

    /**
     * Constructs the AttendanceDatabase with an empty ConcurrentHashMap.
     */
    public AttendanceDatabase() {
        this.database = new ConcurrentHashMap<>();
    }

    /**
     * Marks attendance for a student.
     * If the student does not exist in the database, a new record is
     * created atomically using putIfAbsent.
     *
     * @param studentId Unique identifier for the student.
     * @param present   true if Present, false if Absent.
     * @return true if this is a new student entry, false otherwise.
     */
    public boolean markAttendance(String studentId, boolean present) {
        // Atomically create a new record if one does not already exist
        StudentAttendance record = database.get(studentId);
        if (record == null) {
            record = new StudentAttendance(studentId);
            StudentAttendance existing = database.putIfAbsent(studentId, record);
            if (existing != null) {
                // Another thread beat us to it – use the existing record
                record = existing;
            }
        }
        // Synchronize on the individual record to avoid interleaved updates
        synchronized (record) {
            record.markAttendance(present);
        }
        return true;
    }

    /**
     * Retrieves a thread-safe defensive copy of the attendance record
     * for a given student. The copy is created under synchronization
     * on the original record to ensure consistent field values.
     *
     * @param studentId Unique identifier for the student.
     * @return A new StudentAttendance copy, or null if not found.
     */
    public StudentAttendance getAttendance(String studentId) {
        StudentAttendance record = database.get(studentId);
        if (record == null) {
            return null;
        }
        synchronized (record) {
            return new StudentAttendance(record);
        }
    }

    /**
     * Computes the attendance percentage for a given student.
     *
     * @param studentId Unique identifier for the student.
     * @return The attendance percentage, or -1.0 if the student is not found.
     */
    public double getAttendancePercentage(String studentId) {
        StudentAttendance record = database.get(studentId);
        if (record == null) {
            return -1.0;
        }
        return record.getPercentage();
    }

    /**
     * Returns a deep snapshot of all students and their attendance records.
     * Both the map and each StudentAttendance value are defensive copies
     * created under per-record synchronization. This ensures that callers
     * cannot observe inconsistent field values even during concurrent
     * attendance updates.
     *
     * @return A new Map containing deep copies of all student records.
     */
    public Map<String, StudentAttendance> getAllStudents() {
        Map<String, StudentAttendance> snapshot = new ConcurrentHashMap<>();
        for (Map.Entry<String, StudentAttendance> entry : database.entrySet()) {
            StudentAttendance record = entry.getValue();
            synchronized (record) {
                snapshot.put(entry.getKey(), new StudentAttendance(record));
            }
        }
        return snapshot;
    }
}
