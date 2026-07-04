/**
 * StudentAttendance.java
 * 
 * Data model class representing a student's attendance record.
 * This class is serializable so it can be transmitted over RMI.
 * 
 * Each instance tracks:
 *   - The student's ID
 *   - How many classes were marked "Present"
 *   - Total number of classes attended (Present + Absent)
 *   - A history list of "Present" / "Absent" strings
 */

package common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single student's attendance record.
 * Implements Serializable so it can cross the RMI boundary.
 */
public class StudentAttendance implements Serializable {

    // Ensures consistent serialization across versions
    private static final long serialVersionUID = 1L;

    private final String studentId;
    private int presentCount;
    private int totalClasses;
    private final List<String> history;

    /**
     * Constructs a new StudentAttendance record for the given student ID.
     * Initializes presentCount and totalClasses to zero, and creates an
     * empty history list.
     *
     * @param studentId Unique identifier for the student.
     */
    public StudentAttendance(String studentId) {
        this.studentId = studentId;
        this.presentCount = 0;
        this.totalClasses = 0;
        this.history = new ArrayList<>();
    }

    /**
     * Copy constructor.
     * Creates a new StudentAttendance that is a thread-safe snapshot of
     * another record. Reads fields under synchronization on the source
     * object to ensure visibility of the latest writes.
     *
     * @param other The StudentAttendance record to copy from (not null).
     */
    public StudentAttendance(StudentAttendance other) {
        this.studentId = other.studentId;
        synchronized (other) {
            this.presentCount = other.presentCount;
            this.totalClasses = other.totalClasses;
            this.history = new ArrayList<>(other.history);
        }
    }

    /**
     * Returns the student ID.
     *
     * @return The student ID string.
     */
    public String getStudentId() {
        return studentId;
    }

    /**
     * Returns the number of classes marked as "Present".
     *
     * @return The present count.
     */
    public int getPresentCount() {
        return presentCount;
    }

    /**
     * Returns the total number of classes attended so far.
     *
     * @return The total class count.
     */
    public int getTotalClasses() {
        return totalClasses;
    }

    /**
     * Returns a copy of the attendance history list.
     * Synchronized on this instance to prevent ConcurrentModificationException
     * when another thread is simultaneously adding to the history via
     * markAttendance(). A defensive copy is returned to preserve immutability.
     *
     * @return A new ArrayList containing "Present" / "Absent" entries.
     */
    public List<String> getHistory() {
        synchronized (this) {
            return new ArrayList<>(history);
        }
    }

    /**
     * Marks attendance for this student.
     * Synchronized on this instance so that concurrent calls from multiple
     * server threads are serialized, preventing lost updates on presentCount,
     * totalClasses, and the history list.
     *
     * @param present true if the student is Present, false if Absent.
     */
    public synchronized void markAttendance(boolean present) {
        if (present) {
            presentCount++;
            history.add("Present");
        } else {
            history.add("Absent");
        }
        totalClasses++;
    }

    /**
     * Computes the attendance percentage.
     * Synchronized so that presentCount and totalClasses are read
     * consistently under the same lock used by markAttendance().
     * If no classes have been recorded, returns 0.0 to avoid division by zero.
     *
     * @return The attendance percentage (0.0 to 100.0).
     */
    public synchronized double getPercentage() {
        if (totalClasses == 0) {
            return 0.0;
        }
        return (presentCount * 100.0) / totalClasses;
    }

    /**
     * Returns a formatted string representation of the attendance record.
     *
     * @return A multi-line string with student ID, counts, percentage, and history.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Student ID: ").append(studentId).append("\n");
        sb.append("Present: ").append(presentCount).append("\n");
        sb.append("Total Classes: ").append(totalClasses).append("\n");
        sb.append("Percentage: ").append(String.format("%.2f", getPercentage())).append("%\n");
        sb.append("History: ").append(String.join(", ", history));
        return sb.toString();
    }
}
