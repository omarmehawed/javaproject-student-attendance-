/*
 * Purpose: Custom checked exception thrown when a student's attendance is recorded twice in the same session.
 * Owner: <teammate name>
 */
package model;

public class DuplicateAttendanceException extends Exception {
    private static final long serialVersionUID = 1L;

    public DuplicateAttendanceException(String message) {
        super(message);
    }

    public DuplicateAttendanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
