package models;

/**
 * Enum representing a student's attendance status in a session.
 */
public enum AttendanceStatus {
    PRESENT,
    ABSENT;

    public static AttendanceStatus fromString(String value) {
        if (value == null) {
            return ABSENT;
        }
        return "PRESENT".equalsIgnoreCase(value.trim()) ? PRESENT : ABSENT;
    }
}
