package rs.raf.cloud.model;

public enum Operation {
    START,
    STOP,
    RESTART;

    public static Operation fromString(String value) {
        for (Operation op : values()) {
            if (op.name().equalsIgnoreCase(value)) {
                return op;
            }
        }
        throw new IllegalArgumentException("Unknown operation: " + value);
    }
}