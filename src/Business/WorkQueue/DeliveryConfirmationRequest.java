package Business.WorkQueue;

import Business.UserAccount.UserAccount;
import java.time.LocalDateTime;

/** Logistics Carrier -> Recipient Hospital (cross-enterprise). Owner: Member 3. */
public class DeliveryConfirmationRequest extends WorkRequest {

    private final TransportRequest transport;
    private final LocalDateTime deliveredAt;
    private String organCondition;

    public DeliveryConfirmationRequest(UserAccount sender, TransportRequest transport, String organCondition) {
        super(sender, "Delivered: " + organCondition);
        if (transport == null) throw new IllegalArgumentException("Delivery needs a transport request.");
        this.transport = transport;
        this.deliveredAt = LocalDateTime.now();
        this.organCondition = organCondition;
    }

    @Override public String getRequestType() { return "Delivery Confirmation"; }

    /** The number the report cares about: did it arrive before the organ expired? */
    public boolean deliveredWithinTimeLimit() {
        return deliveredAt.isBefore(transport.getDeadline());
    }

    public TransportRequest getTransport() { return transport; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public String getOrganCondition() { return organCondition; }
    public void setOrganCondition(String c) { this.organCondition = c; }
}
