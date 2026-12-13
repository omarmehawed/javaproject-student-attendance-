/*
 * Purpose: Enum representing a student's attendance status in a session.
 * Owner: <teammate name>
 */
package model;

public enum AttendanceStatus {
    PRESENT("Present"),
    ABSENT("Absent");

    private final String dbValue;

    AttendanceStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static AttendanceStatus fromDbValue(String value) {
        if ("Present".equalsIgnoreCase(value)) {
            return PRESENT;
        }
        if ("Absent".equalsIgnoreCase(value)) {
            return ABSENT;
        }
        throw new IllegalArgumentException("Unknown attendance status: " + value);
    }
}
