package Business.WorkQueue;

import Business.Medical.Organ;
import Business.UserAccount.UserAccount;
import java.time.LocalDateTime;

/** Recipient Hospital -> Logistics Carrier (cross-enterprise). Owner: Member 2. */
public class TransportRequest extends WorkRequest {

    private final Organ organ;
    private String pickupLocation;
    private String dropoffLocation;
    private LocalDateTime pickedUpAt;

    public TransportRequest(UserAccount sender, Organ organ, String pickup, String dropoff, String message) {
        super(sender, message);
        if (organ == null) throw new IllegalArgumentException("Transport needs an organ.");
        this.organ = organ;
        this.pickupLocation = pickup;
        this.dropoffLocation = dropoff;
    }

    @Override public String getRequestType() { return "Transport"; }

    /** The hard deadline comes from the organ, not from the request. */
    public LocalDateTime getDeadline() { return organ.getExpiresAt(); }
    public double hoursRemaining() { return organ.hoursRemaining(); }

    public Organ getOrgan() { return organ; }
    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String s) { this.pickupLocation = s; }
    public String getDropoffLocation() { return dropoffLocation; }
    public void setDropoffLocation(String s) { this.dropoffLocation = s; }
    public LocalDateTime getPickedUpAt() { return pickedUpAt; }
    public void markPickedUp() { this.pickedUpAt = LocalDateTime.now(); }
}
