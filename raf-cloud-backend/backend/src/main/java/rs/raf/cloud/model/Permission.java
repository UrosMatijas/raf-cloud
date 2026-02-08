package rs.raf.cloud.model;

public enum Permission {
    // User management
    USER_CREATE,
    USER_READ,
    USER_UPDATE,
    USER_DELETE,
    // Machine management
    MACHINE_SEARCH,
    MACHINE_START,
    MACHINE_STOP,
    MACHINE_RESTART,
    MACHINE_CREATE,
    MACHINE_DESTROY;
}