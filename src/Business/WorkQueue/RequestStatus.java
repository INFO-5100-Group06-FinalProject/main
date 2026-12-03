package Business.WorkQueue;

/**
 * The lifecycle every request follows. canMoveTo() is the rulebook:
 * a status change that is not listed here is refused.
 */
public enum RequestStatus {
    SENT, ASSIGNED, PROCESSING, COMPLETED, REJECTED, CANCELLED;

    public boolean canMoveTo(RequestStatus next) {
        switch (this) {
            case SENT:       return next == ASSIGNED || next == REJECTED || next == CANCELLED;
            case ASSIGNED:   return next == PROCESSING || next == REJECTED || next == CANCELLED;
            case PROCESSING: return next == COMPLETED || next == REJECTED;
            default:         return false; // COMPLETED, REJECTED, CANCELLED are final
        }
    }

    public boolean isOpen() {
        return this == SENT || this == ASSIGNED || this == PROCESSING;
    }

    @Override
    public String toString() {
        String n = name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }
}
