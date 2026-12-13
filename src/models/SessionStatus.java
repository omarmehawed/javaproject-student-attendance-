package models;

/**
 * Enum representing whether a session is open for attendance or closed.
 */
public enum SessionStatus {
    OPEN,
    CLOSED;

    public static SessionStatus fromString(String value) {
        if (value == null) {
            return OPEN;
        }
        return "CLOSED".equalsIgnoreCase(value.trim()) ? CLOSED : OPEN;
    }
}
