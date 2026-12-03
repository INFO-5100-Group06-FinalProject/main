package Business.WorkQueue;

import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import Business.Util.IdGenerator;
import java.time.LocalDateTime;

/**
 * Base class for every request in the system. Subclasses add only the
 * fields their task needs; routing and status rules live here once.
 */
public abstract class WorkRequest {

    private final String id;
    private final UserAccount sender;
    private UserAccount receiver;
    private Organization destination;
    private RequestStatus status;
    private String message;
    private String resolutionNote;
    private final LocalDateTime requestDate;
    private LocalDateTime resolveDate;

    protected WorkRequest(UserAccount sender, String message) {
        if (sender == null) throw new IllegalArgumentException("A request needs a sender.");
        this.id = IdGenerator.next("REQ");
        this.sender = sender;
        this.message = message;
        this.requestDate = LocalDateTime.now();
    }

    /** Short name shown in tables, e.g. "Organ Offer". */
    public abstract String getRequestType();

    /**
     * Sends the request: the same object goes into the destination's queue
     * and the sender's queue, so both always see the current status.
     */
    public void submitTo(Organization destination) {
        if (destination == null) throw new IllegalArgumentException("No destination organization.");
        if (status != null) throw new IllegalStateException("Request " + id + " was already sent.");
        this.destination = destination;
        this.status = RequestStatus.SENT;
        destination.getWorkQueue().add(this);
        sender.getWorkQueue().add(this);
    }

    public void assignTo(UserAccount worker) {
        if (worker == null) throw new IllegalArgumentException("No user to assign to.");
        moveTo(RequestStatus.ASSIGNED);
        this.receiver = worker;
        worker.getWorkQueue().add(this);
    }

    public void startProcessing() { moveTo(RequestStatus.PROCESSING); }

    public void complete(String note) { resolve(RequestStatus.COMPLETED, note); }

    public void reject(String reason) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A rejection needs a reason.");
        resolve(RequestStatus.REJECTED, reason);
    }

    public void cancel() { resolve(RequestStatus.CANCELLED, "Cancelled by sender"); }

    private void resolve(RequestStatus finalStatus, String note) {
        moveTo(finalStatus);
        this.resolutionNote = note;
        this.resolveDate = LocalDateTime.now();
    }

    private void moveTo(RequestStatus next) {
        if (status == null) throw new IllegalStateException("Request " + id + " has not been sent yet.");
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move request " + id + " from " + status + " to " + next + ".");
        }
        this.status = next;
    }

    public String getId() { return id; }
    public UserAccount getSender() { return sender; }
    public UserAccount getReceiver() { return receiver; }
    public Organization getDestination() { return destination; }
    public RequestStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getResolutionNote() { return resolutionNote; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public LocalDateTime getResolveDate() { return resolveDate; }

    /** True when sender and destination belong to different enterprises. */
    public boolean isCrossEnterprise() {
        return destination != null && sender.getEnterprise() != destination.getEnterprise();
    }

    @Override
    public String toString() { return id; }
}
